/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;

/** Traverser for already-parsed tree data: Map, List, String, Number, Boolean and null. */
public final class TreeTraverser extends AbstractTraverser {
    private TreeTraverser(Schema document) {
        super(document);
    }

    private TreeTraverser(Type type) {
        super(type);
    }

    public static TreeTraverser of(Schema document) {
        return new TreeTraverser(document);
    }

    public static TreeTraverser of(Type type) {
        return new TreeTraverser(type);
    }
}
