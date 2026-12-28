/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import net.hasor.cobble.schema.struct.Type;

/** Only this callback receives write access, before walking the current value. */
@FunctionalInterface
public interface Transformer extends Processor {
    /** Receives the same input as enter. A dropped or replaced container is never expanded. */
    void transform(Type at, Object value, String path, VisitContext ctx, Edits edits);

    interface Edits {
        /** Replace this value. No child events are dispatched for either the original or the replacement. */
        void replace(Object value);

        /** Omit this property or item from its parent. */
        void drop();

        /** Append a missing property to the current object. Existing values, including null, win. */
        void addProperty(String name, Object value);

        /** Report after reading the object, only if the input did not supply this property. */
        void reportIfAbsent(String name, Finding finding);
    }
}
