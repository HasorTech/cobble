/*
 * Copyright 2008-2009 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0.
 * See the LICENSE.txt file for the full license.
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package net.hasor.cobble.bus;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** 每个总线独立管理主题，不创建或关闭执行器。 */
public class EventBus implements BusContext {
    private static final EventBus                               GLOBAL = new EventBus();
    private final        ConcurrentMap<String, DefaultTopic<?>> topics = new ConcurrentHashMap<>();

    public static EventBus global() {
        return GLOBAL;
    }

    @Override
    public <T> Topic<T> topic(String name, Class<T> type) {
        return resolve(name, type, null, null);
    }

    @Override
    public <T> Topic<T> topic(String name, Class<T> type, TopicMode mode) {
        return resolve(name, type, Objects.requireNonNull(mode, "mode"), null);
    }

    @Override
    public <T> Topic<T> serialTopic(String name, Class<T> type, int queueCapacity) {
        if (queueCapacity <= 0) {
            throw new IllegalArgumentException("queueCapacity must be positive");
        }
        return resolve(name, type, TopicMode.SERIAL, queueCapacity);
    }

    @SuppressWarnings("unchecked")
    private <T> Topic<T> resolve(String name, Class<T> type, TopicMode mode, Integer capacity) {
        if (name.isBlank() || type.isPrimitive()) {
            throw new IllegalArgumentException("Expected a non-blank topic name and a reference type");
        }
        DefaultTopic<?> topic = topics.computeIfAbsent(name, key -> new DefaultTopic<>(key, type, mode == null ? TopicMode.PARALLEL : mode, capacity == null ? Integer.MAX_VALUE : capacity));
        if (topic.getType() != type || (mode != null && topic.getMode() != mode) || (capacity != null && topic.queueCapacity() != capacity)) {
            throw new IllegalArgumentException("Conflicting topic declaration: " + name);
        }
        return (Topic<T>) topic;
    }

    @Override
    public boolean containsTopic(String name) {
        return topics.containsKey(name);
    }

    @Override
    public void clearAllListener() {
        topics.values().forEach(Topic::clearListener);
    }
}
