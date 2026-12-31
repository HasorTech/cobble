/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.lang.reflect.Array;
import java.util.*;

/** Each declaration owns its metadata. A present null is distinct from an absent key. */
public abstract class AttributeBag {
    private final Map<String, Object> attributes = new LinkedHashMap<>();
    private       boolean             frozen;

    protected AttributeBag() {
    }

    /** Read-only view in insertion order. Changes must go through the owning declaration. */
    public Map<String, Object> getAttributes() {
        return Collections.unmodifiableMap(attributes);
    }

    public boolean hasAttribute(String key) {
        return attributes.containsKey(key);
    }

    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    public void setAttribute(String key, Object value) {
        checkMutable();
        attributes.put(Objects.requireNonNull(key, "key"), snapshot(value));
    }

    public boolean removeAttribute(String key) {
        checkMutable();
        if (!attributes.containsKey(key)) {
            return false;
        }

        attributes.remove(key);
        return true;
    }

    /** Copy extension data only. Nested containers were already snapshotted on insertion. */
    public void mergeAttributes(AttributeBag source) {
        checkMutable();
        attributes.putAll(source.attributes);
    }

    public boolean isFrozen() {
        return frozen;
    }

    protected void checkMutable() {
        if (frozen) {
            throw new IllegalStateException("Model is frozen");
        }
    }

    protected final void seal() {
        frozen = true;
    }

    /** Snapshot literal containers on insertion. Domain-specific leaf objects are immutable. */
    protected final Object snapshot(Object value) {
        return snapshot(value, null);
    }

    private Object snapshot(Object value, Set<Object> ancestors) {
        if (!(value instanceof Map || value instanceof Collection || value != null && value.getClass().isArray())) {
            return value;
        }
        Set<Object> active = ancestors != null ? ancestors : Collections.newSetFromMap(new IdentityHashMap<>());
        if (!active.add(value)) {
            throw new IllegalArgumentException("Cyclic literal value");
        }
        try {
            if (value instanceof Map<?, ?> map) {
                Map<Object, Object> result = new LinkedHashMap<>();
                map.forEach((k, v) -> result.put(snapshot(k, active), snapshot(v, active)));
                return Collections.unmodifiableMap(result);
            }
            if (value instanceof Set<?> set) {
                Set<Object> result = new LinkedHashSet<>();
                set.forEach(item -> result.add(snapshot(item, active)));
                return Collections.unmodifiableSet(result);
            }
            if (value instanceof Collection<?> items) {
                return items.stream().map(item -> snapshot(item, active)).toList();
            }
            List<Object> result = new ArrayList<>();
            for (int i = 0; i < Array.getLength(value); i++) {
                result.add(snapshot(Array.get(value, i), active));
            }
            return Collections.unmodifiableList(result);
        } finally {
            active.remove(value);
        }
    }
}
