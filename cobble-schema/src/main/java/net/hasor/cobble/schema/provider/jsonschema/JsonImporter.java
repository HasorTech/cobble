/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.*;
import net.hasor.cobble.schema.provider.SchemaAttribute;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import static net.hasor.cobble.schema.InnerJsonUtils.list;
import static net.hasor.cobble.schema.InnerJsonUtils.map;
import static net.hasor.cobble.schema.provider.jsonschema.JsonKeywords.*;

/** Builds ordinary model objects. The importer and its recursion guard live only during decode. */
final class JsonImporter {
    private final JsonIndex   index;
    private final Set<Object> building = Collections.newSetFromMap(new IdentityHashMap<>());

    JsonImporter(JsonIndex index) {
        this.index = index;
    }

    void read(Schema document, Object source) {
        Map<String, Object> fields = map(source);
        if (!"catalog".equals(fields.get("$model"))) {
            document.setRootType(type(source));
        }
        document.setDescription((String) fields.get("$documentDescription"));
        attributes(document, fields.get("$document"));
        restoreRules(document, fields, "schema");
        for (String group : List.of("$defs", "definitions")) {
            map(fields.get(group)).forEach((name, value) -> {
                Type type = type(value);
                if (document.findType(name) == null && !name.isBlank()) {
                    document.addType(name, type);
                }
                if (type instanceof StructureType object && name.equals(object.getStructure().getName()) && !name.isBlank() && document.findStructure(name) == null) {
                    document.addStructure(object.getStructure());
                }
            });
        }
        index.nodes().forEach(this::type);
    }

    private Type type(Object node) {
        Type existing = index.type(node);
        if (existing != null) {
            return existing;
        }
        if (!building.add(node)) {
            return index.recursion(node);
        }
        try {
            var fields = map(node);
            if (fields.get("$ref") instanceof String ref) {
                Object target;
                try {
                    target = index.follow(node, ref, List.of());
                } catch (IllegalArgumentException e) {
                    // A later withResource() may supply the target. Fail strictly on use.
                    target = null;
                }
                Type resolved = target == null || index.crossesScope(node, target) ? index.reference(node, ref) : type(target);
                if (resolved instanceof StructureType object && (fields.containsKey(ATTRIBUTES) || fields.containsKey("description") || map(fields.get("$rules")).containsKey("type"))) {
                    resolved = new StructureType(object.getStructure());
                    attributes(resolved, fields.get(ATTRIBUTES));
                    resolved.setDescription((String) fields.get("description"));
                    restoreRules(resolved, fields, "type");
                }
                return bind(node, resolved);
            }

            Object expected = fields.get("type");
            String name = index.name(node);
            if (name == null && fields.get("title") instanceof String title) {
                name = title;
            }
            boolean objectKind = "object".equals(expected) || list(expected).contains("object");
            boolean arrayKind = "array".equals(expected) || list(expected).contains("array");
            Structure object = objectKind || fields.keySet().stream().anyMatch(MEMBERS::contains) ? new Structure(name) : null;
            ArrayType array = null;
            if (arrayKind || fields.keySet().stream().anyMatch(ELEMENTS::contains)) {
                Object items = fields.get("items");
                String collection = Boolean.TRUE.equals(fields.get("uniqueItems")) ? "SET" : "ARRAY";
                collection = (String) fields.getOrDefault("$collection", collection);
                array = items instanceof Map || Boolean.TRUE.equals(items) ? new ArrayType(collection, type(items)) : new ArrayType(collection, null);
            }
            List<?> all = list(fields.get("allOf"));
            boolean singleReference = all.size() == 1 && map(all.get(0)).containsKey("$ref");
            if (singleReference && fields.keySet().stream().allMatch(Set.of("allOf", "default", MEMBER_ATTRS, "$memberDescription")::contains)) {
                return bind(node, type(all.get(0)));
            }
            Type model;
            boolean handledAllOf = false;
            if (expected instanceof List<?> kinds) {
                List<Type> options = new ArrayList<>();
                for (Object kind : kinds) {
                    options.add(kind((String) kind, fields, object, array));
                }
                model = composed("anyOf", options);
            } else if (expected instanceof String kind) {
                model = kind(kind, fields, object, array);
            } else if (object != null) {
                model = new StructureType(object);
                model.setInferred(true);
                if (array != null) {
                    array.setInferred(true);
                    model = composed("allOf", List.of(model, array));
                }
            } else if (array != null) {
                model = array;
                model.setInferred(true);
            } else {
                model = new AnyType();
            }
            if (singleReference) {
                Type parent = type(all.get(0));
                if (model instanceof StructureType local && parent instanceof StructureType) {
                    local.getStructure().addConstraint(new JsonSubschema("allOf", List.of(parent)));
                    handledAllOf = true;
                } else if (model instanceof AnyType && expected == null && parent instanceof StructureType reference && !fields.containsKey("anyOf") && !fields.containsKey("oneOf")) {
                    model = new StructureType(reference.getStructure());
                    handledAllOf = true;
                } else if (parent instanceof BasicType base && (expected == null || model instanceof BasicType basic && basic.getPrimitive() == base.getPrimitive())) {
                    model = new BasicType(base.getName(), base);
                    handledAllOf = true;
                }
            }
            model = enumeration(model, fields);
            bind(node, model);
            if (Boolean.FALSE.equals(node)) {
                model.addConstraint(new Constraint("never", true));
            } else if (Boolean.TRUE.equals(node)) {
                model.setInferred(true);
            }
            metadata(model, object, fields);
            if (object != null) {
                members(object, fields);
            }
            constraints(model, object, array, fields, node, handledAllOf);
            return model;
        } finally {
            building.remove(node);
        }
    }

    private Type composed(String kind, List<Type> types) {
        Type model = new AnyType();
        model.addConstraint(new JsonSubschema(kind, types));
        return model;
    }

    private Type bind(Object node, Type type) {
        type.setResolver(index);
        index.bind(node, type);
        return type;
    }

    private List<Type> types(Object value) {
        return list(value).stream().map(this::type).toList();
    }

    private Map<String, Type> group(Object value) {
        Map<String, Type> result = new LinkedHashMap<>();
        map(value).forEach((key, child) -> result.put(key, type(child)));
        return result;
    }

    private Type enumeration(Type model, Map<String, Object> fields) {
        if (fields.get("$enumElements") instanceof List<?> entries) {
            EnumType enumeration = new EnumType(model);
            for (Object entry : entries) {
                var item = map(entry);
                EnumElement e = new EnumElement((String) item.get("name"), item.get("value"));
                attributes(e, item.get("attributes"));
                e.setDescription((String) item.get("description"));
                enumeration.addElement(e);
            }
            model = enumeration;
        } else if (fields.get("enum") instanceof List<?> values && !values.isEmpty() && values.stream().allMatch(String.class::isInstance) && new HashSet<>(values).size() == values.size()) {
            EnumType enumeration = new EnumType(model);
            for (Object value : values) {
                enumeration.addElement(new EnumElement((String) value, value));
            }
            model = enumeration;
        }
        return model;
    }

    private void metadata(Type model, Structure structure, Map<String, Object> fields) {
        if (fields.get("title") instanceof String title) {
            JsonSchemaAttribute.TITLE.set(model, title);
        }
        if (fields.get("format") instanceof String format) {
            JsonSchemaAttribute.FORMAT.set(model, format);
        }
        if (fields.get("contentEncoding") instanceof String encoding) {
            JsonSchemaAttribute.ENCODING.set(model, encoding);
        }
        if (fields.get("$id") instanceof String id) {
            JsonSchemaAttribute.ID.set(model, id);
        }
        if (fields.get("$anchor") instanceof String anchor) {
            JsonSchemaAttribute.ANCHOR.set(model, anchor);
        }
        if (fields.get("description") instanceof String description) {
            model.setDescription(description);
        }
        attributes(model, fields.get(ATTRIBUTES));
        if (structure != null) {
            attributes(structure, fields.get(STRUCTURE_ATTRS));
            structure.setDescription((String) fields.get("$structureDescription"));
        }
        restoreRules(model, fields, "type");
        if (structure != null) {
            restoreRules(structure, fields, "structure");
        }
    }

    private Type kind(String kind, Map<String, Object> fields, Structure structure, ArrayType array) {
        if ("array".equals(kind)) {
            return array;
        }
        if ("object".equals(kind)) {
            if (!(fields.get("type") instanceof List<?>) && map(fields.get("properties")).isEmpty() && (fields.containsKey("$mapKey") || fields.get("additionalProperties") instanceof Map && !fields.containsKey("properties")) && !fields.containsKey("patternProperties") && fields.containsKey("additionalProperties")) {
                Type key = fields.containsKey("propertyNames") ? type(fields.get("propertyNames")) : BasicType.STRING;
                return new MapType(key, type(fields.get("additionalProperties")));
            }
            return new StructureType(structure);
        }
        BasicType base = switch (kind) {
            case "boolean" -> BasicType.BOOLEAN;
            case "integer" -> BasicType.INTEGER;
            case "number" -> BasicType.NUMBER;
            case "string" -> BasicType.STRING;
            case "null" -> BasicType.NULL;
            default -> throw new IllegalArgumentException("Unknown type: " + kind);
        };
        if ("number".equals(kind) && ("double".equals(fields.get("format")) || "float".equals(fields.get("format")))) {
            base = BasicType.FLOAT;
        } else if ("string".equals(kind)) {
            base = switch (String.valueOf(fields.get("format"))) {
                case "date" -> BasicType.DATE;
                case "date-time" -> BasicType.DATETIME;
                case "time" -> BasicType.TIME;
                case "duration" -> BasicType.DURATION;
                case "binary", "byte" -> BasicType.BINARY;
                default -> fields.containsKey("contentEncoding") ? BasicType.BINARY : BasicType.STRING;
            };
        }
        if (fields.get("$primitive") instanceof String primitive) {
            base = switch (primitive) {
                case "FLOAT" -> BasicType.FLOAT;
                case "DECIMAL" -> BasicType.DECIMAL;
                case "CHAR" -> BasicType.CHAR;
                case "BINARY" -> BasicType.BINARY;
                case "DATE" -> BasicType.DATE;
                case "TIME" -> BasicType.TIME;
                case "DATETIME" -> BasicType.DATETIME;
                case "DURATION" -> BasicType.DURATION;
                default -> base;
            };
        }
        return new BasicType((String) fields.getOrDefault("$basic", base.getName()), base);
    }

    private void constraints(Type model, Structure object, ArrayType array, Map<String, Object> fields, Object node, boolean handledAllOf) {
        // Rules on a structure must survive use through another StructureType.
        Constrained shape = model instanceof StructureType && object != null ? object : model;
        List<String> special = new ArrayList<>();
        for (var entry : fields.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            Constrained owner = shape;
            // Keep coverage rules on the enclosing type so they include successful reference branches.
            if (MEMBERS.contains(key) && !(model instanceof MapType) && !"unevaluatedProperties".equals(key)) {
                owner = object;
            } else if (ELEMENTS.contains(key) && !"unevaluatedItems".equals(key)) {
                owner = array;
            }
            if (handledAllOf && "allOf".equals(key)) {
                continue;
            }
            if (SOURCE_ONLY.contains(key)) {
                special.add(key);
            }
            switch (key) {
                case "required" -> {
                    List<?> missing = list(value).stream().filter(k -> object.getProperty((String) k) == null).toList();
                    if (!missing.isEmpty()) {
                        owner.addConstraint(new Constraint(key, missing));
                    }
                }
                case "patternProperties" -> owner.addConstraint(new JsonMapping(key, group(value)));
                case "prefixItems" -> owner.addConstraint(new JsonMapping(key, types(value)));
                case "additionalProperties" -> {
                    if (!(model instanceof MapType)) {
                        if (value instanceof Boolean) {
                            owner.addConstraint(new Constraint(key, value));
                        } else {
                            special.add(key);
                            owner.addConstraint(new JsonMapping(key, type(value)));
                        }
                    }
                }
                case "minContains", "maxContains" -> {
                    if (!fields.containsKey("$rules")) {
                        (array == null ? model : array).addConstraint(new Constraint(key, value));
                    }
                }
                case "items" -> {
                    if (value instanceof Boolean) {
                        owner.addConstraint(new Constraint(key, value));
                    }
                }
                case "dependentSchemas" -> owner.addConstraint(new JsonSubschema(key, group(value)));
                case "if", "then", "else" -> owner.addConstraint(new JsonSubschema(key, type(value)));
                case "propertyNames", "not", "contains", "unevaluatedProperties", "unevaluatedItems" -> {
                    if (!key.equals("propertyNames") || !(model instanceof MapType)) {
                        owner.addConstraint(new JsonSubschema(key, type(value)));
                    }
                }
                case "allOf", "anyOf", "oneOf" -> {
                    if (!"allOf".equals(key) || !fields.containsKey("$rules")) {
                        if (!(model instanceof AnyType) || model.getConstraints().stream().anyMatch(JsonSubschema.class::isInstance)) {
                            special.add(key);
                        }
                        owner.addConstraint(new JsonSubschema(key, types(value)));
                    }
                }
                case "$dynamicRef", "$recursiveRef" -> owner.addConstraint(new JsonSubschema(key, index.reference(node, (String) value)));
                default -> {
                    if (!GROUPS.contains(key) && !SINGLES.contains(key) && !SEQUENCES.contains(key) && !IDENTITY.contains(key) && !METADATA.contains(key) && !EXTENSIONS.contains(key) && !fields.containsKey("$rules") && !(key.equals("enum") && model instanceof EnumType)) {
                        Constraint rule = new Constraint(key, value);
                        attributes(rule, map(fields.get(CONSTRAINT_ATTRS)).get(key));
                        model.addConstraint(rule);
                    }
                }
            }
        }
        if (!special.isEmpty()) {
            String reason = "JSON Schema " + String.join(", ", special);
            SchemaAttribute.SOURCE_ONLY.set(model, reason);
            if (object != null && shape == object) {
                SchemaAttribute.SOURCE_ONLY.set(object, reason);
            }
        }
    }

    private void members(Structure structure, Map<String, Object> fields) {
        map(fields.get("properties")).forEach((name, child) -> {
            var declarations = map(child);
            Property property = structure.addProperty(name, type(child));
            property.setRequired(list(fields.get("required")).contains(name));
            if (declarations.containsKey("default")) {
                property.setDefaultValue(declarations.get("default"));
            }
            if (declarations.getOrDefault("$memberDescription", declarations.get("description")) instanceof String description) {
                property.setDescription(description);
            }
            attributes(property, declarations.get(MEMBER_ATTRS));
            restoreRules(property, declarations, "property");
            if (!declarations.containsKey("$rules")) {
                for (String access : List.of("readOnly", "writeOnly")) {
                    if (declarations.containsKey(access)) {
                        property.addConstraint(new Constraint(access, declarations.get(access)));
                    }
                }
            }
            separateMember(property, declarations);
        });
    }

    private void separateMember(Property property, Map<String, Object> fields) {
        Type model = property.getType();
        if (fields.containsKey("$ref") || !index.owns(model, fields)) {
            return;
        }
        var declarations = new LinkedHashMap<>(map(fields.get("$rules")));
        if (property.getConstraints().isEmpty() && !fields.containsKey(MEMBER_ATTRS) && !property.hasDefaultValue() && !fields.containsKey("$memberDescription") && !fields.containsKey("readOnly") && !fields.containsKey("writeOnly")) {
            return;
        }
        var detached = new LinkedHashMap<>(fields);
        detached.keySet().removeAll(List.of(MEMBER_ATTRS, "$memberDescription", "default", "readOnly", "writeOnly"));
        declarations.remove("property");
        if (declarations.isEmpty()) {
            detached.remove("$rules");
        } else {
            detached.put("$rules", Collections.unmodifiableMap(declarations));
        }
        for (Constraint rule : property.getConstraints()) {
            if (model.getConstraints(rule.getKind()).isEmpty() && Objects.equals(detached.get(rule.getKind()), rule.getValue())) {
                detached.remove(rule.getKind());
            }
        }
        index.separate(model, Collections.unmodifiableMap(detached));
    }

    private void restoreRules(Constrained owner, Map<String, Object> fields, String position) {
        for (Object value : list(map(fields.get("$rules")).get(position))) {
            var entry = map(value);
            Constraint rule = new Constraint((String) entry.get("kind"), (String) entry.get("name"), entry.get("value"));
            attributes(rule, entry.get("attributes"));
            owner.addConstraint(rule);
        }
    }

    private void attributes(AttributeBag bag, Object source) {
        map(source).forEach(bag::setAttribute);
    }

}

