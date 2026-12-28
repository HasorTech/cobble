/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.openapi;
import java.util.*;
import java.util.regex.Pattern;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.provider.SchemaProvider;
import net.hasor.cobble.schema.provider.jsonschema.JsonPointers;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.provider.jsonschema.SchemaDraft;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.StructureType;

/**
 * OpenAPI provider: embeds schemas into OpenAPI 3.1 documents and restores standalone
 * schemas from OpenAPI 3.0, 3.1 and 3.2 documents, so schemas convert between formats.
 */
public final class OpenApiProvider implements SchemaProvider {
    private static final String  PREFIX = "#/components/schemas/";
    private static final Pattern NAME   = Pattern.compile("[a-zA-Z0-9._-]+");

    private static final String      ROOT        = "x-cobble-root";
    private static final String      DOCUMENT    = "x-cobble-document";
    private static final Set<String> ANNOTATIONS = Set.of("discriminator", "xml", "externalDocs", "example");
    private final        String      component;

    /** With no selector a single component is the root. Multiple components form a catalog. */
    public OpenApiProvider() {
        this(null);
    }

    public OpenApiProvider(String component) {
        if (component != null) {
            checkName(component);
        }
        this.component = component;
    }

    @Override
    public Schema decode(String document) {
        Map<String, Object> api = InnerJsonUtils.map(InnerJsonUtils.parse(document));
        Map<?, ?> schemas = schemas(api);
        String name = component;
        if (name == null && api.get(ROOT) instanceof String main) {
            name = main;
        }
        if (name == null && schemas.size() == 1) {
            name = (String) schemas.keySet().iterator().next();
        }
        if (name != null && !schemas.containsKey(name)) {
            throw new IllegalArgumentException("Missing OpenAPI schema: " + name);
        }
        boolean legacy = api.get("openapi").toString().startsWith("3.0.");
        SchemaDraft draft = legacy ? SchemaDraft.D07 : SchemaDraft.of(api.get("jsonSchemaDialect"));
        var definitions = new LinkedHashMap<String, Object>();
        JsonPointers pointers = new JsonPointers();
        for (var entry : schemas.entrySet()) {
            String key = (String) entry.getKey();
            checkName(key);
            Object value = legacy ? upgrade(entry.getValue()) : entry.getValue();
            value = pointers.mapSchemas(value, this::importAnnotations);
            Schema type = JsonSchemaProvider.compile(value, draft == null ? SchemaDraft.D2020 : draft, Map.of());
            definitions.put(key, pointers.rewrite(JsonSchemaProvider.toValue(type), ref -> {
                if (!ref.startsWith(PREFIX)) {
                    throw new IllegalArgumentException("Expected a local component reference: " + ref);
                }
                String target = ref.substring(PREFIX.length());
                if (!schemas.containsKey(target.split("/", 2)[0])) {
                    throw new IllegalArgumentException("Missing component at " + ref);
                }
                return "#/$defs/" + target;
            }));
        }
        var root = new LinkedHashMap<String, Object>();
        root.put("$defs", definitions);
        var metadata = new LinkedHashMap<>(InnerJsonUtils.map(api.get(DOCUMENT)));
        var info = InnerJsonUtils.map(api.get("info"));
        if (info.get("title") instanceof String title) {
            metadata.put(OpenApiAttribute.TITLE.getCodeKey(), title);
        }
        if (info.get("version") instanceof String version) {
            metadata.put(OpenApiAttribute.VERSION.getCodeKey(), version);
        }
        if (api.get("jsonSchemaDialect") instanceof String dialect) {
            metadata.put(OpenApiAttribute.DIALECT.getCodeKey(), dialect);
        }
        if (name == null) {
            root.put("$model", "catalog");
        } else {
            root.put("$ref", "#/$defs/" + name);
            metadata.put(OpenApiAttribute.COMPONENT.getCodeKey(), name);
        }
        root.put("$document", metadata);
        return JsonSchemaProvider.read(root);
    }

    @Override
    public String encode(Schema schema) {
        Object value = JsonSchemaProvider.toValue(schema);
        var root = new LinkedHashMap<>(InnerJsonUtils.map(value));
        Map<String, Object> definitions = InnerJsonUtils.map(root.get("$defs"));
        String name = component != null ? component : OpenApiAttribute.COMPONENT.get(schema);
        if (name == null && schema.getRootType() instanceof StructureType object) {
            name = object.getStructure().getName();
        }
        if (name == null) {
            name = Objects.requireNonNullElse(schema.getName(), "Root");
        }
        String title = Objects.requireNonNullElse(OpenApiAttribute.TITLE.get(schema), name);
        String version = Objects.requireNonNullElse(OpenApiAttribute.VERSION.get(schema), "1.0.0");
        var components = new LinkedHashMap<String, Object>();
        JsonPointers pointers = new JsonPointers();
        // Independent resources retain their own reference scope and definitions.
        boolean scoped = root.containsKey("$id");
        root.remove("$document");
        if (!scoped) {
            root.remove("$defs");
            for (var entry : definitions.entrySet()) {
                checkName(entry.getKey());
                String entryName = name;
                components.put(entry.getKey(), pointers.rewrite(entry.getValue(), ref -> componentRef(entryName, ref)));
            }
        }
        if (schema.getRootType() != null) {
            checkName(name);
            boolean alias = ("#/$defs/" + name).equals(root.get("$ref")) && components.containsKey(name);
            if (!alias) {
                if (components.containsKey(name)) {
                    throw new IllegalArgumentException("Conflicting OpenAPI component: " + name);
                }
                String entryName = name;
                components.put(name, pointers.rewrite(value instanceof Boolean ? value : root, ref -> componentRef(entryName, ref)));
            }
        }
        components.replaceAll((key, node) -> pointers.mapSchemas(node, this::exportAnnotations));
        var api = new LinkedHashMap<String, Object>();
        api.put("openapi", "3.1.1");
        api.put("info", Map.of("title", title, "version", version));
        api.put("paths", Map.of());
        api.put("components", Map.of("schemas", components));
        if (schema.getRootType() != null && components.size() > 1) {
            api.put(ROOT, name);
        }
        var metadata = new LinkedHashMap<>(schema.getAttributes());
        metadata.keySet().removeAll(List.of(OpenApiAttribute.TITLE.getCodeKey(), OpenApiAttribute.VERSION.getCodeKey(), OpenApiAttribute.COMPONENT.getCodeKey()));
        if (!metadata.isEmpty()) {
            api.put(DOCUMENT, metadata);
        }
        return InnerJsonUtils.write(api);
    }

    private Map<String, Object> importAnnotations(Map<String, Object> node) {
        var attributes = new LinkedHashMap<>(InnerJsonUtils.map(node.get("$attributes")));
        for (String key : List.copyOf(node.keySet())) {
            if (ANNOTATIONS.contains(key) || key.startsWith("x-")) {
                var attr = new OpenApiAttribute<>(key, Object.class);
                attributes.put(attr.getCodeKey(), node.remove(key));
            }
        }
        if (!attributes.isEmpty()) {
            node.put("$attributes", attributes);
        }
        return node;
    }

    private Map<String, Object> exportAnnotations(Map<String, Object> node) {
        var attributes = new LinkedHashMap<>(InnerJsonUtils.map(node.get("$attributes")));
        for (String key : List.copyOf(attributes.keySet())) {
            if (key.startsWith("openapi:")) {
                String name = key.substring("openapi:".length());
                if (ANNOTATIONS.contains(name) || name.startsWith("x-")) {
                    node.put(name, attributes.remove(key));
                }
            }
        }
        if (attributes.isEmpty()) {
            node.remove("$attributes");
        } else {
            node.put("$attributes", attributes);
        }
        return node;
    }

    private String componentRef(String root, String ref) {
        if (ref.startsWith("#/$defs/")) {
            return PREFIX + ref.substring("#/$defs/".length());
        }
        return ref.startsWith(PREFIX) ? ref : PREFIX + root + ref.substring(1);
    }

    /** Return a value for components.schemas, including boolean schemas. */
    public static Object toComponent(String name, Type schema) {
        checkName(name);
        return new JsonPointers().rewrite(JsonSchemaProvider.toValue(schema), ref -> ref.startsWith(PREFIX) ? ref : PREFIX + name + ref.substring(1));
    }

    public static Map<String, Object> toOpenApi(String name, Type schema) {
        return toOpenApi(name, "1.0.0", Map.of(name, schema));
    }

    /** The version belongs to the API described by the document. */
    public static Map<String, Object> toOpenApi(String title, String version, Map<String, Type> schemas) {
        var components = new LinkedHashMap<String, Object>();
        schemas.forEach((name, schema) -> components.put(name, toComponent(name, schema)));
        return Map.of("openapi", "3.1.1", "info", Map.of("title", title, "version", version), "paths", Map.of(), "components", Map.of("schemas", Collections.unmodifiableMap(components)));
    }

    @SuppressWarnings("unchecked")
    public static Type fromOpenApi(String json, String name) {
        return fromOpenApi((Map<String, Object>) InnerJsonUtils.parse(json), name);
    }

    /** Import only the selected component and the other components reachable through local pointers. */
    public static Type fromOpenApi(Map<String, ?> document, String name) {
        checkName(name);
        Map<?, ?> schemas = schemas(document);
        String version = (String) document.get("openapi");
        boolean legacy = version.startsWith("3.0.");
        String dialect = !legacy && document.get("jsonSchemaDialect") instanceof String uri ? uri : null;
        return new Importer(schemas, legacy, dialect, name).extract();
    }

    private static Map<?, ?> schemas(Map<String, ?> document) {
        if (!(document.get("openapi") instanceof String version) || !version.matches("3\\.[012]\\.[0-9]+")) {
            throw new IllegalArgumentException("Expected an OpenAPI 3.0, 3.1 or 3.2 document");
        }
        if (!(document.get("components") instanceof Map<?, ?> components) || !(components.get("schemas") instanceof Map<?, ?> schemas)) {
            throw new IllegalArgumentException("Missing components.schemas");
        }
        return schemas;
    }

    private static void checkName(String name) {
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Invalid OpenAPI component name: " + name);
        }
    }

    private static final class Importer {
        private final Map<?, ?>           schemas;
        private final boolean             legacy;
        private final Map<String, String> targets  = new HashMap<>();
        private final Set<String>         reserved = new HashSet<>();
        private final Queue<String>       pending  = new ArrayDeque<>();
        private final String              dialect;
        private final String              root;
        private final String              defs;
        private final SchemaDraft         fallback;

        private Importer(Map<?, ?> schemas, boolean legacy, String dialect, String root) {
            this.schemas = schemas;
            this.legacy = legacy;
            this.root = root;
            this.dialect = dialect;
            Object schema = schemas.get(root);
            String draft = schema instanceof Map<?, ?> fields && fields.get("$schema") instanceof String uri ? uri : dialect;
            this.defs = draft != null && draft.matches("https?://json-schema[.]org/draft-0[3467]/schema#?") ? "definitions" : "$defs";
            // OpenAPI 3.0 schema objects follow draft-07 once nullable is upgraded; 3.1 and later are 2020-12.
            SchemaDraft declared = dialect == null ? null : SchemaDraft.of(dialect);
            this.fallback = legacy ? SchemaDraft.D07 : declared == null ? SchemaDraft.D2020 : declared;
            if (schema instanceof Map<?, ?> fields && fields.get(defs) instanceof Map<?, ?> existing) {
                existing.keySet().forEach(key -> reserved.add((String) key));
            }
        }

        private Type extract() {
            Object result = read(root);
            if (pending.isEmpty()) {
                return JsonSchemaProvider.compile(result, SchemaDraft.D2020, Map.of()).getRootType();
            }

            var definitions = new LinkedHashMap<String, Object>();
            // Existing definitions have already had their document-relative references rewritten.
            if (InnerJsonUtils.map(result).get(defs) instanceof Map<?, ?> existing) {
                existing.forEach((key, value) -> definitions.put((String) key, value));
            }
            while (!pending.isEmpty()) {
                String name = pending.remove();
                definitions.put(targets.get(name), read(name));
            }
            var body = new LinkedHashMap<>(InnerJsonUtils.map(result));
            body.put(defs, definitions);
            return JsonSchemaProvider.read(body).getRootType();
        }

        private Object read(String name) {
            Object value = schemas.get(name);
            if (value == null) {
                throw new IllegalArgumentException("Missing OpenAPI schema: " + name);
            }
            // A component can override the document's default JSON Schema dialect.
            SchemaDraft declared = value instanceof Map<?, ?> fields ? SchemaDraft.of(fields.get("$schema")) : null;
            var schema = JsonSchemaProvider.compile(legacy ? upgrade(value) : value, declared == null ? fallback : declared, Map.of());
            return new JsonPointers().rewrite(JsonSchemaProvider.toValue(schema), this::rewrite);
        }

        private String rewrite(String ref) {
            if (!ref.startsWith(PREFIX)) {
                throw new IllegalArgumentException("Expected a local component reference: " + ref);
            }
            int end = ref.indexOf('/', PREFIX.length());
            String name = ref.substring(PREFIX.length(), end < 0 ? ref.length() : end);
            checkName(name);
            String pointer = root.equals(name) ? "#" : "#/" + defs + "/" + targets.computeIfAbsent(name, this::reserve);
            return end < 0 ? pointer : pointer + ref.substring(end);
        }

        // Reserve a key before visiting the target so mutually recursive schemas terminate.
        private String reserve(String name) {
            String target = name;
            while (!reserved.add(target)) {
                target = "_" + target;
            }
            pending.add(name);
            return target;
        }
    }

    // OpenAPI 3.0 applies nullable only alongside an explicit type. Examples and defaults are literal data.
    private static Object upgrade(Object value) {
        if (!(value instanceof Map<?, ?> fields)) {
            return value;
        }
        if (fields.containsKey("$ref")) {
            return Map.of("$ref", fields.get("$ref"));
        }
        var result = new LinkedHashMap<String, Object>();
        fields.forEach((key, item) -> {
            String name = (String) key;
            switch (name) {
                case "properties" -> {
                    var properties = new LinkedHashMap<String, Object>();
                    if (!(item instanceof Map<?, ?> members)) {
                        throw new IllegalArgumentException("Expected an object for properties");
                    }
                    members.forEach((k, v) -> properties.put((String) k, upgrade(v)));
                    result.put(name, properties);
                }
                case "items", "additionalProperties", "not" -> result.put(name, upgrade(item));
                case "allOf", "oneOf", "anyOf" -> {
                    if (!(item instanceof List<?> alternatives)) {
                        throw new IllegalArgumentException("Expected an array for " + name);
                    }
                    result.put(name, alternatives.stream().map(OpenApiProvider::upgrade).toList());
                }
                default -> result.put(name, item);
            }
        });
        if (Boolean.TRUE.equals(result.remove("nullable")) && result.get("type") instanceof String type) {
            result.put("type", List.of(type, "null"));
        }
        for (String bound : List.of("Minimum", "Maximum")) {
            String exclusive = "exclusive" + bound;
            if (Boolean.TRUE.equals(result.remove(exclusive))) {
                String key = bound.toLowerCase(Locale.ROOT);
                if (!result.containsKey(key)) {
                    throw new IllegalArgumentException("Missing " + key);
                }
                result.put(exclusive, result.remove(key));
            }
        }
        return result;
    }
}
