/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.hasor.cobble.concurrent.future.BasicFuture;
import net.hasor.cobble.concurrent.future.Future;

final class EventDispatch<T> {
    private final String                 topic;
    final         T                      message;
    private final List<ListenerEntry<T>> listeners;
    private final BasicFuture<Void>      future = new BasicFuture<>();
    private final AtomicInteger          remaining;
    private       BusException           failure;
    private       Runnable               resume;
    private volatile boolean             ready;

    EventDispatch(String topic, T message, List<ListenerEntry<T>> listeners) {
        this.topic = topic;
        this.message = message;
        this.listeners = listeners;
        // 派发循环也占一个计数，防止直接执行的回调提前推进队列。
        this.remaining = new AtomicInteger(listeners.size() + 1);
    }

    Future<Void> future() {
        return future;
    }

    boolean isReady() {
        return ready;
    }

    /** 返回 true 表示所有监听器已完成，调用方可以继续派发。 */
    boolean dispatch(Runnable resume) {
        this.resume = resume;
        this.ready = true;
        for (ListenerEntry<T> entry : listeners) {
            try {
                entry.dispatch(this);
            } catch (Throwable e) {
                settle(e);
            }
        }
        if (remaining.decrementAndGet() == 0) {
            complete();
            return true;
        }
        return false;
    }

    // 每个订阅必须且只能结算一次，包括在串行派发前取消的有界订阅。
    void settle(Throwable error) {
        if (error != null) {
            failed(error);
        }
        if (remaining.decrementAndGet() == 0) {
            try {
                complete();
            } finally {
                if (resume != null) {
                    resume.run();
                }
            }
        }
    }

    private synchronized void failed(Throwable cause) {
        if (failure == null) {
            failure = new BusException(topic, cause);
        } else {
            failure.addSuppressed(cause);
        }
    }

    private void complete() {
        try {
            if (failure == null) {
                future.completed(null);
            } else {
                future.failed(failure);
            }
        } catch (Throwable error) {
            // BasicFuture 的用户回调可能抛出 Error，不能让串行队列停在当前消息。
            System.getLogger(EventDispatch.class.getName()).log(System.Logger.Level.ERROR, "Future callback failed on topic " + topic, error);
        }
    }
}
