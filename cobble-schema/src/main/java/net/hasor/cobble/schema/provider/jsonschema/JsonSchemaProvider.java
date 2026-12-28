/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.provider.SchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;

/**
 * JSON Schema provider. Reading compiles a document of draft-03 through 2020-12 into the
 * dialect-free structure, so the container never learns which publication it came from.
 * Writing emits that structure again as JSON Schema 2020-12, which is also what a
 * different provider's structure turns into here.
 */
public final class JsonSchemaProvider implements SchemaProvider {
    private final SchemaDraft fallback;

    public JsonSchemaProvider() {
        this(SchemaDraft.D2020);
    }

    public JsonSchemaProvider(SchemaDraft fallback) {
        this.fallback = Objects.requireNonNull(fallback);
    }

    @Override
    public Schema decode(String document) {
        return read(document, fallback);
    }

    @Override
    public String encode(Schema schema) {
        return write(schema);
    }

    /** Read a document that declares its draft, or is meant as 2020-12. */
    public static Schema read(String json) {
        return read(json, SchemaDraft.D2020);
    }

    /** {@code undeclared} is the draft of a document that carries no {@code $schema}. */
    public static Schema read(String json, SchemaDraft undeclared) {
        return compile(InnerJsonUtils.parse(json), undeclared, Map.of());
    }

    /**
     * {@code metaschemas} maps dialect URIs to their meta-schema documents. A dialect whose
     * vocabulary leaves out validation annotates instead of asserting; an unknown dialect
     * is treated as asserting.
     */
    public static Schema read(String json, SchemaDraft undeclared, Map<String, Object> metaschemas) {
        return compile(InnerJsonUtils.parse(json), undeclared, metaschemas);
    }

    public static Schema read(Map<String, Object> document) {
        return compile(document, SchemaDraft.D2020, Map.of());
    }

    public static Schema read(Map<String, Object> document, SchemaDraft undeclared, Map<String, Object> metaschemas) {
        return compile(document, undeclared, metaschemas);
    }

    /** Compile any JSON value in document position, including boolean schemas. */
    public static Schema compile(Object document, SchemaDraft undeclared, Map<String, Object> metaschemas) {
        Object value = new DialectCompiler(metaschemas).compile(InnerJsonUtils.freeze(document), undeclared);
        return new JsonDocument(InnerJsonUtils.freeze(value), Map.of());
    }

    public static Schema withResource(Schema schema, String uri, Schema resource) {
        var resources = new LinkedHashMap<String, Object>();
        if (schema instanceof JsonDocument document) {
            resources.putAll(document.resources);
        }
        resources.put(uri, toValue(resource));
        return new JsonDocument(toValue(schema), Map.copyOf(resources));
    }

    /** Identifies model metadata for exporters that must namespace vendor extensions. */
    public static boolean isModelExtension(String keyword) {
        return JsonKeywords.EXTENSIONS.contains(keyword);
    }

    public static Object toValue(Schema schema) {
        return schema instanceof JsonDocument document ? document.source : new JsonWriter().write(schema);
    }

    public static Object toValue(Type type) {
        if (type.getResolver() instanceof JsonIndex index) {
            Object source = index.source(type);
            if (source != null) {
                return source;
            }
        }
        Schema schema = new Schema(null);
        schema.setRootType(type);
        return toValue(schema);
    }

    public static Map<String, Object> toMap(Type type) {
        return object(toValue(type));
    }

    public static Map<String, Object> toMap(Schema schema) {
        return object(toValue(schema));
    }

    private static Map<String, Object> object(Object value) {
        if (value instanceof Boolean) {
            throw new IllegalStateException("A boolean schema is not an object");
        }
        return InnerJsonUtils.map(value);
    }

    public static String write(Type type) {
        return InnerJsonUtils.write(toValue(type));
    }

    public static String write(Schema schema) {
        return InnerJsonUtils.write(toValue(schema));
    }
}
