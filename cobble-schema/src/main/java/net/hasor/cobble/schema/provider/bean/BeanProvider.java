/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.Type;
import net.hasor.cobble.schema.struct.Function;
import net.hasor.cobble.schema.struct.types.FunctionType;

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
        return of(type, BeanSemantics.Options.defaults());
    }

    public static net.hasor.cobble.schema.struct.Type of(Type type, BeanSemantics.Options options) {
        return new BeanCompiler(options).compile(type, null);
    }

    /** Compile a parameter: the declared type plus the member's constraint annotations. */
    public static net.hasor.cobble.schema.struct.Type of(Parameter parameter) {
        return of(parameter, BeanSemantics.Options.defaults());
    }

    public static net.hasor.cobble.schema.struct.Type of(Parameter parameter, BeanSemantics.Options options) {
        return new BeanCompiler(options).compile(parameter.getParameterizedType(), parameter);
    }

    /** Compile the generic return type and its constraints. The method's description belongs to the operation. */
    public static net.hasor.cobble.schema.struct.Type ofReturnType(Method method) {
        return ofReturnType(method, BeanSemantics.Options.defaults());
    }

    public static net.hasor.cobble.schema.struct.Type ofReturnType(Method method, BeanSemantics.Options options) {
        return new BeanCompiler(options).compile(method.getGenericReturnType(), method);
    }

    /** Describe an operation, including its name, result and ordered parameters. */
    public static Function ofMethod(Method method) {
        return ofMethod(method, BeanSemantics.Options.defaults());
    }

    public static Function ofMethod(Method method, BeanSemantics.Options options) {
        FunctionType signature = new FunctionType(ofReturnType(method, options));
        Function function = new Function(options.name(method, method.getName()), signature);
        signature.setVariableArguments(method.isVarArgs());
        for (Parameter source : method.getParameters()) {
            var parameter = new net.hasor.cobble.schema.struct.types.Parameter(options.name(source, source.getName()), of(source, options));
            signature.addParameter(parameter);
            options.resolvers.forEach(resolver -> resolver.resolveParameter(source, parameter));
        }
        options.resolvers.forEach(resolver -> resolver.resolveFunction(method, function));
        return function;
    }

    /** Compile a field: the declared type plus the member's constraint annotations. */
    public static net.hasor.cobble.schema.struct.Type of(Field field) {
        return of(field, BeanSemantics.Options.defaults());
    }

    public static net.hasor.cobble.schema.struct.Type of(Field field, BeanSemantics.Options options) {
        return new BeanCompiler(options).compile(field.getGenericType(), field);
    }
}
