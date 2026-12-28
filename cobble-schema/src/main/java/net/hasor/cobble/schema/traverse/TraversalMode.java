/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;

/** Controls which data positions are delivered to processors. */
public enum TraversalMode {
    /** Visit every value, including descendants with no matching declaration. */
    FULL,
    /** Skip undeclared members and items, preserving their data in the result. */
    SCHEMA_ONLY
}
