/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import net.hasor.cobble.schema.provider.SchemaAttribute;

public class JsonSchemaAttribute<T> extends SchemaAttribute<T> {
    public static final JsonSchemaAttribute<String> TITLE    = new JsonSchemaAttribute<>("title", String.class);
    public static final JsonSchemaAttribute<String> FORMAT   = new JsonSchemaAttribute<>("format", String.class);
    public static final JsonSchemaAttribute<String> ID       = new JsonSchemaAttribute<>("$id", String.class);
    public static final JsonSchemaAttribute<String> ENCODING = new JsonSchemaAttribute<>("contentEncoding", String.class);
    public static final JsonSchemaAttribute<String> ANCHOR   = new JsonSchemaAttribute<>("$anchor", String.class);

    public JsonSchemaAttribute(String name, Class<T> type) {
        super("jsonschema", name, type);
    }
}
