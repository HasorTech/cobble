/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;

/** Actual data shape at a position before any edit, independent of the schema. */
public enum DataKind {
    OBJECT,
    ARRAY,
    SCALAR,
    NULL
}
