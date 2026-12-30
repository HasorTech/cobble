/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;

/** A result format or Java binding. The target determines the return type. */
@FunctionalInterface
public interface DataTarget<T> {
    T convert(DataTree tree);
}
