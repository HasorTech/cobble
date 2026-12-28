/*
 * Copyright 2012 The Netty Project
 *
 * The Netty Project licenses this file to you under the Apache License,
 * version 2.0 (the "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at:
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */
package net.hasor.cobble.concurrent.timer;
import java.lang.ref.Cleaner;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.LockSupport;
import net.hasor.cobble.ClassUtils;
import net.hasor.cobble.ObjectUtils;
import net.hasor.cobble.logging.Logger;
import net.hasor.cobble.logging.LoggerFactory;

/**
 * A {@link Timer} optimized for approximated I/O timeout scheduling.
 * <h3>Tick Duration</h3>
 * The tick duration determines the width of each wheel slot and the batching
 * interval for concurrent submissions and cancellations. The default is 100 ms.
 * Submissions from the same thread share one FIFO. A single worker takes
 * turns draining these queues, with one batch limit across all producers.
 * The worker sleeps until the next deadline or a queue update, skipping empty
 * ticks and entire revolutions. Tasks run on the worker itself, so a slow task
 * may delay other timeouts.
 * <h3>Ticks per Wheel (Wheel Size)</h3>
 * {@link HashedWheelTimer} maintains a data structure called 'wheel'.
 * To put simply, a wheel is a hash table of {@link TimerTask}s whose hash
 * function is 'dead line of the task'.  The default number of ticks per wheel
 * (i.e. the size of the wheel) is 512.  You could specify a larger value
 * if you are going to schedule a lot of timeouts.
 * <h3>Do not create many instances.</h3>
 * {@link HashedWheelTimer} creates a new thread whenever it is instantiated and
 * started.  Therefore, you should make sure to create only one instance and
 * share it across your application.  One of the common mistakes, that makes
 * your application unresponsive, is to create a new instance for every connection.
 * <h3>Implementation Details</h3>
 * {@link HashedWheelTimer} is based on <a href="https://cseweb.ucsd.edu/users/varghese/">George Varghese</a> and
 * Tony Lauck's paper, <a href="https://cseweb.ucsd.edu/users/varghese/PAPERS/twheel.ps.Z">'Hashed
 * and Hierarchical Timing Wheels: data structures to efficiently implement a timer facility'</a>.
 * More comprehensive slides are located <a href="https://www.cse.wustl.edu/~cdgill/courses/cs6874/TimingWheels.ppt">here</a>.
 * this class copy from netty io.netty.util.HashedWheelTimer
 */
public class HashedWheelTimer implements Timer {
    static final         Logger                          logger                    = LoggerFactory.getLogger(HashedWheelTimer.class.getName());
    private static final AtomicInteger                   INSTANCE_COUNTER          = new AtomicInteger();
    private static final AtomicBoolean                   WARNED_TOO_MANY_INSTANCES = new AtomicBoolean();
    private static final int                             INSTANCE_COUNT_LIMIT      = 64;
    private static final int                             SUBMISSION_SHARDS         = 16;
    private static final long                            MILLISECOND_NANOS         = TimeUnit.MILLISECONDS.toNanos(1);
    private static final Cleaner                         CLEANER                   = Cleaner.create();
    private final        Worker                          worker                    = new Worker();
    private final        Thread                          workerThread;
    private final        InstanceCounterCleanup          instanceCounterCleanup    = new InstanceCounterCleanup();
    private final        Cleaner.Cleanable               cleanable;
    public static final  int                             WORKER_STATE_INIT         = 0;
    public static final  int                             WORKER_STATE_STARTED      = 1;
    public static final  int                             WORKER_STATE_SHUTDOWN     = 2;
    private volatile     int                             workerState;
    private final        long                            tickDuration;
    private final        HashedWheelBucket[]             wheel;
    private final        int                             mask;
    private final        List<Queue<HashedWheelTimeout>> submissions               = new ArrayList<>(SUBMISSION_SHARDS);
    private final        Queue<HashedWheelTimeout>       cancelledTimeouts         = new ConcurrentLinkedQueue<>();
    private final        AtomicLong                      pendingTimeouts           = new AtomicLong(0);
    private final        long                            maxPendingTimeouts;
    private              long                            startTime;

    /**
     * Creates a new timer with the default thread factory
     * ({@link Executors#defaultThreadFactory()}), default tick duration, and
     * default number of ticks per wheel.
     */
    public HashedWheelTimer() {
        this(Executors.defaultThreadFactory());
    }

    /**
     * Creates a new timer with the default thread factory
     * ({@link Executors#defaultThreadFactory()}) and default number of ticks
     * per wheel.
     * @param tickDuration the duration between tick
     * @param unit the time unit of the {@code tickDuration}
     * @throws NullPointerException if {@code unit} is {@code null}
     * @throws IllegalArgumentException if {@code tickDuration} is &lt;= 0
     */
    public HashedWheelTimer(long tickDuration, TimeUnit unit) {
        this(Executors.defaultThreadFactory(), tickDuration, unit);
    }

    /**
     * Creates a new timer with the default thread factory
     * ({@link Executors#defaultThreadFactory()}).
     * @param tickDuration the duration between tick
     * @param unit the time unit of the {@code tickDuration}
     * @param ticksPerWheel the size of the wheel
     * @throws NullPointerException if {@code unit} is {@code null}
     * @throws IllegalArgumentException if either of {@code tickDuration} and {@code ticksPerWheel} is &lt;= 0
     */
    public HashedWheelTimer(long tickDuration, TimeUnit unit, int ticksPerWheel) {
        this(Executors.defaultThreadFactory(), tickDuration, unit, ticksPerWheel);
    }

    /**
     * Creates a new timer with the default tick duration and default number of
     * ticks per wheel.
     * @param threadFactory a {@link ThreadFactory} that creates a
     * background {@link Thread} which is dedicated to
     * {@link TimerTask} execution.
     * @throws NullPointerException if {@code threadFactory} is {@code null}
     */
    public HashedWheelTimer(ThreadFactory threadFactory) {
        this(threadFactory, 100, TimeUnit.MILLISECONDS);
    }

    /**
     * Creates a new timer with the default number of ticks per wheel.
     * @param threadFactory a {@link ThreadFactory} that creates a
     * background {@link Thread} which is dedicated to
     * {@link TimerTask} execution.
     * @param tickDuration the duration between tick
     * @param unit the time unit of the {@code tickDuration}
     * @throws NullPointerException if either of {@code threadFactory} and {@code unit} is {@code null}
     * @throws IllegalArgumentException if {@code tickDuration} is &lt;= 0
     */
    public HashedWheelTimer(ThreadFactory threadFactory, long tickDuration, TimeUnit unit) {
        this(threadFactory, tickDuration, unit, 512);
    }

    /**
     * Creates a new timer.
     * @param threadFactory a {@link ThreadFactory} that creates a
     * background {@link Thread} which is dedicated to
     * {@link TimerTask} execution.
     * @param tickDuration the duration between tick
     * @param unit the time unit of the {@code tickDuration}
     * @param ticksPerWheel the size of the wheel
     * @throws NullPointerException if either of {@code threadFactory} and {@code unit} is {@code null}
     * @throws IllegalArgumentException if either of {@code tickDuration} and {@code ticksPerWheel} is &lt;= 0
     */
    public HashedWheelTimer(ThreadFactory threadFactory, long tickDuration, TimeUnit unit, int ticksPerWheel) {
        this(threadFactory, tickDuration, unit, ticksPerWheel, -1);
    }

    /**
     * Creates a new timer.
     * @param threadFactory a {@link ThreadFactory} that creates a
     * background {@link Thread} which is dedicated to
     * {@link TimerTask} execution.
     * @param tickDuration the duration between tick
     * @param unit the time unit of the {@code tickDuration}
     * @param ticksPerWheel the size of the wheel
     * @param maxPendingTimeouts The maximum number of pending timeouts after which call to
     * {@code newTimeout} will result in
     * {@link RejectedExecutionException}
     * being thrown. No maximum pending timeouts limit is assumed if
     * this value is 0 or negative.
     * @throws NullPointerException if either of {@code threadFactory} and {@code unit} is {@code null}
     * @throws IllegalArgumentException if either of {@code tickDuration} and {@code ticksPerWheel} is &lt;= 0
     */
    public HashedWheelTimer(ThreadFactory threadFactory, long tickDuration, TimeUnit unit, int ticksPerWheel, long maxPendingTimeouts) {

        Objects.requireNonNull(threadFactory, "threadFactory");
        Objects.requireNonNull(unit, "unit");
        ObjectUtils.checkPositive(tickDuration, "tickDuration");
        ObjectUtils.checkPositive(ticksPerWheel, "ticksPerWheel");

        // Normalize ticksPerWheel to power of two and initialize the wheel.
        wheel = createWheel(ticksPerWheel);
        mask = wheel.length - 1;
        for (int i = 0; i < SUBMISSION_SHARDS; i++) {
            submissions.add(new ConcurrentLinkedQueue<>());
        }

        // Convert tickDuration to nanos.
        long duration = unit.toNanos(tickDuration);

        // Prevent overflow.
        if (duration >= Long.MAX_VALUE / wheel.length) {
            throw new IllegalArgumentException(String.format("tickDuration: %d (expected: 0 < tickDuration in nanos < %d", tickDuration, Long.MAX_VALUE / wheel.length));
        }

        if (duration < MILLISECOND_NANOS) {
            logger.warn("Configured tickDuration " + tickDuration + " smaller then " + MILLISECOND_NANOS + ", using 1ms.");
            this.tickDuration = MILLISECOND_NANOS;
        } else {
            this.tickDuration = duration;
        }

        workerThread = threadFactory.newThread(worker);

        this.maxPendingTimeouts = maxPendingTimeouts;

        if (INSTANCE_COUNTER.incrementAndGet() > INSTANCE_COUNT_LIMIT && WARNED_TOO_MANY_INSTANCES.compareAndSet(false, true)) {
            reportTooManyInstances();
        }
        this.cleanable = CLEANER.register(this, this.instanceCounterCleanup);
    }

    private static HashedWheelBucket[] createWheel(int ticksPerWheel) {
        if (ticksPerWheel <= 0) {
            throw new IllegalArgumentException("ticksPerWheel must be greater than 0: " + ticksPerWheel);
        }
        if (ticksPerWheel > 1073741824) {
            throw new IllegalArgumentException("ticksPerWheel may not be greater than 2^30: " + ticksPerWheel);
        }

        ticksPerWheel = normalizeTicksPerWheel(ticksPerWheel);
        HashedWheelBucket[] wheel = new HashedWheelBucket[ticksPerWheel];
        for (int i = 0; i < wheel.length; i++) {
            wheel[i] = new HashedWheelBucket(i);
        }
        return wheel;
    }

    private static int normalizeTicksPerWheel(int ticksPerWheel) {
        int normalizedTicksPerWheel = 1;
        while (normalizedTicksPerWheel < ticksPerWheel) {
            normalizedTicksPerWheel <<= 1;
        }
        return normalizedTicksPerWheel;
    }

    /**
     * Starts the background thread explicitly.  The background thread will
     * start automatically on demand even if you did not call this method.
     * @throws IllegalStateException if this timer has been
     * {@linkplain #stop() stopped} already
     */
    public void start() {
        if (workerState == WORKER_STATE_STARTED) {
            return;
        }
        synchronized (worker) {
            if (workerState == WORKER_STATE_SHUTDOWN) {
                throw new IllegalStateException("cannot be started once stopped");
            }
            if (workerState == WORKER_STATE_INIT) {
                startTime = System.nanoTime();
                workerThread.start();
                workerState = WORKER_STATE_STARTED;
            }
        }
    }

    @Override
    public Set<Timeout> stop() {
        if (Thread.currentThread() == workerThread) {
            throw new IllegalStateException(HashedWheelTimer.class.getSimpleName() + ".stop() cannot be called from " + TimerTask.class.getSimpleName());
        }

        synchronized (worker) {
            if (workerState == WORKER_STATE_SHUTDOWN) {
                return Collections.emptySet();
            }
            workerState = WORKER_STATE_SHUTDOWN;
        }

        try {
            boolean interrupted = false;
            while (workerThread.isAlive()) {
                workerThread.interrupt();
                try {
                    workerThread.join(100);
                } catch (InterruptedException ignored) {
                    interrupted = true;
                }
            }

            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        } finally {
            cleanable.clean();
        }
        return worker.unprocessedTimeouts();
    }

    @Override
    public Timeout newTimeout(TimerTask task, long delay, TimeUnit unit) {
        ObjectUtils.checkNotNull(task, "task");
        ObjectUtils.checkNotNull(unit, "unit");

        start();
        long pendingTimeoutsCount = pendingTimeouts.incrementAndGet();

        if (maxPendingTimeouts > 0 && pendingTimeoutsCount > maxPendingTimeouts) {
            pendingTimeouts.decrementAndGet();
            throw new RejectedExecutionException("Number of pending timeouts (" + pendingTimeoutsCount + ") is greater than or equal to maximum allowed pending " + "timeouts (" + maxPendingTimeouts + ")");
        }

        long deadline = System.nanoTime() - startTime + unit.toNanos(delay);
        if (delay > 0 && deadline < 0) {
            deadline = Long.MAX_VALUE;
        }
        HashedWheelTimeout timeout = new HashedWheelTimeout(this, task, deadline);
        // Keep each producer on one FIFO without a shared dispatch counter.
        int shard = (int) Thread.currentThread().getId() & (SUBMISSION_SHARDS - 1);
        Queue<HashedWheelTimeout> queue = submissions.get(shard);
        queue.add(timeout);
        // The worker may already have drained this shard during shutdown.
        if (workerState == WORKER_STATE_SHUTDOWN && queue.remove(timeout)) {
            timeout.cancel();
            throw new IllegalStateException("cannot be started once stopped");
        }
        worker.wakeup();
        return timeout;
    }

    /**
     * Returns the number of pending timeouts of this {@link Timer}.
     */
    public long pendingTimeouts() {
        return pendingTimeouts.get();
    }

    private static void reportTooManyInstances() {
        String resourceType = HashedWheelTimer.class.getSimpleName();
        logger.error("You are creating too many " + resourceType + " instances. " + resourceType + " is a shared resource that must be reused across the JVM, " + "so that only a few instances are created.");
    }

    private static final class InstanceCounterCleanup implements Runnable {
        private final AtomicBoolean closed = new AtomicBoolean();

        @Override
        public void run() {
            if (closed.compareAndSet(false, true)) {
                INSTANCE_COUNTER.decrementAndGet();
            }
        }
    }

    private final class Worker implements Runnable {
        private static final int           BATCH_SIZE          = 100_000;
        private static final int           SHARD_SLICE         = 1024;
        private final        Set<Timeout>  unprocessedTimeouts = new HashSet<>();
        private final        AtomicBoolean waiting             = new AtomicBoolean();
        private final        BitSet        occupied            = new BitSet();
        private              int           nextShard;
        private              long          nextDeadline        = Long.MAX_VALUE;

        @Override
        public void run() {
            long nextBatch = 0;
            while (workerState != WORKER_STATE_SHUTDOWN) {
                long now = System.nanoTime() - startTime;
                if (now >= nextBatch && hasUpdates()) {
                    // Coalesce bursts without delaying deadlines already on the wheel.
                    nextBatch = now + tickDuration;
                    processCancelledTasks();
                    transferTimeoutsToBuckets();
                    now = System.nanoTime() - startTime;
                }
                if (nextDeadline <= now) {
                    expireDueBuckets(now);
                }
                awaitWork(nextBatch);
            }

            for (HashedWheelBucket bucket : wheel) {
                bucket.clearTimeouts(unprocessedTimeouts);
            }
            for (var queue : submissions) {
                HashedWheelTimeout timeout;
                while ((timeout = queue.poll()) != null) {
                    timeout.stop(unprocessedTimeouts);
                }
            }
            cancelledTimeouts.clear();
        }

        private boolean hasUpdates() {
            if (!cancelledTimeouts.isEmpty()) {
                return true;
            }
            for (int i = 0; i < SUBMISSION_SHARDS; i++) {
                if (!submissions.get(i).isEmpty()) {
                    return true;
                }
            }
            return false;
        }

        void wakeup() {
            // The first producer wakes the worker for the entire batch.
            if (waiting.get() && waiting.compareAndSet(true, false)) {
                LockSupport.unpark(workerThread);
            }
        }

        private void awaitWork(long nextBatch) {
            long deadline = nextDeadline;
            if (hasUpdates()) {
                deadline = Math.min(deadline, nextBatch);
            } else {
                // Publish the wait before rechecking all queues to avoid a lost wakeup.
                waiting.set(true);
                if (hasUpdates()) {
                    waiting.set(false);
                    return;
                }
            }
            if (workerState != WORKER_STATE_SHUTDOWN) {
                if (deadline == Long.MAX_VALUE) {
                    LockSupport.park(this);
                } else {
                    LockSupport.parkNanos(this, deadline - (System.nanoTime() - startTime));
                }
                Thread.interrupted();
            }
            waiting.set(false);
        }

        private void transferTimeoutsToBuckets() {
            // Share one batch budget. A busy shard can reuse the unused slices of idle peers.
            int remaining = BATCH_SIZE;
            int empty = 0;
            while (remaining > 0 && empty < SUBMISSION_SHARDS) {
                Queue<HashedWheelTimeout> queue = submissions.get(nextShard);
                nextShard = (nextShard + 1) & (SUBMISSION_SHARDS - 1);
                int taken = transferFrom(queue, Math.min(remaining, SHARD_SLICE));
                remaining -= taken;
                empty = taken == 0 ? empty + 1 : 0;
            }
        }

        private int transferFrom(Queue<HashedWheelTimeout> queue, int limit) {
            for (int i = 0; i < limit; i++) {
                HashedWheelTimeout timeout = queue.poll();
                if (timeout == null) {
                    return i;
                }
                if (timeout.claim()) {
                    int index = (int) (timeout.deadline / tickDuration) & mask;
                    wheel[index].addTimeout(timeout);
                    occupied.set(index);
                    nextDeadline = Math.min(nextDeadline, timeout.deadline);
                }
            }
            return limit;
        }

        private void processCancelledTasks() {
            for (int i = 0; i < BATCH_SIZE; i++) {
                HashedWheelTimeout timeout = cancelledTimeouts.poll();
                if (timeout == null) {
                    return;
                }
                HashedWheelBucket bucket = timeout.bucket;
                if (bucket != null) {
                    bucket.remove(timeout);
                    if (bucket.head == null) {
                        occupied.clear(bucket.index);
                        bucket.deadline = Long.MAX_VALUE;
                        bucket.stale = false;
                    } else if (timeout.deadline == bucket.deadline) {
                        // The old minimum is still a lower bound for this slot.
                        bucket.stale = true;
                    }
                    if (timeout.deadline == nextDeadline) {
                        nextDeadline = Long.MIN_VALUE;
                    }
                }
            }
        }

        private void expireDueBuckets(long now) {
            nextDeadline = Long.MAX_VALUE;
            long earliestStale = Long.MAX_VALUE;
            for (int i = occupied.nextSetBit(0); i >= 0; i = occupied.nextSetBit(i + 1)) {
                HashedWheelBucket bucket = wheel[i];
                if (bucket.deadline <= now) {
                    bucket.expireTimeouts(now);
                }
                if (bucket.head == null) {
                    occupied.clear(i);
                } else if (bucket.stale) {
                    earliestStale = Math.min(earliestStale, bucket.deadline);
                    // The head gives an upper bound even if every slot is stale.
                    nextDeadline = Math.min(nextDeadline, bucket.head.deadline);
                } else {
                    nextDeadline = Math.min(nextDeadline, bucket.deadline);
                }
            }
            // Only inspect stale slots that could advance the next wakeup.
            if (earliestStale < nextDeadline) {
                for (int i = occupied.nextSetBit(0); i >= 0; i = occupied.nextSetBit(i + 1)) {
                    HashedWheelBucket bucket = wheel[i];
                    if (bucket.stale && bucket.deadline < nextDeadline) {
                        nextDeadline = Math.min(nextDeadline, bucket.refreshDeadline());
                    }
                }
            }
        }

        Set<Timeout> unprocessedTimeouts() {
            return Collections.unmodifiableSet(unprocessedTimeouts);
        }
    }

    private static final class HashedWheelTimeout implements Timeout {
        private static final int                                           ST_QUEUED     = 0;
        private static final int                                           ST_CANCELLED  = 1;
        private static final int                                           ST_EXPIRED    = 2;
        private static final int                                           ST_CLAIMED    = 3;
        private static final AtomicIntegerFieldUpdater<HashedWheelTimeout> STATE_UPDATER = AtomicIntegerFieldUpdater.newUpdater(HashedWheelTimeout.class, "state");
        private final        HashedWheelTimer                              timer;
        private final        TimerTask                                     task;
        private final        long                                          deadline;
        @SuppressWarnings({ "unused", "FieldMayBeFinal", "RedundantFieldInitialization" })
        private volatile     int                                           state         = ST_QUEUED;
        // This will be used to chain timeouts in HashedWheelTimerBucket via a double-linked-list.
        // As only the workerThread will act on it there is no need for synchronization / volatile.
        HashedWheelTimeout next;
        HashedWheelTimeout prev;
        // The bucket to which the timeout was added
        HashedWheelBucket  bucket;

        HashedWheelTimeout(HashedWheelTimer timer, TimerTask task, long deadline) {
            this.timer = timer;
            this.task = task;
            this.deadline = deadline;
        }

        @Override
        public Timer timer() {
            return timer;
        }

        @Override
        public TimerTask task() {
            return task;
        }

        // The worker claims the task before linking it. Cancellation before this
        // transition needs neither a second queue entry nor a wakeup.
        boolean claim() {
            return state == ST_QUEUED && STATE_UPDATER.compareAndSet(this, ST_QUEUED, ST_CLAIMED);
        }

        @Override
        public boolean cancel() {
            if (state == ST_QUEUED && finish(ST_QUEUED, ST_CANCELLED)) {
                return true;
            }
            if (!finish(ST_CLAIMED, ST_CANCELLED)) {
                return false;
            }
            timer.cancelledTimeouts.add(this);
            if (timer.workerState == WORKER_STATE_SHUTDOWN) {
                timer.cancelledTimeouts.remove(this);
            } else {
                timer.worker.wakeup();
            }
            return true;
        }

        // Only the winning state transition releases capacity. Unlinking is worker-only.
        private boolean finish(int from, int to) {
            if (!STATE_UPDATER.compareAndSet(this, from, to)) {
                return false;
            }
            timer.pendingTimeouts.decrementAndGet();
            return true;
        }

        void stop(Set<Timeout> unprocessed) {
            if (finish(ST_QUEUED, ST_CANCELLED) || finish(ST_CLAIMED, ST_CANCELLED)) {
                unprocessed.add(this);
            }
        }

        @Override
        public boolean isCancelled() {
            return state == ST_CANCELLED;
        }

        @Override
        public boolean isExpired() {
            return state == ST_EXPIRED;
        }

        public void expire() {
            if (!finish(ST_CLAIMED, ST_EXPIRED)) {
                return;
            }

            try {
                task.run(this);
            } catch (Throwable t) {
                logger.error(TimerTask.class.getSimpleName() + " expire", t);
            }
        }

        @Override
        public String toString() {
            final long currentTime = System.nanoTime();
            long remaining = deadline - currentTime + timer.startTime;

            StringBuilder buf = new StringBuilder(192).append(ClassUtils.getShortClassName(this.getClass())).append('(').append("deadline: ");
            if (remaining > 0) {
                buf.append(remaining).append(" ns later");
            } else if (remaining < 0) {
                buf.append(-remaining).append(" ns ago");
            } else {
                buf.append("now");
            }

            if (isCancelled()) {
                buf.append(", cancelled");
            }

            return buf.append(", task: ").append(task()).append(')').toString();
        }
    }

    /**
     * Bucket that stores HashedWheelTimeouts. These are stored in a linked-list like datastructure to allow easy
     * removal of HashedWheelTimeouts in the middle. Also the HashedWheelTimeout act as nodes themself and so no
     * extra object creation is needed.
     */
    private static final class HashedWheelBucket {
        private final int                index;
        // Used for the linked-list datastructure
        private       HashedWheelTimeout head;
        private       HashedWheelTimeout tail;
        private       long               deadline = Long.MAX_VALUE;
        private       boolean            stale;

        HashedWheelBucket(int index) {
            this.index = index;
        }

        /**
         * Add {@link HashedWheelTimeout} to this bucket.
         */
        public void addTimeout(HashedWheelTimeout timeout) {
            assert timeout.bucket == null;
            timeout.bucket = this;
            if (timeout.deadline <= deadline) {
                deadline = timeout.deadline;
                stale = false;
            }
            if (head == null) {
                head = tail = timeout;
            } else {
                tail.next = timeout;
                timeout.prev = tail;
                tail = timeout;
            }
        }

        long refreshDeadline() {
            long minimum = head.deadline;
            for (HashedWheelTimeout task = head.next; task != null; task = task.next) {
                minimum = Math.min(minimum, task.deadline);
            }
            deadline = minimum;
            stale = false;
            return minimum;
        }

        // Different revolutions can share a slot. Compare absolute deadlines without
        // visiting the slot on every revolution or replaying ticks after a long sleep.
        void expireTimeouts(long now) {
            deadline = Long.MAX_VALUE;
            stale = false;
            HashedWheelTimeout timeout = head;
            while (timeout != null && timeout.timer.workerState != WORKER_STATE_SHUTDOWN) {
                HashedWheelTimeout next = timeout.next;
                if (timeout.isCancelled()) {
                    remove(timeout);
                } else if (timeout.deadline <= now) {
                    remove(timeout);
                    timeout.expire();
                } else {
                    deadline = Math.min(deadline, timeout.deadline);
                }
                timeout = next;
            }
        }

        void remove(HashedWheelTimeout timeout) {
            if (timeout.prev == null) {
                head = timeout.next;
            } else {
                timeout.prev.next = timeout.next;
            }
            if (timeout.next == null) {
                tail = timeout.prev;
            } else {
                timeout.next.prev = timeout.prev;
            }
            timeout.prev = null;
            timeout.next = null;
            timeout.bucket = null;
        }

        void clearTimeouts(Set<Timeout> set) {
            while (head != null) {
                HashedWheelTimeout timeout = head;
                remove(timeout);
                timeout.stop(set);
            }
        }
    }
}
