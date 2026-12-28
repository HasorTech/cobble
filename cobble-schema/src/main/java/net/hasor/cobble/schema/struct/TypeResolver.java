/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;

/** Resolves an address in the source catalog, including definitions without a public name. */
@FunctionalInterface
public interface TypeResolver {
    Type resolve(String reference);

    /** The definition address in the source document, when available. */
    default String location(Type type) {
        return null;
    }
}