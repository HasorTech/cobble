/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.search;
import java.util.List;
import java.util.function.Predicate;
import net.hasor.cobble.schema.struct.AttributeBag;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Function;
import net.hasor.cobble.schema.struct.Property;

/** Relative queries enumerate occurrences in declaration order, not unique definitions. */
public interface Searchable {
    default Property getProperty(SchemaPath path) {
        return new ModelSearch<Property>(Property.class, p -> true, path.getDepth(), path).search(this).stream().findFirst().map(FindResult::getTarget).orElse(null);
    }

    default List<FindResult<Property>> findProperty(String name) {
        return findProperty(p -> p.getName().equals(name));
    }

    default List<FindResult<Property>> findProperty(String name, int maxDepth) {
        return find(Property.class, p -> p.getName().equals(name), maxDepth);
    }

    default List<FindResult<Property>> findProperty(Predicate<? super Property> condition) {
        return find(Property.class, condition);
    }

    default List<FindResult<Function>> findFunction(String name) {
        return find(Function.class, f -> f.getName().equals(name));
    }

    default List<FindResult<Constraint>> findConstraint(String kind) {
        return find(Constraint.class, c -> c.getKind().equals(kind));
    }

    default <T extends AttributeBag> List<FindResult<T>> find(Class<T> type, Predicate<? super T> condition) {
        return new ModelSearch<T>(type, condition, -1, null).search(this);
    }

    default <T extends AttributeBag> List<FindResult<T>> find(Class<T> type, Predicate<? super T> condition, int maxDepth) {
        if (maxDepth < 0) {
            throw new IllegalArgumentException("Negative path depth");
        }
        return new ModelSearch<T>(type, condition, maxDepth, null).search(this);
    }

    default List<SchemaPath> findPaths(AttributeBag target) {
        return find(AttributeBag.class, node -> node == target).stream().map(FindResult::getPath).toList();
    }

    default List<SchemaPath> findPaths(AttributeBag target, int maxDepth) {
        return find(AttributeBag.class, node -> node == target, maxDepth).stream().map(FindResult::getPath).toList();
    }
}
