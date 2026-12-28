/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.defaults;
import net.hasor.cobble.schema.traverse.Finding;

/** A default applied or skipped due to conflicting declarations. */
public final class Defaulted implements Finding {
    public static final String FILLED   = "default.fill";
    public static final String CONFLICT = "default.conflict";
    private final       String kind;
    private final       String path;
    private final       Object value;

    Defaulted(String kind, String path, Object value) {
        this.kind = kind;
        this.path = path;
        this.value = value;
    }

    @Override
    public String kind() {
        return kind;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String message() {
        return CONFLICT.equals(kind) ? "Conflicting defaults" : "Default {0} applied";
    }

    @Override
    public Object[] args() {
        return CONFLICT.equals(kind) ? new Object[0] : new Object[] { value };
    }

    public Object applied() {
        return value;
    }

    @Override
    public String toString() {
        return "#" + path + " [" + kind + "] " + text();
    }
}
