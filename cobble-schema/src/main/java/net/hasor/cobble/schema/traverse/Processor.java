/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.ArrayType;

/**
 * A unit of work mounted on a traverser. A processor shared across visits must be thread-safe.
 * Each visited data path has one enter event, even if several branches match. In full mode
 * declarations are null wherever the actual data has no matching definition.
 */
public interface Processor {
    /** Stateful processors can return an independent handler for this visit. */
    default Processor forVisit() {
        return this;
    }

    /**
     * Fired before reading children. Containers are the input objects, scalars are normalized.
     * Treat inputs as read-only. The type is null at an undeclared position.
     */
    default void enter(Type at, Object value, String path, VisitContext ctx) {
    }

    /** Fired when an object value is about to be walked member by member; {@code value} is the object itself. */
    default void object(Structure at, Object value, String path, VisitContext ctx) {
    }

    /**
     * Fired before entering an object member. The owner may be null, e.g. for a map.
     * A dynamic key may have a value type in the context without a named property.
     */
    default void property(String name, Structure owner, Property declared, String path, VisitContext ctx) {
    }

    /** Fired when an array value is about to be walked item by item. */
    default void array(ArrayType at, String path, VisitContext ctx) {
    }

    /** Fired for every item of an array value; {@code declared} is the declared item type or null. */
    default void item(int index, Type declared, String path, VisitContext ctx) {
    }

    /**
     * Fired after visiting children with the normalized result, or with the unexpanded input on drop. Replacing a value
     * during transformation skips its children and leave event.
     */
    default void leave(Type at, Object value, String path, VisitContext ctx) {
    }

    /** Fired once for each retained value after transformations, including replacements. */
    default void processed(Type at, Object value, String path, VisitContext ctx) {
    }
}
