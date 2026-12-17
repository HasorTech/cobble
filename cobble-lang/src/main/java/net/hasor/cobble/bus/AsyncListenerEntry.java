/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
import java.util.ArrayDeque;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

/** 主题锁保护队列、阶段和唤醒标记。执行器、监听器和 Future 的回调始终在锁外运行。 */
final class AsyncListenerEntry<T> extends ListenerEntry<T> implements AsyncSubscription {
    private enum Phase { IDLE, QUEUED, RUNNING, PENDING }

    private final ArrayDeque<EventDispatch<T>> queue = new ArrayDeque<>();
    private final Executor                     executor;
    private final AsyncBusListener<? super T>  listener;
    private final int                          capacity;
    private       Phase                        phase = Phase.IDLE;
    private       boolean                      resumed;

    AsyncListenerEntry(DefaultTopic<T> topic, Executor executor, int capacity, AsyncBusListener<? super T> listener) {
        super(topic, false);
        this.executor = executor;
        this.listener = listener;
        this.capacity = capacity;
    }

    @Override
    boolean full() {
        return occupied() >= capacity;
    }

    private int occupied() {
        return queue.size() + (phase == Phase.RUNNING ? 1 : 0);
    }

    @Override
    public int size() {
        synchronized (topic.lock) {
            return occupied();
        }
    }

    @Override
    public boolean isPending() {
        synchronized (topic.lock) {
            return phase == Phase.PENDING;
        }
    }

    @Override
    void reserve(EventDispatch<T> event) {
        queue.addLast(event);
    }

    @Override
    void dispatch(EventDispatch<T> event) {
        schedule();
    }

    @Override
    public void resume() {
        synchronized (topic.lock) {
            if (!isActive()) {
                return;
            }
            if (phase == Phase.RUNNING) {
                // 下游可能在回调返回 PENDING 前就发出通知。
                resumed = true;
                return;
            }
            if (phase != Phase.PENDING) {
                return;
            }
            phase = Phase.IDLE;
        }
        schedule();
    }

    private void schedule() {
        synchronized (topic.lock) {
            // 串行主题在发布时预留容量，轮到这条消息派发后才能执行。
            if (!isActive() || phase != Phase.IDLE || queue.isEmpty() || !queue.getFirst().isReady()) {
                return;
            }
            phase = Phase.QUEUED;
        }
        Delivery delivery = new Delivery();
        try {
            executor.execute(delivery);
        } catch (Throwable error) {
            topic.remove(this, error);
        } finally {
            delivery.submitter = null;
        }
    }

    private final class Delivery implements Runnable {
        private volatile Thread submitter = Thread.currentThread();

        @Override
        public void run() {
            // 防止 CallerRunsPolicy 让发布者执行耗时工作，或在连续恢复时递归提交。
            if (submitter == Thread.currentThread()) {
                topic.remove(AsyncListenerEntry.this, new RejectedExecutionException("Async subscription requires an asynchronous executor"));
                return;
            }
            consume();
        }
    }

    private void consume() {
        EventDispatch<T> event;
        synchronized (topic.lock) {
            if (!isActive()) {
                return;
            }
            phase = Phase.RUNNING;
            resumed = false;
            event = queue.removeFirst();
        }
        Throwable failure = null;
        ConsumeStatus status = null;
        try {
            status = Objects.requireNonNull(listener.onEvent(event.message), "consume status");
            if (status == ConsumeStatus.STOP) {
                failure = new CancellationException("Stopped by consumer");
            }
        } catch (Throwable error) {
            failure = error;
        }
        if (failure != null) {
            topic.remove(this, failure);
        }
        boolean retry = status == ConsumeStatus.PENDING;
        synchronized (topic.lock) {
            phase = Phase.IDLE;
            if (retry && isActive()) {
                queue.addFirst(event);
                if (!resumed) {
                    phase = Phase.PENDING;
                }
            } else if (retry) {
                retry = false;
                failure = new CancellationException("Subscription closed while consuming");
            }
        }
        if (!retry) {
            event.settle(failure);
            topic.signalWritable();
        }
        schedule();
    }

    @Override
    void cancelQueued(Throwable cause) {
        ArrayDeque<EventDispatch<T>> cancelled;
        synchronized (topic.lock) {
            // 正在执行的回调独立持有当前消息，由 consume 负责结算。
            cancelled = new ArrayDeque<>(queue);
            queue.clear();
            if (phase != Phase.RUNNING) {
                phase = Phase.IDLE;
            }
        }
        cancelled.forEach(event -> event.settle(cause));
    }
}
