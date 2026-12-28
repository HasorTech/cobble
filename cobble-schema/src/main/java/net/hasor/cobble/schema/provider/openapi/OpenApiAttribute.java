/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.openapi;
import net.hasor.cobble.schema.provider.SchemaAttribute;

public class OpenApiAttribute<T> extends SchemaAttribute<T> {
    public static final OpenApiAttribute<String> TITLE     = new OpenApiAttribute<>("title", String.class);
    public static final OpenApiAttribute<String> VERSION   = new OpenApiAttribute<>("version", String.class);
    public static final OpenApiAttribute<String> COMPONENT = new OpenApiAttribute<>("component", String.class);
    public static final OpenApiAttribute<String> DIALECT   = new OpenApiAttribute<>("jsonSchemaDialect", String.class);

    public static final OpenApiAttribute<Object> EXAMPLE       = new OpenApiAttribute<>("example", Object.class);
    public static final OpenApiAttribute<Object> XML           = new OpenApiAttribute<>("xml", Object.class);
    public static final OpenApiAttribute<Object> DISCRIMINATOR = new OpenApiAttribute<>("discriminator", Object.class);

    public OpenApiAttribute(String name, Class<T> type) {
        super("openapi", name, type);
    }
}
