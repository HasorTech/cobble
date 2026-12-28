/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Named entries in registration order. Registering the same instance twice is harmless. */
final class SchemaIndex<T> {
    private final Map<String, T> entries = new LinkedHashMap<>();

    void register(String name, T target) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A catalog entry needs a name");
        }
        T old = entries.putIfAbsent(name, Objects.requireNonNull(target, "target"));
        if (old != null && old != target) {
            throw new IllegalArgumentException("Conflicting definition: " + name);
        }
    }

    T find(String name) {
        return entries.get(name);
    }

    Map<String, T> asMap() {
        return Collections.unmodifiableMap(entries);
    }
}
