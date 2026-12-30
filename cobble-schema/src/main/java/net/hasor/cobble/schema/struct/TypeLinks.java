/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.function.BiConsumer;
import net.hasor.cobble.schema.struct.search.PathSegment;

/** Optional structural links declared by an extension. Plain constraint arguments are opaque. */
public interface TypeLinks {
    /** A null segment denotes a direct reference. All links participate in search and freezing. */
    void linkedTypes(BiConsumer<PathSegment, Type> target);

    /** Only declarations at the current data position are also visible during traversal. */
    default Position position() {
        return Position.REFERENCE;
    }

    enum Position {
        REFERENCE,
        CURRENT,
        CONDITIONAL
    }
}
