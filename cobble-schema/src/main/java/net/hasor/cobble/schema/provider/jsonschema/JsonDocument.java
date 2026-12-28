/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.Map;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.TypeResolver;
import static net.hasor.cobble.schema.InnerJsonUtils.map;

/** Immutable import. Format-only declarations remain available to the JSON writer and evaluator. */
class JsonDocument extends Schema implements TypeResolver {
    final         Object              source;
    final         Map<String, Object> resources;
    private final JsonIndex           index;

    JsonDocument(Object source, Map<String, Object> resources) {
        super((String) map(source).get("$catalog"));
        this.source = source;
        this.resources = resources;
        index = new JsonIndex(source, resources);
        new JsonImporter(index).read(this, source);
        freeze();
        // Resource roots and pointer targets may be unreachable from the selected root.
        Schema auxiliary = new Schema(null);
        int ordinal = 0;
        for (Object node : index.nodes()) {
            Type type = index.type(node);
            if (!type.isFrozen()) {
                auxiliary.addType(Integer.toString(ordinal++), type);
            }
        }
        auxiliary.freeze();
    }

    @Override
    public Type resolve(String reference) {
        return index.resolve(reference);
    }
}
