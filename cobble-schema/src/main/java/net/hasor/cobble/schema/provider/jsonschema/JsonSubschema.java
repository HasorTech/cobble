/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.TypeLinks;
import net.hasor.cobble.schema.struct.search.PathKind;
import net.hasor.cobble.schema.struct.search.PathSegment;

/** A JSON Schema keyword whose argument contains one or more subschemas. */
class JsonSubschema extends Constraint implements TypeLinks {
    JsonSubschema(String keyword, Object value) {
        super(keyword, value);
    }

    @Override
    public Position position() {
        return switch (getKind()) {
            case "allOf" -> Position.CURRENT;
            case "anyOf", "oneOf", "dependentSchemas", "if", "then", "else", "$dynamicRef", "$recursiveRef" -> Position.CONDITIONAL;
            default -> Position.REFERENCE;
        };
    }

    @Override
    public void linkedTypes(BiConsumer<PathSegment, Type> target) {
        if (getValue() instanceof Type type) {
            target.accept(null, type);
        } else if (getValue() instanceof List<?> types) {
            for (int i = 0; i < types.size(); i++) {
                target.accept(new PathSegment(PathKind.INDEX, null, i), (Type) types.get(i));
            }
        } else if (getValue() instanceof Map<?, ?> types) {
            types.forEach((key, type) -> target.accept(new PathSegment(PathKind.PROPERTY, (String) key, -1), (Type) type));
        }
    }
}
