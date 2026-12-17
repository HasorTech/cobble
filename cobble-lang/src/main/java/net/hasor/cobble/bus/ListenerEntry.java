/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
import java.util.concurrent.Executor;

abstract class ListenerEntry<T> implements Subscription {
    final            DefaultTopic<T> topic;
    final            boolean         once;
    private volatile boolean         active = true;

    ListenerEntry(DefaultTopic<T> topic, boolean once) {
        this.topic = topic;
        this.once = once;
    }

    static <T> ListenerEntry<T> regular(DefaultTopic<T> topic, Executor executor, BusListener<? super T> listener, boolean once) {
        return new ListenerEntry<>(topic, once) {
            @Override
            void dispatch(EventDispatch<T> event) {
                executor.execute(() -> {
                    Throwable failure = null;
                    try {
                        listener.onEvent(event.message);
                    } catch (Throwable e) {
                        failure = e;
                    }
                    event.settle(failure);
                });
            }
        };
    }

    abstract void dispatch(EventDispatch<T> event);

    // 准入检查和预留只在主题锁内执行。普通订阅不占用容量。
    boolean full() {
        return false;
    }

    void reserve(EventDispatch<T> event) {
    }

    void cancelQueued(Throwable cause) {
    }

    @Override
    public Topic<T> getTopic() {
        return topic;
    }

    @Override
    public boolean isActive() {
        return active;
    }

    void deactivate() {
        active = false;
    }

    @Override
    public boolean unsubscribe() {
        return topic.remove(this);
    }
}
