/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.hasor.cobble.schema.struct.search.ModelLinks;
import net.hasor.cobble.schema.struct.search.PathSegment;

/** One or more candidate types at the same data position. Selection belongs to the processor. */
public final class BranchConstraint extends Constraint {
    public BranchConstraint(String kind, Type candidate) {
        super(kind, candidate);
    }

    public BranchConstraint(String kind, List<Type> candidates) {
        super(kind, candidates);
    }

    public BranchConstraint(String kind, Map<String, Type> candidates) {
        super(kind, candidates);
    }

    public void candidates(BiConsumer<PathSegment, Type> target) {
        new ModelLinks().children(this, 0, (step, child) -> target.accept(step, (Type) child));
    }
}
