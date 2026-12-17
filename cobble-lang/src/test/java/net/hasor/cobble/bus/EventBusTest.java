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
import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
public class EventBusTest {
    private final EventBus bus = new EventBus();

    @Test
    public void topicIdentityAndDeclarations() {
        assertSame(EventBus.global(), EventBus.global());
        Topic<String> topic = bus.topic("orders", String.class, TopicMode.SERIAL);
        assertTrue(bus.containsTopic("orders"));
        assertSame(topic, bus.topic("orders", String.class));
        assertNotSame(topic, EventBus.global().topic("orders", String.class));
        assertNotSame(topic, new EventBus().topic("orders", String.class));
        assertThrows(IllegalArgumentException.class, () -> bus.topic("orders", Integer.class));
        assertThrows(IllegalArgumentException.class, () -> bus.topic("orders", String.class, TopicMode.PARALLEL));
        assertThrows(IllegalArgumentException.class, () -> bus.topic(" ", String.class));
        assertThrows(IllegalArgumentException.class, () -> bus.serialTopic("x", String.class, 0));
        assertThrows(IllegalArgumentException.class, () -> bus.serialTopic("orders", String.class, 2));
    }

    @Test
    public void independentRegistrationsAndClearing() throws Exception {
        Topic<String> topic = bus.topic("events", String.class);
        List<String> received = new ArrayList<>();
        BusListener<String> listener = received::add;
        Subscription first = topic.subscribe(listener);
        Subscription second = topic.subscribe(listener);
        assertSame(topic, first.getTopic());
        first.close();
        assertFalse(first.unsubscribe());
        assertTrue(topic.subscribeOnce(listener).unsubscribe());
        topic.publish("one").get();
        assertEquals(List.of("one"), received);
        Subscription once = bus.topic("other", String.class).subscribeOnce(listener);
        bus.clearAllListener();
        assertFalse(once.isActive());
        assertFalse(second.isActive());
        assertEquals(0, topic.listenerCount());
        assertTrue(topic.publish("empty").isDone());
        assertSame(topic, bus.topic("events", String.class));
    }

    @Test
    public void parallelMessagesCanCompleteOutOfOrder() throws Exception {
        Topic<Integer> topic = bus.topic("parallel", Integer.class);
        assertEquals(TopicMode.PARALLEL, topic.getMode());
        ArrayDeque<Runnable> work = new ArrayDeque<>();
        List<Integer> seen = new ArrayList<>();
        Thread publisher = Thread.currentThread();
        topic.subscribe(i -> assertSame(publisher, Thread.currentThread()));
        topic.subscribe(work::add, seen::add);
        Future<Void> first = topic.publish(1);
        Future<Void> second = topic.publish(2);
        work.removeLast().run();
        second.get();
        assertFalse(first.isDone());
        work.remove().run();
        first.get();
        assertEquals(List.of(2, 1), seen);
    }

    @Test
    public void serialWaitsForBothExecutorsAndUsesPublicationSnapshot() throws Exception {
        Topic<Integer> topic = bus.topic("serial", Integer.class, TopicMode.SERIAL);
        ArrayDeque<Runnable> left = new ArrayDeque<>();
        ArrayDeque<Runnable> right = new ArrayDeque<>();
        List<Integer> seen = new ArrayList<>();
        topic.subscribe(seen::add);
        topic.subscribe(left::add, i -> {
        });
        topic.subscribe(right::add, i -> {
        });
        Future<Void> first = topic.publish(1);
        Subscription once = topic.subscribeOnce(left::add, i -> seen.add(i * 10));
        Future<Void> second = topic.publish(2);
        assertFalse(once.isActive());
        topic.clearListener();
        topic.subscribe(i -> seen.add(-i));
        Future<Void> third = topic.publish(3);
        left.remove().run();
        assertFalse(first.isDone());
        assertEquals(List.of(1), seen);
        right.remove().run();
        first.get();
        assertEquals(List.of(1, 2), seen);
        right.remove().run();
        left.remove().run();
        assertFalse(second.isDone());
        left.remove().run();
        second.get();
        third.get();
        assertEquals(List.of(1, 2, 20, -3), seen);
    }

    @Test
    public void capacityAndCancellationDoNotSkipWorkOrConsumeOnceOnRejection() throws Exception {
        Topic<Integer> topic = bus.serialTopic("bounded", Integer.class, 1);
        ArrayDeque<Runnable> work = new ArrayDeque<>();
        List<Integer> seen = new ArrayList<>();
        topic.subscribe(work::add, seen::add);
        assertTrue(topic.publish(1).cancel());
        Future<Void> second = topic.publish(2);
        Subscription once = topic.subscribeOnce(i -> seen.add(i * 10));
        assertInstanceOf(RejectedExecutionException.class, topic.publish(3).getCause());
        assertTrue(once.isActive());
        assertEquals(1, work.size());
        work.remove().run();
        work.remove().run();
        second.get();
        Future<Void> fourth = topic.publish(4);
        work.remove().run();
        fourth.get();
        assertEquals(List.of(1, 2, 40, 4), seen);
    }

    @Test
    public void externallyCompletedFutureCannotAdvanceSerialQueue() throws Exception {
        Topic<Integer> topic = bus.topic("external", Integer.class, TopicMode.SERIAL);
        ArrayDeque<Runnable> work = new ArrayDeque<>();
        List<Integer> seen = new ArrayList<>();
        topic.subscribeOnce(work::add, seen::add);
        topic.subscribe(i -> seen.add(-i));
        Future<Void> first = topic.publish(1);
        Future<Void> second = topic.publish(2);
        first.completed(null);
        assertFalse(second.isDone());
        assertEquals(List.of(-1), seen);
        work.remove().run();
        second.get();
        assertEquals(List.of(-1, 1, -2), seen);
    }

    @Test
    public void failureAndRejectionDoNotStopDelivery() throws Exception {
        Topic<Integer> topic = bus.topic("errors", Integer.class, TopicMode.SERIAL);
        ArrayDeque<Runnable> work = new ArrayDeque<>();
        List<Integer> seen = new ArrayList<>();
        topic.subscribeOnce(i -> {
            throw new IllegalStateException();
        });
        topic.subscribeOnce(task -> {
            throw new RejectedExecutionException();
        }, seen::add);
        topic.subscribeOnce(work::add, i -> {
            throw new AssertionError();
        });
        topic.subscribe(seen::add);
        Future<Void> first = topic.publish(1);
        Future<Void> second = topic.publish(2);
        assertFalse(first.isDone());
        work.remove().run();
        Throwable failure = assertThrows(ExecutionException.class, first::get).getCause();
        assertInstanceOf(BusException.class, failure);
        assertInstanceOf(IllegalStateException.class, failure.getCause());
        assertEquals(2, failure.getSuppressed().length);
        second.get();
        assertEquals(List.of(1, 2), seen);
    }

    @Test
    public void reentrantSerialPublicationUsesConstantStack() throws Exception {
        Topic<Integer> topic = bus.topic("recursive", Integer.class, TopicMode.SERIAL);
        AtomicInteger count = new AtomicInteger();
        topic.subscribe(i -> {
            count.incrementAndGet();
            if (i < 20000) {
                topic.publish(i + 1);
            }
        });
        topic.publish(1).get();
        assertEquals(20000, count.get());
    }

    @Test
    public void realExecutorsCanRunTogetherAndRemainCallerOwned() throws Exception {
        ExecutorService left = Executors.newSingleThreadExecutor();
        ExecutorService right = Executors.newSingleThreadExecutor();
        try {
            Topic<Integer> topic = bus.topic("pools", Integer.class, TopicMode.SERIAL);
            CountDownLatch started = new CountDownLatch(2);
            BusListener<Integer> listener = i -> {
                started.countDown();
                assertTrue(started.await(5, TimeUnit.SECONDS));
            };
            topic.subscribe(left, listener);
            topic.subscribe(right, listener);
            topic.publish(1).get();
            bus.clearAllListener();
            assertFalse(left.isShutdown());
            assertFalse(right.isShutdown());
        } finally {
            left.shutdownNow();
            right.shutdownNow();
        }
    }

    @Test
    public void concurrentPublishersAndAsyncCompletionNeverOverlapSerialMessages() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            Topic<Integer> topic = bus.topic("race", Integer.class, TopicMode.SERIAL);
            AtomicReference<Integer> active = new AtomicReference<>();
            AtomicInteger once = new AtomicInteger();
            topic.subscribeOnce(i -> once.incrementAndGet());
            topic.subscribe(i -> assertTrue(active.compareAndSet(null, i)));
            topic.subscribe(pool, i -> assertTrue(active.compareAndSet(i, null)));
            List<java.util.concurrent.Future<Future<Void>>> results = new ArrayList<>();
            for (int i = 0; i < 3000; i++) {
                int value = i;
                results.add(pool.submit(() -> topic.publish(value)));
            }
            for (java.util.concurrent.Future<Future<Void>> result : results) {
                result.get().get();
            }
            assertNull(active.get());
            assertEquals(1, once.get());
        } finally {
            pool.shutdownNow();
        }
    }
}
