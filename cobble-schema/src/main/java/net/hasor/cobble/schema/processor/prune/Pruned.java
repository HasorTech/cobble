/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.prune;
import net.hasor.cobble.schema.traverse.Finding;

/** A property or item removed because the structure has no declaration for it. */
public final class Pruned implements Finding {
    public static final String DROPPED = "prune.drop";
    private final       String path;

    public Pruned(String path) {
        this.path = path;
    }

    @Override
    public String kind() {
        return DROPPED;
    }

    @Override
    public String path() {
        return path;
    }

    @Override
    public String message() {
        return "No matching declaration";
    }

    @Override
    public Object[] args() {
        return new Object[0];
    }

    @Override
    public String toString() {
        return "#" + path + " [" + kind() + "] " + text();
    }
}
