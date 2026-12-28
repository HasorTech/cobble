/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import net.hasor.cobble.schema.struct.Type;

/**
 * A processor that receives one completion event instead of individual node events.
 * The value includes all transformations, including replacement of the root.
 * The root context exposes the original input and collects findings.
 */
@FunctionalInterface
public interface ResultProcessor extends Processor {
    void finish(Type root, Object value, String reference, VisitContext ctx);
}
