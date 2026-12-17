/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.hasor.cobble.concurrent.future.Future;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import static net.hasor.cobble.bus.ConsumeStatus.*;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
public class BackpressureTest {
    private final EventBus             bus  = new EventBus();
    private final ArrayDeque<Runnable> work = new ArrayDeque<>();
    private final Topic<Integer>       topic = bus.topic("work", Integer.class);

    @Test
    public void pendingKeepsHeadAndFullRejectsEntireBroadcast() throws Exception {
        List<Integer> normal = new ArrayList<>();
        List<Integer> once = new ArrayList<>();
        List<Integer> attempts = new ArrayList<>();
        AtomicInteger wakes = new AtomicInteger();
        topic.subscribe(normal::add);
        AsyncSubscription slow = topic.subscribeAsync(work::add, 2, n -> {
            attempts.add(n);
            return attempts.size() == 1 ? PENDING : CONSUMED;
        });
        Future<Void> first = topic.publish(1);
        work.remove().run();
        assertTrue(slow.isPending());
        Future<Void> second = topic.publish(2);
        topic.subscribeOnce(once::add);
        assertTrue(work.isEmpty());
        assertEquals(2, slow.size());
        assertFalse(first.isDone());
        assertFalse(second.isDone());
        assertInstanceOf(RejectedExecutionException.class, topic.publish(3).getCause());
        assertEquals(List.of(1, 2), normal);
        assertTrue(once.isEmpty());
        assertTrue(topic.onWritable(wakes::incrementAndGet));
        assertFalse(topic.onWritable(wakes::incrementAndGet));
        assertEquals(0, wakes.get());
        slow.resume();
        slow.resume();
        assertEquals(1, work.size());
        work.remove().run();
        first.get();
        assertEquals(1, wakes.get());
        Future<Void> third = topic.publish(3);
        assertEquals(List.of(1, 2, 3), normal);
        assertEquals(List.of(3), once);
        work.remove().run();
        work.remove().run();
        second.get();
        third.get();
        assertEquals(List.of(1, 1, 2, 3), attempts);
        assertEquals(0, slow.size());
        assertEquals(1, wakes.get());
        assertTrue(topic.onWritable(wakes::incrementAndGet));
        assertEquals(2, wakes.get());
    }

    @Test
    public void writableWaitsForAllQueues() throws Exception {
        AsyncSubscription first = topic.subscribeAsync(work::add, 1, n -> CONSUMED);
        AsyncSubscription second = topic.subscribeAsync(work::add, 1, n -> PENDING);
        AtomicInteger wakes = new AtomicInteger();
        Future<Void> message = topic.publish(1);
        assertTrue(topic.onWritable(wakes::incrementAndGet));
        work.remove().run();
        assertEquals(0, first.size());
        assertEquals(0, wakes.get());
        work.remove().run();
        assertTrue(second.unsubscribe());
        assertFalse(second.unsubscribe());
        assertEquals(1, wakes.get());
        assertFailed(message, CancellationException.class);
        Future<Void> next = topic.publish(2);
        work.remove().run();
        next.get();
    }

    @Test
    public void serialWaitsForAllListenersBeforeReleasingNext() throws Exception {
        Topic<Integer> serial = bus.serialTopic("serial", Integer.class, 1);
        AtomicInteger wakes = new AtomicInteger();
        List<Integer> attempts = new ArrayList<>();
        AsyncSubscription slow = serial.subscribeAsync(work::add, 3, n -> {
            attempts.add(n);
            return attempts.size() == 1 ? PENDING : CONSUMED;
        });
        serial.subscribe(work::add, n -> attempts.add(-n));
        Future<Void> first = serial.publish(1);
        Future<Void> second = serial.publish(2);
        assertEquals(2, slow.size());
        assertInstanceOf(RejectedExecutionException.class, serial.publish(3).getCause());
        assertTrue(serial.onWritable(wakes::incrementAndGet));
        work.remove().run();
        slow.resume();
        work.removeLast().run();
        assertEquals(1, work.size());
        assertFalse(first.isDone());
        assertEquals(0, wakes.get());
        work.remove().run();
        first.get();
        assertEquals(1, wakes.get());
        assertEquals(2, work.size());
        work.remove().run();
        work.remove().run();
        second.get();
        assertEquals(List.of(1, 1, -1, 2, -2), attempts);
    }

    @Test
    public void clearPendingCompletesQueuedFuturesAndPreservesOrdinarySnapshots() {
        for (TopicMode mode : TopicMode.values()) {
            Topic<Integer> channel = bus.topic(mode.name(), Integer.class, mode);
            List<Integer> seen = new ArrayList<>();
            channel.subscribe(seen::add);
            AsyncSubscription slow = channel.subscribeAsync(work::add, 2, n -> PENDING);
            Future<Void> first = channel.publish(1);
            Future<Void> second = channel.publish(2);
            work.remove().run();
            assertTrue(slow.isPending());
            bus.clearAllListener();
            slow.resume();
            assertTrue(work.isEmpty());
            assertFalse(slow.isActive());
            assertFalse(slow.isPending());
            assertEquals(0, slow.size());
            assertFailed(first, CancellationException.class);
            assertFailed(second, CancellationException.class);
            assertEquals(List.of(1, 2), seen);
        }
    }

    @Test
    public void stopOrFailureCancelsQueuedWork() {
        for (boolean stop : List.of(true, false)) {
            AsyncSubscription slow = topic.subscribeAsync(work::add, 2, n -> {
                if (stop) {
                    return STOP;
                }
                throw new IllegalStateException();
            });
            Future<Void> first = topic.publish(1);
            Future<Void> second = topic.publish(2);
            work.remove().run();
            Class<?> cause = stop ? CancellationException.class : IllegalStateException.class;
            assertFailed(first, cause);
            assertFailed(second, cause);
            assertFalse(slow.isActive());
            assertTrue(work.isEmpty());
        }
    }

    @Test
    public void executorRejectionAfterAdmissionIsNotRetryable() {
        assertThrows(IllegalArgumentException.class, () -> topic.subscribeAsync(work::add, 0, n -> CONSUMED));
        List<Integer> seen = new ArrayList<>();
        topic.subscribe(seen::add);
        Executor reject = task -> { throw new RejectedExecutionException(); };
        for (Executor executor : List.<Executor>of(reject, Runnable::run)) {
            AsyncSubscription sub = topic.subscribeAsync(executor, 1, n -> CONSUMED);
            assertFailed(topic.publish(1), RejectedExecutionException.class);
            assertFalse(sub.isActive());
        }
        assertEquals(List.of(1, 1), seen);
    }

    @Test
    public void earlyResumeWhileRunningIsNotLostAndCapacityIsHeld() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger count = new AtomicInteger();
        try (AsyncSubscription slow = topic.subscribeAsync(pool, 1, n -> {
            if (count.incrementAndGet() == 1) {
                entered.countDown();
                release.await();
                return PENDING;
            }
            return CONSUMED;
        })) {
            Future<Void> first = topic.publish(1);
            entered.await();
            assertEquals(1, slow.size());
            assertInstanceOf(RejectedExecutionException.class, topic.publish(2).getCause());
            slow.resume();
            slow.resume();
            release.countDown();
            first.get();
            assertEquals(2, count.get());
        } finally {
            release.countDown();
            pool.shutdownNow();
        }
    }

    @Test
    public void cancellationDuringCallbackCannotResurrectPending() {
        AtomicReference<AsyncSubscription> ref = new AtomicReference<>();
        ref.set(topic.subscribeAsync(work::add, 2, n -> {
            ref.get().close();
            return PENDING;
        }));
        Future<Void> first = topic.publish(1);
        Future<Void> second = topic.publish(2);
        work.remove().run();
        assertFailed(first, CancellationException.class);
        assertFailed(second, CancellationException.class);
        assertEquals(0, ref.get().size());
        assertTrue(work.isEmpty());
    }

    @Test
    public void concurrentPublishersNeverExceedCapacityOrPartiallyBroadcast() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        AtomicInteger delivered = new AtomicInteger();
        ArrayDeque<Integer> drained = new ArrayDeque<>();
        topic.subscribe(n -> delivered.incrementAndGet());
        AsyncSubscription sub = topic.subscribeAsync(work::add, 8, n -> {
            drained.add(n);
            return CONSUMED;
        });
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Callable<Future<Void>>> jobs = new ArrayList<>();
            for (int i = 0; i < 256; i++) {
                int value = i;
                jobs.add(() -> { start.await(); return topic.publish(value); });
            }
            List<java.util.concurrent.Future<Future<Void>>> results = new ArrayList<>();
            for (Callable<Future<Void>> job : jobs) {
                results.add(pool.submit(job));
            }
            start.countDown();
            int rejected = 0;
            for (var result : results) {
                if (result.get().getCause() instanceof RejectedExecutionException) {
                    rejected++;
                }
            }
            assertEquals(248, rejected);
            assertEquals(8, sub.size());
            assertEquals(8, delivered.get());
            assertEquals(1, work.size());
            while (!work.isEmpty()) {
                work.remove().run();
            }
            assertEquals(8, drained.size());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    public void releaseRacingWritableRegistrationNotifiesExactlyOnce() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        topic.subscribeAsync(work::add, 1, n -> CONSUMED);
        try {
            for (int i = 0; i < 500; i++) {
                Future<Void> first = topic.publish(i);
                AtomicInteger wakes = new AtomicInteger();
                assertInstanceOf(RejectedExecutionException.class, topic.publish(i).getCause());
                var consuming = pool.submit(work.remove());
                assertTrue(topic.onWritable(wakes::incrementAndGet));
                consuming.get();
                first.get();
                assertEquals(1, wakes.get());
            }
        } finally {
            pool.shutdownNow();
        }
    }

    private static void assertFailed(Future<Void> future, Class<?> cause) {
        assertTrue(future.isDone());
        assertInstanceOf(BusException.class, future.getCause());
        assertInstanceOf(cause, future.getCause().getCause());
    }
}
