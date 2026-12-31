/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.reflect.*;
import java.util.List;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.MapType;

/** Matches annotated container arguments to their corresponding types in the model. */
final class BeanTypeUses {
    @FunctionalInterface
    interface Consumer {
        void accept(Type nested, AnnotatedType firstUse, AnnotatedType secondUse);
    }

    private BeanTypeUses() {
    }

    private static AnnotatedType typeOf(AnnotatedElement source) {
        if (source instanceof Field field) {
            return field.getAnnotatedType();
        } else if (source instanceof Method method) {
            return method.getAnnotatedReturnType();
        } else if (source instanceof java.lang.reflect.Parameter parameter) {
            return parameter.getAnnotatedType();
        }
        return source instanceof AnnotatedType type ? type : null;
    }

    /** Visits nested uses only. Either declaration may be absent. */
    static void visit(Type target, AnnotatedElement firstSource, AnnotatedElement secondSource, Consumer consumer) {
        if (!(target instanceof ArrayType || target instanceof MapType || target instanceof AnyType)) {
            return;
        }
        AnnotatedType first = typeOf(firstSource);
        AnnotatedType second = typeOf(secondSource);
        if (target instanceof ArrayType array) {
            nested(array.getElementType(), argument(first, 0), argument(second, 0), consumer);
        } else if (target instanceof MapType map) {
            nested(map.getKeyType(), argument(first, 0), argument(second, 0), consumer);
            nested(map.getValueType(), argument(first, 1), argument(second, 1), consumer);
        } else {
            // Optional<T> is a choice between T and null.
            for (Constraint choice : target.getConstraints("anyOf")) {
                if (choice.getValue() instanceof List<?> types && !types.isEmpty() && types.get(0) instanceof Type value) {
                    nested(value, argument(first, 0), argument(second, 0), consumer);
                }
            }
        }
    }

    private static void nested(Type target, AnnotatedType first, AnnotatedType second, Consumer consumer) {
        if (first != null || second != null) {
            consumer.accept(target, first, second);
            visit(target, first, second, consumer);
        }
    }

    private static AnnotatedType argument(AnnotatedType source, int index) {
        if (source instanceof AnnotatedArrayType array && index == 0) {
            return array.getAnnotatedGenericComponentType();
        }
        if (source instanceof AnnotatedParameterizedType parameterized) {
            AnnotatedType[] arguments = parameterized.getAnnotatedActualTypeArguments();
            return index < arguments.length ? arguments[index] : null;
        }
        return null;
    }
}
