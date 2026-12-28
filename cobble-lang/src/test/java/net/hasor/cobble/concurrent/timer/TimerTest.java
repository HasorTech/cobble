/*
 * Copyright 2015-2022 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.concurrent.timer;
import java.lang.management.ManagementFactory;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import net.hasor.cobble.reflect.FieldUtils;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@org.junit.jupiter.api.Timeout(15)
public class TimerTest {
    @Test
    void idleWorkerSleepsUntilAnEarlierDeadlineArrives() throws Exception {
        // 即使地址刷新任务跨越数千圈，空闲期间也不应逐毫秒或逐圈唤醒。
        var thread = new AtomicReference<Thread>();
        var timer = new HashedWheelTimer(task -> {
            thread.set(new Thread(task));
            return thread.get();
        }, 1, TimeUnit.MILLISECONDS, 4);
        try {
            var longTask = timer.newTimeout(t -> {
            }, 60, TimeUnit.SECONDS);
            var ready = new CountDownLatch(1);
            timer.newTimeout(t -> ready.countDown(), 0, TimeUnit.MILLISECONDS);
            assertTrue(ready.await(2, TimeUnit.SECONDS));
            long id = thread.get().getId();
            var threads = ManagementFactory.getThreadMXBean();
            long before = threads.getThreadInfo(id).getWaitedCount();
            Thread.sleep(250);
            long waits = threads.getThreadInfo(id).getWaitedCount() - before;
            assertTrue(waits < 10, "idle waits: " + waits);

            // 新任务必须打断长等待，长任务仍然保留。
            var fired = new CountDownLatch(1);
            long start = System.nanoTime();
            timer.newTimeout(t -> fired.countDown(), 20, TimeUnit.MILLISECONDS);
            assertTrue(fired.await(1, TimeUnit.SECONDS));
            assertTrue(System.nanoTime() - start >= TimeUnit.MILLISECONDS.toNanos(20));
            assertEquals(1, timer.pendingTimeouts());
            assertTrue(longTask.cancel());
        } finally {
            timer.stop();
        }
    }

    @Test
    void emptyWheelParksAgainAfterTheLastCancellation() throws Exception {
        var thread = new AtomicReference<Thread>();
        var timer = new HashedWheelTimer(task -> {
            thread.set(new Thread(task));
            return thread.get();
        }, 1, TimeUnit.MILLISECONDS);
        try {
            timer.start();
            awaitState(thread.get(), Thread.State.WAITING);

            // 插入远期任务进入定时等待，取消最后一项后应回到无限期等待。
            var task = timer.newTimeout(t -> {
            }, 1, TimeUnit.MINUTES);
            awaitState(thread.get(), Thread.State.TIMED_WAITING);
            assertTrue(task.cancel());
            awaitState(thread.get(), Thread.State.WAITING);
            assertEquals(0, timer.pendingTimeouts());

            // 空队列重新接收任务时也必须唤醒工作线程。
            var done = new CountDownLatch(1);
            timer.newTimeout(t -> done.countDown(), 0, TimeUnit.MILLISECONDS);
            assertTrue(done.await(1, TimeUnit.SECONDS));
        } finally {
            timer.stop();
        }
        assertFalse(thread.get().isAlive());
    }

    @Test
    void differentProducersWakeTheSameParkedWorker() throws Exception {
        var worker = new AtomicReference<Thread>();
        var timer = new HashedWheelTimer(task -> {
            worker.set(new Thread(task));
            return worker.get();
        }, 1, TimeUnit.MILLISECONDS);
        var producers = Executors.newFixedThreadPool(16);
        try {
            timer.start();
            Thread expected = worker.get();
            // 每次都等空轮重新休眠，再由另一个提交线程单独唤醒它。
            for (int i = 0; i < 16; i++) {
                awaitState(expected, Thread.State.WAITING);
                var fired = new CompletableFuture<Thread>();
                producers.submit(() -> timer.newTimeout(t -> fired.complete(Thread.currentThread()), 0, TimeUnit.MILLISECONDS)).get(2, TimeUnit.SECONDS);
                assertSame(expected, fired.get(2, TimeUnit.SECONDS));
            }
            assertEquals(0, timer.pendingTimeouts());
        } finally {
            producers.shutdownNow();
            timer.stop();
        }
    }

    private void awaitState(Thread thread, Thread.State expected) throws InterruptedException {
        long start = System.nanoTime();
        while (thread.getState() != expected && System.nanoTime() - start < TimeUnit.SECONDS.toNanos(2)) {
            Thread.sleep(1);
        }
        assertEquals(expected, thread.getState());
    }

    @Test
    void cancellationInsideExpiringBucketReleasesCapacityOnce() throws Exception {
        // 先占住工作线程，将两个到期任务放进同一个槽。第一个任务在回调中取消第二个。
        var timer = new HashedWheelTimer(1, TimeUnit.MILLISECONDS, 1);
        var release = new CountDownLatch(1);
        try {
            var entered = new CountDownLatch(1);
            timer.newTimeout(t -> {
                entered.countDown();
                release.await();
            }, 0, TimeUnit.MILLISECONDS);
            assertTrue(entered.await(2, TimeUnit.SECONDS));
            var second = new AtomicReference<Timeout>();
            var cancelled = new CompletableFuture<Boolean>();
            var calls = new AtomicInteger();
            timer.newTimeout(t -> cancelled.complete(second.get().cancel()), 0, TimeUnit.MILLISECONDS);
            second.set(timer.newTimeout(t -> calls.incrementAndGet(), 0, TimeUnit.MILLISECONDS));
            release.countDown();
            assertTrue(cancelled.get(2, TimeUnit.SECONDS));

            // 再等一次定时回调，确保取消队列也已处理。
            var drained = new CountDownLatch(1);
            timer.newTimeout(t -> drained.countDown(), 10, TimeUnit.MILLISECONDS);
            assertTrue(drained.await(2, TimeUnit.SECONDS));
            assertEquals(0, calls.get());
            assertTrue(second.get().isCancelled());
            assertFalse(second.get().cancel());
            assertEquals(0, timer.pendingTimeouts());
        } finally {
            release.countDown();
            timer.stop();
        }
    }

    @Test
    void cancellationFreesTheLastPermitBeforeTheWorkerCanUnlinkIt() throws Exception {
        // 工作线程被回调占用时，取消也必须立即归还容量。
        var timer = new HashedWheelTimer(Executors.defaultThreadFactory(), 1, TimeUnit.MILLISECONDS, 8, 1);
        var release = new CountDownLatch(1);
        try {
            var entered = new CountDownLatch(1);
            timer.newTimeout(t -> {
                entered.countDown();
                release.await();
            }, 0, TimeUnit.MILLISECONDS);
            assertTrue(entered.await(2, TimeUnit.SECONDS));
            var first = timer.newTimeout(t -> {
            }, 1, TimeUnit.MINUTES);
            assertThrows(RejectedExecutionException.class, () -> timer.newTimeout(t -> {
            }, 1, TimeUnit.MINUTES));
            assertEquals(1, timer.pendingTimeouts());
            assertTrue(first.cancel());
            assertEquals(0, timer.pendingTimeouts());
            // 任务还在提交队列，取消时无需再向工作线程投递一次。
            var cancellations = (Queue<?>) FieldUtils.readField(timer, "cancelledTimeouts", true);
            assertTrue(cancellations.isEmpty());

            var done = new CountDownLatch(1);
            var next = timer.newTimeout(t -> done.countDown(), 1, TimeUnit.MILLISECONDS);
            release.countDown();
            assertTrue(done.await(2, TimeUnit.SECONDS));
            assertTrue(next.isExpired());
            assertFalse(next.cancel());
            assertEquals(0, timer.pendingTimeouts());
        } finally {
            release.countDown();
            timer.stop();
        }
    }

    @Test
    void laterSlotsKeepTheirLowerBoundsUntilTheyCanChangeTheWakeup() throws Exception {
        var timer = new HashedWheelTimer(10, TimeUnit.MILLISECONDS, 8);
        try {
            // 让每个槽都有多轮任务，按照实际入槽结果分组，避免依赖线程启动时刻。
            var tasks = new ArrayList<Timeout>();
            var delivered = new LinkedBlockingQueue<Timeout>();
            for (int i = 0; i < 32; i++) {
                tasks.add(timer.newTimeout(delivered::add, 1_000 + i * 10L, TimeUnit.MILLISECONDS));
            }
            awaitDispatch(timer);
            var slots = new LinkedHashMap<Object, List<Timeout>>();
            for (var task : tasks) {
                var slot = FieldUtils.readField(task, "bucket", true);
                slots.computeIfAbsent(slot, key -> new ArrayList<>()).add(task);
            }
            assertTrue(slots.size() >= 4);

            // 保留全局最早任务，取消其余各槽的最早任务。同步回调自身也会使用一个槽。
            var first = slots.remove(FieldUtils.readField(tasks.get(0), "bucket", true));
            for (var group : slots.values()) {
                assertTrue(group.get(0).cancel());
            }
            awaitDispatch(timer);
            int deferred = 0;
            for (var entry : slots.entrySet()) {
                var removed = entry.getValue().get(0);
                assertNull(FieldUtils.readField(removed, "bucket", true));
                var lowerBound = FieldUtils.readField(entry.getKey(), "deadline", true);
                if (lowerBound.equals(FieldUtils.readField(removed, "deadline", true))) {
                    deferred++;
                }
            }
            assertTrue(deferred > 0);

            // 去掉原先最近的槽后，工作线程应按剩余任务重新选定唤醒时间。
            first.forEach(Timeout::cancel);
            var live = tasks.stream().filter(t -> !t.isCancelled()).toList();
            assertEquals(live.size(), timer.pendingTimeouts());
            var received = new ArrayList<Timeout>();
            for (int i = 0; i < live.size(); i++) {
                var task = delivered.poll(2, TimeUnit.SECONDS);
                assertNotNull(task);
                received.add(task);
            }
            assertEquals(Set.copyOf(live), Set.copyOf(received));
            assertEquals(0, timer.pendingTimeouts());
        } finally {
            timer.stop();
        }
    }

    private void awaitDispatch(HashedWheelTimer timer) throws InterruptedException {
        var done = new CountDownLatch(1);
        // 取消和注册分两条队列处理，跨过一次调度，确保已处理此前的所有取消。
        timer.newTimeout(t -> {
            timer.newTimeout(next -> done.countDown(), 0, TimeUnit.MILLISECONDS);
        }, 0, TimeUnit.MILLISECONDS);
        assertTrue(done.await(2, TimeUnit.SECONDS));
    }

    @Test
    void cancellingEarliestDeadlinePreservesLaterRoundsInTheSameSlot() throws Exception {
        // 只用一个槽，逆序登记几个跨圈的任务。
        var timer = new HashedWheelTimer(1, TimeUnit.MILLISECONDS, 1);
        try {
            var finished = new CountDownLatch(2);
            var order = new ArrayList<Integer>();
            long start = System.nanoTime();
            timer.newTimeout(t -> {
                order.add(2);
                finished.countDown();
            }, 180, TimeUnit.MILLISECONDS);
            timer.newTimeout(t -> {
                order.add(1);
                finished.countDown();
            }, 90, TimeUnit.MILLISECONDS);
            var earliest = timer.newTimeout(t -> order.add(0), 50, TimeUnit.MILLISECONDS);
            var loaded = new CountDownLatch(1);
            timer.newTimeout(t -> loaded.countDown(), 1, TimeUnit.MILLISECONDS);
            assertTrue(loaded.await(1, TimeUnit.SECONDS));
            assertTrue(earliest.cancel());

            assertTrue(finished.await(2, TimeUnit.SECONDS));
            assertTrue(System.nanoTime() - start >= TimeUnit.MILLISECONDS.toNanos(180));
            assertEquals(List.of(1, 2), order);
            assertEquals(0, timer.pendingTimeouts());
        } finally {
            timer.stop();
        }
    }

    @Test
    void stopCollectsQueuedAndBucketedTasksWhileTheWorkerIsInACallback() throws Exception {
        var timer = new HashedWheelTimer(1, TimeUnit.MILLISECONDS, 1);
        try {
            // 已入槽的任务与回调期间刚提交的任务，都应由 stop 一并收回。
            var bucketed = timer.newTimeout(t -> {
            }, Long.MAX_VALUE, TimeUnit.DAYS);
            var entered = new CountDownLatch(1);
            var block = new CountDownLatch(1);
            timer.newTimeout(t -> {
                entered.countDown();
                try {
                    block.await();
                } catch (InterruptedException stopped) {
                    Thread.currentThread().interrupt();
                }
            }, 0, TimeUnit.MILLISECONDS);
            assertTrue(entered.await(2, TimeUnit.SECONDS));
            var queued = timer.newTimeout(t -> {
            }, 1, TimeUnit.MINUTES);
            var cancelled = timer.newTimeout(t -> {
            }, 1, TimeUnit.MINUTES);
            assertTrue(cancelled.cancel());
            assertEquals(Set.of(bucketed, queued), timer.stop());
            assertEquals(0, timer.pendingTimeouts());
            assertTrue(bucketed.isCancelled());
            assertTrue(queued.isCancelled());
        } finally {
            timer.stop();
        }
    }

    @Test
    void backloggedShardYieldsToOtherProducersAndSharesTheCapacityLimit() throws Exception {
        // 暂停唯一的工作线程，让新任务在同一个时间槽中按入槽顺序执行。
        var timer = new HashedWheelTimer(Executors.defaultThreadFactory(), 1, TimeUnit.MILLISECONDS, 1, 9);
        var release = new CountDownLatch(1);
        var producers = Executors.newFixedThreadPool(8);
        try {
            var entered = new CountDownLatch(1);
            timer.newTimeout(t -> {
                entered.countDown();
                release.await();
            }, 0, TimeUnit.MILLISECONDS);
            assertTrue(entered.await(2, TimeUnit.SECONDS));

            // 同一提交者留下多轮待清理项。它们占用队列位置，但不再占用容量。
            for (int i = 0; i < 4096; i++) {
                assertTrue(timer.newTimeout(t -> {
                }, 1, TimeUnit.MINUTES).cancel());
            }
            var order = new LinkedBlockingQueue<Integer>();
            timer.newTimeout(t -> order.add(0), 0, TimeUnit.MILLISECONDS);
            for (int i = 1; i <= 8; i++) {
                int id = i;
                producers.submit(() -> timer.newTimeout(t -> order.add(id), 0, TimeUnit.MILLISECONDS)).get(2, TimeUnit.SECONDS);
            }
            assertEquals(9, timer.pendingTimeouts());
            assertThrows(RejectedExecutionException.class, () -> timer.newTimeout(t -> {
            }, 0, TimeUnit.MILLISECONDS));

            // 其它分片不必等待积压全部清空，所有已获准任务都只执行一次。
            release.countDown();
            var received = new ArrayList<Integer>();
            for (int i = 0; i < 9; i++) {
                var id = order.poll(2, TimeUnit.SECONDS);
                assertNotNull(id);
                received.add(id);
            }
            assertNotEquals(0, received.get(0));
            assertEquals(Set.of(0, 1, 2, 3, 4, 5, 6, 7, 8), Set.copyOf(received));
            assertEquals(0, timer.pendingTimeouts());
        } finally {
            release.countDown();
            producers.shutdownNow();
            timer.stop();
        }
    }

    @Test
    void concurrentRegistrationsAndCancellationsLeaveOnlyLiveTasksForStop() throws Exception {
        // 让注册和取消跨过单批处理上限，保留少量任务核对停机清单。
        var timer = new HashedWheelTimer(1, TimeUnit.MILLISECONDS);
        var producers = Executors.newFixedThreadPool(8);
        try {
            var start = new CountDownLatch(1);
            var live = ConcurrentHashMap.<Timeout>newKeySet();
            var completed = new ArrayList<Future<?>>();
            for (int i = 0; i < 8; i++) {
                completed.add(producers.submit(() -> {
                    start.await();
                    for (int j = 0; j < 25_000; j++) {
                        var timeout = timer.newTimeout(t -> {
                        }, 60_000 + j % 1024, TimeUnit.MILLISECONDS);
                        if (j % 1000 == 0) {
                            live.add(timeout);
                        } else {
                            assertTrue(timeout.cancel());
                            assertFalse(timeout.cancel());
                        }
                    }
                    return null;
                }));
            }
            start.countDown();
            for (var result : completed) {
                result.get(10, TimeUnit.SECONDS);
            }
            assertEquals(200, live.size());
            assertEquals(live.size(), timer.pendingTimeouts());

            // 停机必须同时收回槽内与尚未分配到槽的任务。
            assertEquals(live, timer.stop());
            assertTrue(live.stream().allMatch(Timeout::isCancelled));
            assertEquals(0, timer.pendingTimeouts());
            assertThrows(IllegalStateException.class, () -> timer.newTimeout(t -> {
            }, 1, TimeUnit.MILLISECONDS));
            assertEquals(0, timer.pendingTimeouts());
            assertTrue(timer.stop().isEmpty());
        } finally {
            producers.shutdownNow();
            timer.stop();
        }
    }

    @Test
    void stopRacingWithSubmissionsReturnsExactlyTheUncancelledTasks() throws Exception {
        var timer = new HashedWheelTimer(1, TimeUnit.MILLISECONDS);
        int producers = 8;
        var callers = Executors.newFixedThreadPool(producers + 1);
        try {
            var start = new CyclicBarrier(producers + 2);
            var work = new ArrayList<Future<List<Timeout>>>();
            var unexpected = new AtomicInteger();
            TimerTask task = t -> unexpected.incrementAndGet();
            for (int i = 0; i < producers; i++) {
                work.add(callers.submit(() -> {
                    var retained = new ArrayList<Timeout>();
                    retained.add(timer.newTimeout(task, 1, TimeUnit.MINUTES));
                    start.await(5, TimeUnit.SECONDS);
                    for (int j = 0; j < 2000; j++) {
                        Timeout registered;
                        try {
                            registered = timer.newTimeout(task, 1, TimeUnit.MINUTES);
                        } catch (IllegalStateException stopped) {
                            break;
                        }
                        if (j % 2 == 0 || !registered.cancel()) {
                            retained.add(registered);
                        }
                    }
                    return retained;
                }));
            }

            // 每个提交者先保留一个在途任务。两个关闭调用中只有一个能取回任务清单。
            var concurrentStop = callers.submit(() -> {
                start.await(5, TimeUnit.SECONDS);
                return timer.stop();
            });
            start.await(5, TimeUnit.SECONDS);
            var local = timer.stop();
            var other = concurrentStop.get(5, TimeUnit.SECONDS);
            assertNotEquals(local.isEmpty(), other.isEmpty());
            var stopped = local.isEmpty() ? other : local;
            var expected = new ArrayList<Timeout>();
            for (var result : work) {
                expected.addAll(result.get(5, TimeUnit.SECONDS));
            }
            assertEquals(Set.copyOf(expected), stopped);
            assertTrue(stopped.stream().allMatch(Timeout::isCancelled));
            assertEquals(0, unexpected.get());
            assertEquals(0, timer.pendingTimeouts());
            assertThrows(IllegalStateException.class, () -> timer.newTimeout(task, 0, TimeUnit.MILLISECONDS));
        } finally {
            callers.shutdownNow();
            timer.stop();
        }
    }

    @Test
    void concurrentCancellationAndExpiryHaveOneWinnerPerTask() throws Exception {
        var timer = new HashedWheelTimer(1, TimeUnit.MILLISECONDS, 8);
        var callers = Executors.newFixedThreadPool(8);
        try {
            // 部分任务到期时与取消竞争，未取消的任务必须且只能执行一次。
            int count = 16_000;
            var settled = new CountDownLatch(count);
            var calls = new AtomicInteger();
            var cancelled = new AtomicInteger();
            var work = new ArrayList<Future<?>>();
            for (int i = 0; i < 8; i++) {
                work.add(callers.submit(() -> {
                    for (int j = 0; j < count / 8; j++) {
                        var task = timer.newTimeout(t -> {
                            calls.incrementAndGet();
                            settled.countDown();
                        }, j % 3, TimeUnit.MILLISECONDS);
                        if (j % 4 != 0 && task.cancel()) {
                            cancelled.incrementAndGet();
                            settled.countDown();
                        }
                    }
                }));
            }
            for (var result : work) {
                result.get(5, TimeUnit.SECONDS);
            }
            assertTrue(settled.await(3, TimeUnit.SECONDS));
            assertEquals(Set.of(), timer.stop());
            assertEquals(count, calls.get() + cancelled.get());
            assertTrue(calls.get() >= count / 4);
            assertTrue(cancelled.get() > 0);
            assertEquals(0, timer.pendingTimeouts());
        } finally {
            callers.shutdownNow();
            timer.stop();
        }
    }
}
