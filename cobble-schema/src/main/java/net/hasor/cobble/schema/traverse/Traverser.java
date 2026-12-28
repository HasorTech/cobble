/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;

/**
 * Schema-bound data walker. Created through a format traverser such as
 * {@code JsonTraverser.of(schema)}; reusable and thread-safe as long as the
 * mounted processors are stateless.
 */
public interface Traverser {
    default VisitResult visit(Object data, Processor... processors) {
        return visit(data, TraversalMode.FULL, processors);
    }

    /** Walk actual values from the root, filtering callbacks according to the mode. */
    VisitResult visit(Object data, TraversalMode mode, Processor... processors);

    default VisitResult visitAt(String reference, Object data, Processor... processors) {
        return visitAt(reference, data, TraversalMode.FULL, processors);
    }

    /** Start at a named definition or pointer in the schema's reference scope. */
    VisitResult visitAt(String reference, Object data, TraversalMode mode, Processor... processors);
}
