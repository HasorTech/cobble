/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.function.BiConsumer;
import net.hasor.cobble.schema.struct.search.PathSegment;

/**
 * A declaration that maps a key or index to child types without inspecting data values.
 * Each match supplies a model step within the constraint (null for a direct type) and the actual declared type.
 */
public interface ChildMapping {
    void match(Object key, BiConsumer<PathSegment, Type> target);

    /** Match only positions that have no named or more specific mapping. */
    default boolean fallback() {
        return false;
    }
}
