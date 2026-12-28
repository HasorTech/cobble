/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.search;

public enum PathKind {
    PROPERTY,
    ELEMENT,
    MAP_KEY,
    MAP_VALUE,
    BRANCH,
    GLOBAL_FUNCTION,
    FUNCTION,
    PARAMETER,
    RETURN,
    CONSTRAINT,
    ENUM_ELEMENT,
    UNDERLYING
}
