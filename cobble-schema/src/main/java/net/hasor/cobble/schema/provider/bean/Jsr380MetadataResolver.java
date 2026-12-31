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

/** Projects javax and Jakarta Bean Validation constraints onto each declaration and its container elements. */
final class Jsr380MetadataResolver implements BeanMetadataResolver {
    @Override
    public String resolveName(AnnotatedElement source, String name) {
        return name;
    }

    @Override
    public void resolveAccess(BeanProperty property) {
    }

    @Override
    public void resolveType(AnnotatedElement source, Type target) {
        resolve(target, source, null);
    }

    @Override
    public void resolveStructure(Class<?> source, Structure target) {
    }

    @Override
    public void resolveProperty(BeanProperty source, Property target) {
        if (resolve(target.getType(), source.getField(), source.getGetter())) {
            target.setRequired(true);
        }
    }

    @Override
    public void resolveFunction(Method source, Function target) {
    }

    @Override
    public void resolveParameter(java.lang.reflect.Parameter source, Parameter target) {
        // resolveType already processed this parameter.
    }

    @Override
    public EnumElement resolveEnum(Field source, EnumElement target) {
        return target;
    }

    // A field and its getter constrain the same value, including each nested type argument.
    private boolean resolve(Type target, AnnotatedElement first, AnnotatedElement second) {
        boolean required = new ConstraintVocabulary(target).apply(first, second);
        BeanTypeUses.visit(target, first, second, (nested, left, right) -> new ConstraintVocabulary(nested).apply(left, right));
        return required;
    }
}
