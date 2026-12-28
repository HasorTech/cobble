/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import net.hasor.cobble.MatchUtils;
import net.hasor.cobble.schema.struct.ChildMapping;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.search.PathKind;
import net.hasor.cobble.schema.struct.search.PathSegment;

/** Structural key and ordinal matches remain available to observers without a validator. */
final class JsonMapping extends Constraint implements ChildMapping {
    private final Map<String, Pattern> patterns = new HashMap<>();

    JsonMapping(String keyword, Object children) {
        super(keyword, children);
        if (children instanceof Map<?, ?> group) {
            for (Object name : group.keySet()) {
                patterns.put((String) name, MatchUtils.compileUnicodePattern((String) name));
            }
        }
    }

    @Override
    public boolean fallback() {
        return getValue() instanceof Type;
    }

    @Override
    public void match(Object key, BiConsumer<PathSegment, Type> target) {
        if (key instanceof String name && getValue() instanceof Map<?, ?> group) {
            group.forEach((pattern, type) -> {
                String expression = (String) pattern;
                if (patterns.get(expression).matcher(name).find()) {
                    target.accept(new PathSegment(PathKind.PROPERTY, expression, -1), (Type) type);
                }
            });
        } else if (key instanceof Integer i && getValue() instanceof List<?> items && i < items.size()) {
            target.accept(new PathSegment(PathKind.BRANCH, null, i), (Type) items.get(i));
        } else if (key instanceof String && getValue() instanceof Type type) {
            target.accept(null, type);
        }
    }
}
