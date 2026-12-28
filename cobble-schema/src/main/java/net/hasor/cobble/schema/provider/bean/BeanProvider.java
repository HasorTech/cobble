/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.lang.reflect.Type;

/**
 * Bean provider: compiles Java types into schema structures. Instance fields and record
 * components are mapped through {@link BeanSemantics}. Supported Bean Validation
 * annotations can be projected to schema keywords without a validation engine.
 */
public final class BeanProvider {
    private BeanProvider() {
    }

    /** Compile a Java type, including inheritance, generics, arrays, nested objects and recursive references. */
    public static net.hasor.cobble.schema.struct.Type of(Type type) {
        return BeanSemantics.describe(type, BeanSemantics.Options.defaults());
    }

    public static net.hasor.cobble.schema.struct.Type of(Type type, BeanSemantics.Options options) {
        return BeanSemantics.describe(type, options);
    }

    /** Compile a parameter: the declared type plus the member's constraint annotations. */
    public static net.hasor.cobble.schema.struct.Type of(Parameter parameter) {
        return of(parameter, BeanSemantics.Options.defaults());
    }

    public static net.hasor.cobble.schema.struct.Type of(Parameter parameter, BeanSemantics.Options options) {
        return BeanSemantics.describe(parameter.getParameterizedType(), options, parameter);
    }

    /** Compile a field: the declared type plus the member's constraint annotations. */
    public static net.hasor.cobble.schema.struct.Type of(Field field) {
        return of(field, BeanSemantics.Options.defaults());
    }

    public static net.hasor.cobble.schema.struct.Type of(Field field, BeanSemantics.Options options) {
        return BeanSemantics.describe(field.getGenericType(), options, field);
    }
}
