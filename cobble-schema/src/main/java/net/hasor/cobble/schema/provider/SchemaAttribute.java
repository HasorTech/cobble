/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider;
import java.util.Objects;
import net.hasor.cobble.schema.struct.AttributeBag;

/** A typed key, scoped to a format. The value belongs to the supplied declaration. */
public class SchemaAttribute<T> {
    /** Declarations whose full semantics require the originating format's evaluator. */
    public static final SchemaAttribute<String> SOURCE_ONLY = new SchemaAttribute<>("provider", "sourceOnly", String.class);
    private final       String                  key;
    private final       Class<T>                type;

    protected SchemaAttribute(String space, String name, Class<T> type) {
        if (space.isBlank() || space.contains(":") || name.isBlank()) {
            throw new IllegalArgumentException("Invalid attribute name " + space + ":" + name);
        }
        this.key = space + ":" + name;
        this.type = Objects.requireNonNull(type, "type");
    }

    public String getCodeKey() {
        return key;
    }

    public boolean contains(AttributeBag owner) {
        return owner.hasAttribute(key);
    }

    public T get(AttributeBag owner) {
        return type.cast(owner.getAttribute(key));
    }

    public void set(AttributeBag owner, T value) {
        owner.setAttribute(key, type.cast(value));
    }
}
