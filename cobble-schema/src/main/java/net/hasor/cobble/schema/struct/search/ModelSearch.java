/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.search;
import java.util.*;
import java.util.function.Predicate;
import net.hasor.cobble.schema.struct.AttributeBag;
import net.hasor.cobble.schema.struct.Constrained;

/** A definition may be used through several independent paths. Only cycles on this branch stop expansion. */
class ModelSearch<T extends AttributeBag> {
    private final Class<T>                   type;
    private final Predicate<? super T>       predicate;
    private final int                        limit;
    private final SchemaPath                 exact;
    private final ModelLinks                 links   = new ModelLinks();
    private final List<PathSegment>          path    = new ArrayList<>();
    private final Map<AttributeBag, Integer> active  = new IdentityHashMap<>();
    private final List<FindResult<T>>        results = new ArrayList<>();

    ModelSearch(Class<T> type, Predicate<? super T> predicate, int limit, SchemaPath exact) {
        this.type = Objects.requireNonNull(type);
        this.predicate = Objects.requireNonNull(predicate);
        this.limit = limit;
        this.exact = exact;
    }

    List<FindResult<T>> search(Searchable start) {
        visit((AttributeBag) start, 0);
        return List.copyOf(results);
    }

    private void visit(AttributeBag node, int offset) {
        int depth = path.size();
        Integer previous = active.get(node);
        if (previous != null && (limit < 0 || previous == depth)) {
            return;
        }
        if ((exact == null || depth == limit) && type.isInstance(node) && predicate.test(type.cast(node))) {
            results.add(new FindResult<>(type.cast(node), new SchemaPath(path)));
        }
        active.put(node, depth);
        int nextOffset = offset + (node instanceof Constrained c ? c.getConstraints().size() : 0);
        links.children(node, offset, (step, child) -> {
            if (step == null) {
                visit(child, nextOffset);
            } else if ((limit < 0 || depth < limit) && (exact == null || step.equals(exact.getSegments().get(depth)))) {
                path.add(step);
                visit(child, 0);
                path.remove(depth);
            }
        });
        if (previous == null) {
            active.remove(node);
        } else {
            active.put(node, previous);
        }
    }
}
