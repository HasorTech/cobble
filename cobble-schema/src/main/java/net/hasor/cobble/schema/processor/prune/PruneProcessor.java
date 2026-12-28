/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.prune;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.traverse.Transformer;
import net.hasor.cobble.schema.traverse.VisitContext;

/** Retain positions declared by any candidate, irrespective of value validity. */
public final class PruneProcessor implements Transformer {
    public static PruneProcessor prune() {
        return new PruneProcessor();
    }

    @Override
    public void transform(Type type, Object value, String path, VisitContext ctx, Edits edits) {
        if (ctx.parent() == null || !ctx.declarations().isEmpty()) {
            return;
        }
        // Preserve the whole value of an unrestricted field, or a scalar with an unexpected shape.
        VisitContext owner = ctx.parent();
        while (owner.parent() != null && owner.declarations().isEmpty()) {
            owner = owner.parent();
        }
        if (owner.declarations().size() == 1 && (owner.type() instanceof AnyType || owner.type() instanceof BasicType)) {
            return;
        }
        edits.drop();
        ctx.report(new Pruned(path));
    }
}
