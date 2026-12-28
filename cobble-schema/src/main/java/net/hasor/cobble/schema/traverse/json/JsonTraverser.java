/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse.json;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.AbstractTraverser;

/** Traverser for JSON text and already-parsed tree data. */
public final class JsonTraverser extends AbstractTraverser {
    private JsonTraverser(Schema document) {
        super(document);
    }

    private JsonTraverser(Type type) {
        super(type);
    }

    public static JsonTraverser of(Schema document) {
        return new JsonTraverser(document);
    }

    public static JsonTraverser of(Type type) {
        return new JsonTraverser(type);
    }

    @Override
    protected boolean reusable(Object input) {
        return input instanceof String;
    }

    @Override
    protected Object decode(Object data, Type selected) {
        return data instanceof String text ? InnerJsonUtils.parse(text) : data;
    }
}
