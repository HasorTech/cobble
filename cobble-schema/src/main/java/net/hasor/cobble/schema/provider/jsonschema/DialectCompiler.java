/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.*;
import static net.hasor.cobble.schema.InnerJsonUtils.map;

/**
 * Compiles a JSON Schema document of any supported draft into the structure vocabulary.
 * Everything draft-specific is settled here, once, at read time: old keyword spellings are
 * rewritten, keywords a draft does not define are dropped, references that outlive a moved
 * definition are redirected, and dialects whose vocabulary lacks validation lose their
 * assertions. What comes out is a plain structure with no dialect left in it.
 */
final class DialectCompiler {
    /** Keywords that never assert, so a node may keep its {@code $ref} beside them. */
    private static final Set<String>  INERT      = Set.of("$comment", "$id", "$anchor", "$dynamicAnchor", "$recursiveAnchor", "$defs", "definitions", "title", "description", "default", "examples", "example", "deprecated", "readOnly", "writeOnly");
    /** The validation vocabulary: dropped under a dialect that does not include it. */
    private static final List<String> ASSERTIONS = List.of("type", "const", "enum", "minLength", "maxLength", "pattern", "minimum", "maximum", "exclusiveMinimum", "exclusiveMaximum", "multipleOf", "minItems", "maxItems", "uniqueItems", "minProperties", "maxProperties", "required", "dependentRequired", "propertyNames", "minContains", "maxContains");
    private static final Set<String>  SINGLE     = Set.of("additionalProperties", "propertyNames", "contains", "not", "if", "then", "else", "unevaluatedProperties", "unevaluatedItems", "contentSchema");
    private static final Set<String>  GROUPS     = Set.of("properties", "patternProperties", "$defs", "definitions", "dependentSchemas");
    private static final Set<String>  LISTS      = Set.of("allOf", "anyOf", "oneOf", "prefixItems");

    private final Map<String, Object> metaschemas;
    /** Source pointer to compiled pointer, for every definition that changed position. */
    private final Map<String, String> moved = new HashMap<>();

    DialectCompiler(Map<String, Object> metaschemas) {
        this.metaschemas = metaschemas == null ? Map.of() : metaschemas;
    }

    Object compile(Object document, SchemaDraft undeclared) {
        return node(document, "", "", new Ctx(undeclared, true, "", ""));
    }

    /** Draft and assertion mode in force, plus the nearest enclosing base URI scope as source and compiled pointers. */
    private record Ctx(SchemaDraft draft, boolean assertions, String baseRaw, String baseCompiled) {
        Ctx dialect(SchemaDraft next, boolean asserts) {
            return new Ctx(next, asserts, baseRaw, baseCompiled);
        }

        Ctx base(String rawPath, String compiledPath) {
            return new Ctx(draft, assertions, rawPath, compiledPath);
        }
    }

    private Object node(Object raw, String rawPath, String compiledPath, Ctx ctx) {
        if (!(raw instanceof Map<?, ?>)) {
            return raw;
        }
        Map<String, Object> source = map(raw);
        SchemaDraft draft = ctx.draft();
        if (source.get("$schema") instanceof String uri) {
            // The declared dialect governs this node and everything below it.
            SchemaDraft declared = SchemaDraft.of(uri);
            ctx = ctx.dialect(declared == null ? draft : declared, vocabularyAsserts(uri));
            draft = ctx.draft();
        }
        // Before 2019-09 a reference replaces its node, so a sibling base URI never takes effect.
        boolean replaces = draft.before2019() && source.containsKey("$ref");
        if (!replaces && source.get(draft.beforeDraftSix() ? "id" : "$id") instanceof String) {
            ctx = ctx.base(rawPath, compiledPath);
        }
        Ctx scope = ctx;
        var out = new LinkedHashMap<String, Object>();
        Object type = null;
        String typeAt = null;
        Object disallow = null;
        String disallowAt = null;
        Object parent = null;
        String parentAt = null;
        for (var entry : source.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (!defined(key, draft)) {
                continue;
            }
            String at = rawPath + "/" + escape(key);
            switch (key) {
                case "$schema" -> {
                }
                case "id" -> out.put("$id", value);
                case "divisibleBy" -> out.put("multipleOf", value);
                case "minimum", "maximum" -> {
                    boolean exclusive = draft.beforeDraftSix() && Boolean.TRUE.equals(source.get("minimum".equals(key) ? "exclusiveMinimum" : "exclusiveMaximum"));
                    out.put(exclusive ? ("minimum".equals(key) ? "exclusiveMinimum" : "exclusiveMaximum") : key, value);
                }
                case "exclusiveMinimum", "exclusiveMaximum" -> {
                    if (!draft.beforeDraftSix()) {
                        out.put(key, value);
                    } else if (value != null && !(value instanceof Boolean)) {
                        throw new IllegalArgumentException("Expected boolean " + key);
                    }
                }
                case "$ref", "$dynamicRef", "$recursiveRef" -> out.put(key, value instanceof String ref ? redirect(ref, scope) : value);
                case "dependencies" -> dependencies(out, value, at, compiledPath, ctx, draft);
                case "items" -> {
                    if (draft != SchemaDraft.D2020 && value instanceof List<?> tuple) {
                        // Tuples became prefixItems; a reference into the old position follows below.
                        String to = compiledPath + "/prefixItems";
                        moved.put(at, to);
                        var prefix = new ArrayList<Object>();
                        for (int i = 0; i < tuple.size(); i++) {
                            prefix.add(node(tuple.get(i), at + "/" + i, to + "/" + i, scope));
                        }
                        out.put("prefixItems", Collections.unmodifiableList(prefix));
                    } else {
                        out.put("items", node(value, at, compiledPath + "/items", scope));
                    }
                }
                case "additionalItems" -> {
                    if (source.get("items") instanceof List<?>) {
                        moved.put(at, compiledPath + "/items");
                        out.put("items", node(value, at, compiledPath + "/items", scope));
                    }
                }
                case "type" -> {
                    if (draft == SchemaDraft.D03) {
                        // Draft-03 allows schemas inside type; settled once the allOf slots are known.
                        type = value;
                        typeAt = at;
                    } else {
                        out.put(key, value);
                    }
                }
                case "extends", "disallow" -> {
                    // Draft-03 alternatives to allOf and not; settled once the allOf slots are known.
                    if ("extends".equals(key)) {
                        parent = value;
                        parentAt = at;
                    } else {
                        disallow = value;
                        disallowAt = at;
                    }
                }
                default -> {
                    if (SINGLE.contains(key)) {
                        out.put(key, node(value, at, compiledPath + "/" + key, scope));
                    } else if (GROUPS.contains(key)) {
                        if (!(value instanceof Map<?, ?> group)) {
                            throw new IllegalArgumentException("Expected object for " + key);
                        }
                        var children = new LinkedHashMap<String, Object>();
                        group.forEach((name, child) -> children.put(String.valueOf(name), node(child, at + "/" + escape(name), compiledPath + "/" + key + "/" + escape(name), scope)));
                        out.put(key, Collections.unmodifiableMap(children));
                    } else if (LISTS.contains(key)) {
                        if (!(value instanceof List<?> group) || group.isEmpty()) {
                            throw new IllegalArgumentException("Expected non-empty array for " + key);
                        }
                        var children = new ArrayList<Object>();
                        for (int i = 0; i < group.size(); i++) {
                            children.add(node(group.get(i), at + "/" + i, compiledPath + "/" + key + "/" + i, scope));
                        }
                        out.put(key, Collections.unmodifiableList(children));
                    } else {
                        out.put(key, value);
                    }
                }
            }
        }
        if (draft == SchemaDraft.D03) {
            draftThree(out, source, rawPath, compiledPath, ctx, parent, parentAt, type, typeAt, disallow, disallowAt);
        }
        if (out.get("$ref") instanceof String) {
            if (draft.before2019()) {
                out.remove("$id");
                // A later reader must not activate ignored siblings under a modern dialect.
                out.keySet().removeIf(key -> !"$ref".equals(key) && !INERT.contains(key) && !JsonKeywords.EXTENSIONS.contains(key));
            } else if (out.size() > 1 && out.keySet().stream().anyMatch(key -> !"$ref".equals(key) && !INERT.contains(key) && !JsonKeywords.EXTENSIONS.contains(key))) {
                // From 2019-09 on, keywords next to a reference do apply: compose them through allOf.
                Object reference = out.remove("$ref");
                var combined = new ArrayList<Object>();
                if (out.get("allOf") instanceof List<?> existing) {
                    combined.addAll(existing);
                }
                combined.add(Map.of("$ref", reference));
                out.put("allOf", Collections.unmodifiableList(combined));
            }
        }
        if (!ctx.assertions()) {
            ASSERTIONS.forEach(out::remove);
            // contains stays as an annotation; its default lower bound no longer asserts.
            if (out.containsKey("contains")) {
                out.put("minContains", 0);
            }
        }
        return Collections.unmodifiableMap(out);
    }

    /** Keywords each publication defines. Anything else in a document is ignored by that draft. */
    private static boolean defined(String key, SchemaDraft draft) {
        return switch (key) {
            case "extends", "disallow", "divisibleBy" -> draft == SchemaDraft.D03;
            case "id" -> draft.beforeDraftSix();
            case "required", "multipleOf", "allOf", "anyOf", "oneOf", "not", "minProperties", "maxProperties" -> draft != SchemaDraft.D03;
            case "$id", "const", "contains", "propertyNames" -> !draft.beforeDraftSix();
            case "if", "then", "else" -> !draft.before2019() || draft == SchemaDraft.D07;
            case "$anchor", "$defs", "dependentRequired", "dependentSchemas", "unevaluatedProperties", "unevaluatedItems", "contentSchema", "minContains", "maxContains" -> !draft.before2019();
            case "dependencies" -> draft.before2019();
            case "additionalItems" -> draft != SchemaDraft.D2020;
            case "$dynamicRef", "$dynamicAnchor", "prefixItems" -> draft == SchemaDraft.D2020;
            case "$recursiveRef", "$recursiveAnchor" -> draft == SchemaDraft.D2019;
            default -> true;
        };
    }

    private void dependencies(Map<String, Object> out, Object value, String at, String compiledPath, Ctx ctx, SchemaDraft draft) {
        if (!(value instanceof Map<?, ?> group)) {
            throw new IllegalArgumentException("Expected object for dependencies");
        }
        var required = new LinkedHashMap<String, Object>();
        var schemas = new LinkedHashMap<String, Object>();
        for (var entry : group.entrySet()) {
            String name = String.valueOf(entry.getKey());
            Object dependency = entry.getValue();
            if (dependency instanceof List<?> names) {
                required.put(name, names);
            } else if (draft == SchemaDraft.D03 && dependency instanceof String single) {
                required.put(name, List.of(single));
            } else {
                String to = compiledPath + "/dependentSchemas/" + escape(name);
                moved.put(at + "/" + escape(name), to);
                schemas.put(name, node(dependency, at + "/" + escape(name), to, ctx));
            }
        }
        out.put("dependentRequired", Collections.unmodifiableMap(required));
        out.put("dependentSchemas", Collections.unmodifiableMap(schemas));
    }

    /** Draft-03 expressed requirements draft-04 spelled differently: required properties, extends, type and disallow. */
    private void draftThree(Map<String, Object> out, Map<String, Object> source, String rawPath, String compiledPath, Ctx ctx, Object parent, String parentAt, Object type, String typeAt, Object disallow, String disallowAt) {
        var allOf = new ArrayList<Object>();
        if (parent != null) {
            List<?> parents = parent instanceof List<?> items ? items : List.of(parent);
            for (int i = 0; i < parents.size(); i++) {
                String from = parentAt + (parent instanceof List<?> ? "/" + i : "");
                String to = compiledPath + "/allOf/" + allOf.size();
                moved.put(from, to);
                allOf.add(node(parents.get(i), from, to, ctx));
            }
        }
        if (type != null) {
            List<?> choices = type instanceof List<?> items ? items : List.of(type);
            if (!choices.contains("any")) {
                if (choices.stream().noneMatch(Map.class::isInstance)) {
                    if (!choices.isEmpty()) {
                        out.put("type", type);
                    }
                } else {
                    String slot = compiledPath + "/allOf/" + allOf.size();
                    if (!(type instanceof List<?>)) {
                        moved.put(typeAt, slot);
                    }
                    var alternatives = new ArrayList<Object>();
                    for (int i = 0; i < choices.size(); i++) {
                        Object choice = choices.get(i);
                        if (choice instanceof Map) {
                            String from = type instanceof List<?> ? typeAt + "/" + i : typeAt;
                            String to = slot + "/anyOf/" + alternatives.size();
                            moved.put(from, to);
                            alternatives.add(node(choice, from, to, ctx));
                        } else {
                            alternatives.add(Map.of("type", choice));
                        }
                    }
                    allOf.add(Map.of("anyOf", Collections.unmodifiableList(alternatives)));
                }
            }
        }
        if (disallow != null) {
            if (disallow instanceof List<?> items ? items.contains("any") : "any".equals(disallow)) {
                allOf.add(Boolean.FALSE);
            } else if (!(disallow instanceof List<?>) && disallow instanceof Map) {
                String to = compiledPath + "/allOf/" + allOf.size() + "/not";
                moved.put(disallowAt, to);
                allOf.add(Map.of("not", node(disallow, disallowAt, to, ctx)));
            } else {
                List<?> choices = disallow instanceof List<?> items ? items : List.of(disallow);
                String anyOf = compiledPath + "/allOf/" + allOf.size() + "/not/anyOf";
                var alternatives = new ArrayList<Object>();
                for (Object choice : choices) {
                    if (!(choice instanceof Map)) {
                        alternatives.add(Map.of("type", choice));
                    }
                }
                for (int i = 0; i < choices.size(); i++) {
                    if (choices.get(i) instanceof Map) {
                        String to = anyOf + "/" + alternatives.size();
                        moved.put(disallowAt + "/" + i, to);
                        alternatives.add(node(choices.get(i), disallowAt + "/" + i, to, ctx));
                    }
                }
                allOf.add(Map.of("not", Map.of("anyOf", Collections.unmodifiableList(alternatives))));
            }
        }
        if (!allOf.isEmpty()) {
            out.put("allOf", Collections.unmodifiableList(allOf));
        }
        List<String> required = map(source.get("properties")).entrySet().stream().filter(entry -> Boolean.TRUE.equals(map(entry.getValue()).get("required"))).map(Map.Entry::getKey).toList();
        if (!required.isEmpty()) {
            out.put("required", required);
        }
    }

    /**
     * Keep a local pointer aimed at its definition when the definition moved. The pointer is
     * relative to the enclosing base scope, so it is rewritten in that scope's coordinates.
     */
    private String redirect(String reference, Ctx ctx) {
        if (!reference.startsWith("#/") || moved.isEmpty()) {
            return reference;
        }
        String target = ctx.baseRaw() + reference.substring(1);
        String relocated = relocate(target);
        if (relocated.equals(target)) {
            return reference;
        }
        String prefix = ctx.baseCompiled().isEmpty() ? "/" : ctx.baseCompiled() + "/";
        if (!relocated.startsWith(prefix)) {
            throw new IllegalStateException("A moved definition left its base scope: " + reference);
        }
        return "#" + relocated.substring(ctx.baseCompiled().length());
    }

    private String relocate(String pointer) {
        String best = null;
        for (String from : moved.keySet()) {
            if ((pointer.equals(from) || pointer.startsWith(from + "/")) && (best == null || from.length() > best.length())) {
                best = from;
            }
        }
        return best == null ? pointer : moved.get(best) + pointer.substring(best.length());
    }

    /** A dialect whose meta-schema declares a vocabulary without validation annotates instead of asserting. */
    private boolean vocabularyAsserts(String dialect) {
        Object meta = metaschemas.get(dialect);
        if (meta == null && dialect.endsWith("#")) {
            meta = metaschemas.get(dialect.substring(0, dialect.length() - 1));
        }
        Object vocabulary = map(meta).get("$vocabulary");
        if (!(vocabulary instanceof Map<?, ?> declared) || declared.isEmpty()) {
            return true;
        }
        return declared.keySet().stream().anyMatch(key -> String.valueOf(key).endsWith("/validation"));
    }

    private static String escape(Object token) {
        return String.valueOf(token).replace("~", "~0").replace("/", "~1");
    }
}
