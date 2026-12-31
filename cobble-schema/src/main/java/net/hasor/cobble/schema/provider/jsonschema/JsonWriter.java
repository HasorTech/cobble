/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.*;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;

/** One export scope. References follow declaration identity, including anonymous recursive structures.
 * @hidden
 */
public final class JsonWriter {
    private final boolean inferred;

    private final Map<Object, String> positions   = new IdentityHashMap<>();
    private final Map<String, Object> definitions = new LinkedHashMap<>();

    JsonWriter() {
        this(false);
    }

    private JsonWriter(boolean inferred) {
        this.inferred = inferred;
    }

    /** Inferred data models use standard schema keywords for names, descriptions and assertions. */
    public static Type compileInferred(Schema schema) {
        Object value = new JsonWriter(true).write(schema);
        return JsonSchemaProvider.compile(value, SchemaDraft.D2020, Map.of()).getRootType();
    }

    Object write(Schema schema) {
        if (!schema.getFunctions().isEmpty()) {
            throw new IllegalArgumentException("JSON Schema cannot describe function " + schema.getFunctions().get(0).getName());
        }
        for (Structure structure : schema.getStructures()) {
            positions.put(structure, "#/$defs/" + escape(structure.getName()));
        }
        schema.getTypes().forEach((name, type) -> positions.putIfAbsent(type, "#/$defs/" + escape(name)));
        for (Structure structure : schema.getStructures()) {
            Type named = schema.findType(structure.getName());
            if (named instanceof StructureType reference && reference.getStructure() == structure) {
                continue;
            }
            definitions.put(structure.getName(), object(structure, positions.get(structure)));
        }
        schema.getTypes().forEach((name, type) -> {
            if (definitions.containsKey(name)) {
                throw new IllegalArgumentException("Ambiguous JSON definition " + name);
            }
            definitions.put(name, type(type, "#/$defs/" + escape(name)));
        });
        Map<String, Object> root = schema.getRootType() == null ? new LinkedHashMap<>() : type(schema.getRootType(), "#");
        if (schema.getRootType() == null) {
            root.put("$model", "catalog");
        }
        if (!definitions.isEmpty()) {
            root.put("$defs", definitions);
        }
        put(root, "$catalog", schema.getName());
        put(root, "$documentDescription", schema.getDescription());
        attributes(root, "$document", schema);
        rules(root, "schema", schema, "#");
        return InnerJsonUtils.freeze(root);
    }

    private String escape(String name) {
        return name.replace("~", "~0").replace("/", "~1");
    }

    private Map<String, Object> type(Type type, String path) {
        return type(type, path, false);
    }

    private Map<String, Object> type(Type type, String path, boolean memberRules) {
        Map<String, Object> out = new LinkedHashMap<>();
        String address = positions.get(type);
        if (address != null && !path.equals(address)) {
            out.put("$ref", address);
            return out;
        }
        if (type.getResolver() instanceof JsonIndex index && index.hasSource(type)) {
            Object embedded = JsonSchemaProvider.toValue(type);
            Object adjusted = new JsonPointers().rewrite(embedded, ref -> path + ref.substring(1));
            if (adjusted instanceof Boolean flag) {
                out.put("allOf", List.of(flag));
            } else {
                out.putAll(InnerJsonUtils.map(adjusted));
            }
            return out;
        }
        if (type instanceof BasicType basic) {
            String primitive = basic.getPrimitive().getName();
            String kind = switch (primitive) {
                case "VOID" -> throw new IllegalArgumentException("Void at " + path);
                case "FLOAT", "DECIMAL" -> "number";
                case "CHAR", "DATE", "TIME", "DATETIME", "DURATION", "BINARY" -> "string";
                default -> primitive.toLowerCase(Locale.ROOT);
            };
            out.put("type", kind);
            switch (primitive) {
                case "FLOAT" -> out.put("format", "double");
                case "DATETIME" -> out.put("format", "date-time");
                case "TIME", "DATE", "DURATION" -> out.put("format", primitive.toLowerCase(Locale.ROOT));
                case "BINARY" -> out.put("contentEncoding", "base64");
            }
            if (!kind.equalsIgnoreCase(basic.getName()) || !primitive.equals(basic.getName())) {
                out.put("$basic", basic.getName());
                out.put("$primitive", primitive);
            }
            if ("CHAR".equals(primitive)) {
                out.put("minLength", 1);
                out.put("maxLength", 1);
            }
            for (BasicType base = basic.getBaseType(); base != null; base = base.getBaseType()) {
                if (positions.containsKey(base)) {
                    out.put("allOf", List.of(Map.of("$ref", positions.get(base))));
                    break;
                }
                rules(out, "type", base, path);
            }
        } else if (type instanceof StructureType reference) {
            Structure target = reference.getStructure();
            String previous = positions.putIfAbsent(target, path);
            if (previous == null || previous.equals(path)) {
                out.putAll(object(target, path));
            } else {
                out.put("$ref", previous);
            }
        } else if (type instanceof ArrayType array) {
            out.put("type", "array");
            if (array.hasElementType()) {
                out.put("items", type(array.getElementType(), path + "/items"));
            }
            if (!inferred) {
                out.put("$collection", array.getCollectionType());
            }
            if ("SET".equalsIgnoreCase(array.getCollectionType())) {
                out.put("uniqueItems", true);
            }
        } else if (type instanceof MapType map) {
            if (map.getKeyType() instanceof BasicType basic && basic.getPrimitive() != BasicType.STRING) {
                throw new IllegalArgumentException("JSON object keys must be strings at " + path);
            }
            out.put("type", "object");
            if (!inferred) {
                out.put("$mapKey", true);
            }
            var keys = type(map.getKeyType(), path + "/propertyNames");
            if (!inferred || !keys.equals(Map.of("type", "string"))) {
                out.put("propertyNames", keys);
            }
            out.put("additionalProperties", type(map.getValueType(), path + "/additionalProperties"));
        } else if (type instanceof EnumType enumeration) {
            out.putAll(type(enumeration.getUnderlyingType(), path));
            var entries = new ArrayList<Map<String, Object>>();
            for (EnumElement element : enumeration.getElements()) {
                var entry = new LinkedHashMap<String, Object>();
                entry.put("name", element.getName());
                entry.put("value", element.getValue());
                put(entry, "description", element.getDescription());
                attributes(entry, "attributes", element);
                entries.add(entry);
            }
            if (!inferred || entries.stream().anyMatch(e -> e.size() > 2 || !e.get("name").equals(e.get("value")))) {
                out.put("$enumElements", entries);
            }
            out.put("enum", enumeration.getElements().stream().map(EnumElement::getValue).toList());
        } else if (!(type instanceof AnyType)) {
            throw new IllegalArgumentException("Unsupported " + type.getClass().getName() + " at " + path);
        }
        put(out, "title", JsonSchemaAttribute.TITLE.get(type));
        put(out, "format", JsonSchemaAttribute.FORMAT.get(type));
        put(out, "contentEncoding", JsonSchemaAttribute.ENCODING.get(type));
        put(out, "$id", JsonSchemaAttribute.ID.get(type));
        put(out, "$anchor", JsonSchemaAttribute.ANCHOR.get(type));
        put(out, "description", type.getDescription());
        if (!inferred || type.getAttributes().keySet().stream().anyMatch(key -> !key.startsWith("jsonschema:") || !out.containsKey(key.substring("jsonschema:".length())))) {
            attributes(out, "$attributes", type);
        }
        // The importer restores all owners from $rules as soon as one owner needs it.
        boolean compact = inferred && !memberRules && !out.containsKey("$ref") && !out.containsKey("$rules") && simpleRules(type);
        rules(out, "type", type, path, compact);
        return out;
    }

    private boolean simpleRules(Type type) {
        // Several resolvers can constrain the same keyword. A single key would discard earlier rules.
        Set<String> seen = new HashSet<>();
        for (Constraint rule : type.getConstraints()) {
            if (rule.getName() != null || !rule.getAttributes().isEmpty() || !seen.add(rule.getKind())) {
                return false;
            }
        }
        return true;
    }

    private void alternatives(Map<String, Object> out, String key, List<Type> types, String path) {
        var values = new ArrayList<>();
        for (Type type : types) {
            values.add(type(type, path + "/" + key + "/" + values.size()));
        }
        out.put(key, values);
    }

    private Map<String, Object> object(Structure structure, String path) {
        if (!structure.getFunctions().isEmpty()) {
            throw new IllegalArgumentException("Unsupported method " + structure.getFunctions().get(0).getName() + " at " + path);
        }
        var out = new LinkedHashMap<String, Object>();
        out.put("type", "object");
        if (!inferred) {
            put(out, "title", structure.getName());
        }
        put(out, "$structureDescription", structure.getDescription());
        attributes(out, "$structure", structure);
        rules(out, "structure", structure, path);
        var fields = new LinkedHashMap<String, Object>();
        var required = new LinkedHashSet<Object>(InnerJsonUtils.list(out.get("required")));
        for (Property property : structure.getProperties()) {
            String name = property.getName();
            String childPath = path + "/properties/" + escape(name);
            Map<String, Object> child = type(property.getType(), childPath, !property.getConstraints().isEmpty());
            if (property.isRequired()) {
                required.add(name);
            }
            if (property.hasDefaultValue()) {
                if (child.containsKey("$ref")) {
                    child.put("allOf", List.of(Map.of("$ref", child.remove("$ref"))));
                }
                child.put("default", property.getDefaultValue());
            }
            put(child, inferred && !child.containsKey("description") ? "description" : "$memberDescription", property.getDescription());
            attributes(child, "$member", property);
            rules(child, "property", property, childPath);
            fields.put(name, child);
        }
        out.put("properties", fields);
        if (!required.isEmpty()) {
            out.put("required", List.copyOf(required));
        }
        return out;
    }

    private void put(Map<String, Object> out, String key, Object value) {
        if (value != null) {
            out.put(key, value);
        }
    }

    private void attributes(Map<String, Object> out, String key, AttributeBag owner) {
        if (!owner.getAttributes().isEmpty()) {
            out.put(key, owner.getAttributes());
        }
    }

    // Standard assertions are emitted alongside ordered declarations for lossless ownership.
    private void rules(Map<String, Object> out, String position, Constrained owner, String path) {
        rules(out, position, owner, path, false);
    }

    private void rules(Map<String, Object> out, String position, Constrained owner, String path, boolean compact) {
        for (Constraint rule : owner.getConstraints()) {
            String key = rule.getKind();
            Object value = rule.getValue();
            // Subschema arguments are model edges. Encode each at its actual pointer, never as a literal in $rules.
            if (value instanceof ReferenceType ref && JsonKeywords.REFERENCES.contains(key)) {
                out.put(key, ref.getReference());
                continue;
            }
            if (value instanceof Type child && JsonKeywords.SINGLES.contains(key)) {
                out.put(key, type(child, path + "/" + key));
                continue;
            }
            if (value instanceof Map<?, ?> group && JsonKeywords.GROUPS.contains(key) && group.values().stream().allMatch(Type.class::isInstance)) {
                var fields = new LinkedHashMap<String, Object>();
                group.forEach((name, child) -> fields.put((String) name, type((Type) child, path + "/" + key + "/" + escape((String) name))));
                out.put(key, fields);
                continue;
            }
            if (value instanceof List<?> list && JsonKeywords.SEQUENCES.contains(key) && list.stream().allMatch(Type.class::isInstance)) {
                alternatives(out, key, list.stream().map(Type.class::cast).toList(), path);
                continue;
            }
            boolean allowance = ("items".equals(key) || "additionalProperties".equals(key)) && value instanceof Boolean;
            if ("required".equals(key) || allowance && rule.getName() == null && rule.getAttributes().isEmpty()) {
                out.put(key, value);
                continue;
            }
            if (compact || inferred && "type".equals(key)) {
                out.put(key, value);
                continue;
            }
            var groups = new LinkedHashMap<>(InnerJsonUtils.map(out.get("$rules")));
            out.put("$rules", groups);
            var entry = new LinkedHashMap<String, Object>();
            entry.put("kind", rule.getKind());
            put(entry, "name", rule.getName());
            entry.put("value", rule.getValue());
            attributes(entry, "attributes", rule);
            List<Object> entries = new ArrayList<>(InnerJsonUtils.list(groups.get(position)));
            entries.add(entry);
            groups.put(position, entries);
            if ("exactlyOneGroup".equals(key) || "atMostOneGroup".equals(key)) {
                List<Object> groupsToCheck = new ArrayList<>(InnerJsonUtils.list(out.get("allOf")));
                groupsToCheck.add(choice(rule));
                out.put("allOf", groupsToCheck);
                continue;
            }
            if ("schema".equals(position) || JsonKeywords.IDENTITY.contains(key) || JsonKeywords.EXTENSIONS.contains(key)) {
                continue;
            }
            if (out.containsKey(key)) {
                List<Object> extra = new ArrayList<>(InnerJsonUtils.list(out.get("allOf")));
                out.put("allOf", extra);
                extra.add(Collections.singletonMap(key, rule.getValue()));
            } else {
                out.put(key, rule.getValue());
            }
        }
    }

    /** A sequence in a choice must be complete even when another branch matches. */
    private Map<String, Object> choice(Constraint rule) {
        List<Object> options = new ArrayList<>();
        Map<String, Object> dependencies = new LinkedHashMap<>();
        for (Object group : (List<?>) rule.getValue()) {
            List<?> fields = (List<?>) group;
            options.add(Map.of("required", fields));
            if (fields.size() > 1) {
                for (Object field : fields) {
                    dependencies.put((String) field, fields);
                }
            }
        }
        if ("atMostOneGroup".equals(rule.getKind())) {
            options.add(Map.of("not", Map.of("anyOf", List.copyOf(options))));
        }
        return dependencies.isEmpty() ? Map.of("oneOf", options) : Map.of("oneOf", options, "dependentRequired", dependencies);
    }
}
