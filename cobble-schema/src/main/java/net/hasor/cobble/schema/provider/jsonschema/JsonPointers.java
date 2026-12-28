/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.*;
import java.util.function.UnaryOperator;
import net.hasor.cobble.schema.InnerJsonUtils;

public class JsonPointers {
    public Object rewrite(Object structure, UnaryOperator<String> rewrite) {
        return visit(structure, rewrite, UnaryOperator.identity());
    }

    /** Transform schema positions only, leaving defaults, examples and extension payloads untouched. */
    public Object mapSchemas(Object structure, UnaryOperator<Map<String, Object>> mapper) {
        return visit(structure, null, mapper);
    }

    private Object visit(Object structure, UnaryOperator<String> rewrite, UnaryOperator<Map<String, Object>> mapper) {
        if (structure instanceof Boolean || rewrite != null && InnerJsonUtils.map(structure).containsKey("$id")) {
            return structure;
        }
        var copy = new LinkedHashMap<>(InnerJsonUtils.map(structure));
        copy.replaceAll((key, value) -> {
            if (rewrite != null && JsonKeywords.REFERENCES.contains(key) && value instanceof String ref && ref.startsWith("#")) {
                if (!ref.equals("#") && !ref.startsWith("#/")) {
                    throw new IllegalArgumentException("Use JSON Pointer references or an explicit schema $id for named anchors");
                }
                return rewrite.apply(ref);
            }
            if (JsonKeywords.SINGLES.contains(key)) {
                return visit(value, rewrite, mapper);
            }
            if (JsonKeywords.SEQUENCES.contains(key)) {
                return InnerJsonUtils.list(value).stream().map(child -> visit(child, rewrite, mapper)).toList();
            }
            if (JsonKeywords.GROUPS.contains(key)) {
                var group = new LinkedHashMap<String, Object>();
                InnerJsonUtils.map(value).forEach((name, child) -> group.put(name, visit(child, rewrite, mapper)));
                return Collections.unmodifiableMap(group);
            }
            return value;
        });
        return Collections.unmodifiableMap(mapper.apply(copy));
    }

    /** Copy only dependencies reachable from this fragment. A referenced definition can itself be recursive. */
    Object detach(Object fragment, Object document) {
        if (fragment instanceof Boolean || InnerJsonUtils.map(fragment).containsKey("$id")) {
            return fragment;
        }
        var result = new LinkedHashMap<>(InnerJsonUtils.map(fragment));
        Map<String, Map<String, Object>> groups = new LinkedHashMap<>();
        Queue<Object> pending = new ArrayDeque<>();
        pending.add(fragment);
        while (!pending.isEmpty()) {
            rewrite(pending.remove(), ref -> {
                String[] parts = ref.split("/", 4);
                if (parts.length < 3 || !JsonKeywords.DEFINITIONS.contains(parts[1])) {
                    return ref;
                }
                String group = parts[1];
                String key = parts[2].replace("~1", "/").replace("~0", "~");
                Object dependency = InnerJsonUtils.map(InnerJsonUtils.map(document).get(group)).get(key);
                if (dependency != null) {
                    var copied = groups.computeIfAbsent(group, k -> new LinkedHashMap<>(InnerJsonUtils.map(result.get(k))));
                    Object old = copied.putIfAbsent(key, dependency);
                    if (old == null) {
                        pending.add(dependency);
                    } else if (old != dependency) {
                        throw new IllegalArgumentException("Conflicting definition while exporting " + ref);
                    }
                }
                return ref;
            });
        }
        groups.forEach((name, group) -> result.put(name, Collections.unmodifiableMap(group)));
        return Collections.unmodifiableMap(result);
    }
}
