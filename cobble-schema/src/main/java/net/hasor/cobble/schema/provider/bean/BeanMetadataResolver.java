/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.hasor.cobble.schema.struct.Function;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.EnumElement;
import net.hasor.cobble.schema.struct.types.Parameter;

/** Resolves Bean metadata in registration order. A resolver shared by multiple threads must be thread-safe. */
public interface BeanMetadataResolver {
    /** Select the name of a class, method or parameter before creating its declaration. */
    String resolveName(AnnotatedElement source, String name);

    /** Configure a property's external name, access and Java type before discovery finishes. */
    void resolveAccess(BeanProperty property);

    /** Enrich a type at its class, field, parameter, return method or nested type use. */
    void resolveType(AnnotatedElement source, Type target);

    /** Enrich a Bean structure once its properties have been declared. */
    void resolveStructure(Class<?> source, Structure target);

    /** Configure a property, including its description, default, required flag and constraints. */
    void resolveProperty(BeanProperty source, Property target);

    /** Enrich a method after resolving its arguments and return type. */
    void resolveFunction(Method source, Function target);

    /** Enrich a function parameter at its declaration. */
    void resolveParameter(java.lang.reflect.Parameter source, Parameter target);

    /** Return the current element or replace its name and wire value. */
    EnumElement resolveEnum(Field source, EnumElement target);
}
