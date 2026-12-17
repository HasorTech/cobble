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
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import net.hasor.cobble.concurrent.future.BasicFuture;
import net.hasor.cobble.concurrent.future.Future;

final class DefaultTopic<T> implements Topic<T> {
    private static final Executor                     DIRECT    = Runnable::run;
    private final        String                       name;
    private final        Class<T>                     type;
    private final        TopicMode                    mode;
    private final        int                          capacity;
    private final        ArrayDeque<EventDispatch<T>> pending;
    final                Object                       lock      = new Object();
    private              Runnable                     writable;
    private              boolean                      running;
    private              boolean                      hasOnce;
    // 订阅变更时替换列表，已发布的消息可直接共享旧快照。
    private              List<ListenerEntry<T>>       listeners = List.of();

    DefaultTopic(String name, Class<T> type, TopicMode mode, int capacity) {
        this.name = name;
        this.type = type;
        this.mode = mode;
        this.capacity = capacity;
        this.pending = mode == TopicMode.SERIAL ? new ArrayDeque<>() : null;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Class<T> getType() {
        return type;
    }

    @Override
    public TopicMode getMode() {
        return mode;
    }

    int queueCapacity() {
        return capacity;
    }

    @Override
    public Subscription subscribe(BusListener<? super T> listener) {
        return subscribe(DIRECT, listener);
    }

    @Override
    public Subscription subscribe(Executor executor, BusListener<? super T> listener) {
        return register(executor, listener, false);
    }

    @Override
    public Subscription subscribeOnce(BusListener<? super T> listener) {
        return subscribeOnce(DIRECT, listener);
    }

    @Override
    public Subscription subscribeOnce(Executor executor, BusListener<? super T> listener) {
        return register(executor, listener, true);
    }

    @Override
    public AsyncSubscription subscribeAsync(Executor executor, int capacity, AsyncBusListener<? super T> listener) {
        Objects.requireNonNull(executor, "executor");
        Objects.requireNonNull(listener, "listener");
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        AsyncListenerEntry<T> entry = new AsyncListenerEntry<>(this, executor, capacity, listener);
        add(entry);
        return entry;
    }

    private Subscription register(Executor executor, BusListener<? super T> listener, boolean once) {
        Objects.requireNonNull(executor, "executor");
        Objects.requireNonNull(listener, "listener");
        ListenerEntry<T> entry = ListenerEntry.regular(this, executor, listener, once);
        add(entry);
        return entry;
    }

    private void add(ListenerEntry<T> entry) {
        synchronized (lock) {
            List<ListenerEntry<T>> updated = new ArrayList<>(listeners);
            updated.add(entry);
            listeners = updated;
            hasOnce |= entry.once;
        }
    }

    boolean remove(ListenerEntry<T> entry) {
        return remove(entry, new CancellationException("Subscription closed"));
    }

    boolean remove(ListenerEntry<T> entry, Throwable cause) {
        synchronized (lock) {
            if (!entry.isActive()) {
                return false;
            }
            List<ListenerEntry<T>> updated = new ArrayList<>(listeners);
            updated.remove(entry);
            listeners = updated;
            entry.deactivate();
        }
        entry.cancelQueued(cause);
        signalWritable();
        return true;
    }

    @Override
    public int listenerCount() {
        synchronized (lock) {
            return listeners.size();
        }
    }

    @Override
    public void clearListener() {
        List<ListenerEntry<T>> previous;
        synchronized (lock) {
            previous = listeners;
            previous.forEach(ListenerEntry::deactivate);
            listeners = List.of();
            hasOnce = false;
        }
        CancellationException cause = new CancellationException("Topic cleared: " + name);
        previous.forEach(entry -> entry.cancelQueued(cause));
        signalWritable();
    }

    private boolean writableLocked() {
        if (pending != null && pending.size() >= capacity) {
            return false;
        }
        for (ListenerEntry<T> entry : listeners) {
            if (entry.full()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean onWritable(Runnable notification) {
        Objects.requireNonNull(notification, "notification");
        synchronized (lock) {
            if (writable != null) {
                return false;
            }
            if (!writableLocked()) {
                writable = notification;
                return true;
            }
        }
        notifyPublisher(notification);
        return true;
    }

    void signalWritable() {
        Runnable notification;
        synchronized (lock) {
            if (writable == null || !writableLocked()) {
                return;
            }
            notification = writable;
            writable = null;
        }
        notifyPublisher(notification);
    }

    private void notifyPublisher(Runnable notification) {
        try {
            notification.run();
        } catch (Throwable error) {
            System.getLogger(DefaultTopic.class.getName()).log(System.Logger.Level.ERROR, "Writable callback failed on topic " + name, error);
        }
    }

    private List<ListenerEntry<T>> snapshot() {
        List<ListenerEntry<T>> snapshot = listeners;
        if (hasOnce) {
            List<ListenerEntry<T>> retained = new ArrayList<>();
            for (ListenerEntry<T> entry : snapshot) {
                if (entry.once) {
                    entry.deactivate();
                } else {
                    retained.add(entry);
                }
            }
            listeners = retained;
            hasOnce = false;
        }
        return snapshot;
    }

    @Override
    public Future<Void> publish(T message) {
        type.cast(message);
        EventDispatch<T> event;
        synchronized (lock) {
            if (!writableLocked()) {
                BasicFuture<Void> rejected = new BasicFuture<>();
                rejected.failed(new RejectedExecutionException("Topic queue full: " + name));
                return rejected;
            }
            // 整条广播原子准入。先确认容量，再消费一次性订阅并按发布顺序预留所有有界队列。
            List<ListenerEntry<T>> snapshot = snapshot();
            event = new EventDispatch<>(name, message, snapshot);
            for (ListenerEntry<T> entry : snapshot) {
                entry.reserve(event);
            }
            if (pending != null) {
                if (running) {
                    pending.addLast(event);
                    return event.future();
                }
                running = true;
            }
        }
        if (pending == null) {
            event.dispatch(null);
        } else {
            dispatchSerial(event);
        }
        return event.future();
    }

    // 同步完成时循环推进，异步完成时由最后一个回调接手。锁内不执行用户代码。
    private void dispatchSerial(EventDispatch<T> event) {
        while (event != null && event.dispatch(this::resume)) {
            event = next();
        }
    }

    private void resume() {
        dispatchSerial(next());
    }

    private EventDispatch<T> next() {
        EventDispatch<T> next;
        synchronized (lock) {
            next = pending.pollFirst();
            running = next != null;
        }
        signalWritable();
        return next;
    }
}
