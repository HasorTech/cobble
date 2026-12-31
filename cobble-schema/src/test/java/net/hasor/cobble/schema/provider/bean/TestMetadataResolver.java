/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.hasor.cobble.schema.struct.Function;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.EnumElement;
import net.hasor.cobble.schema.struct.types.Parameter;

/** Application annotations have meaning only when their resolver is registered. */
public class TestMetadataResolver implements BeanMetadataResolver {
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ ElementType.FIELD, ElementType.METHOD, ElementType.RECORD_COMPONENT })
    public @interface SchemaIgnore {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ ElementType.TYPE, ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT })
    public @interface Description {
        String value();
    }

    public static BeanSemantics.Options options() {
        return BeanSemantics.Options.defaults().addResolver(new TestMetadataResolver());
    }

    @Override
    public String resolveName(AnnotatedElement source, String name) {
        return name;
    }

    @Override
    public void resolveAccess(BeanProperty property) {
        if (property.hasAnnotation(SchemaIgnore.class)) {
            property.setAccess(BeanProperty.Access.IGNORE);
        }
    }

    @Override
    public void resolveType(AnnotatedElement source, Type target) {
        // A method's description belongs to the function, not its return value.
        if (!(source instanceof Method) && source.isAnnotationPresent(Description.class)) {
            target.setDescription(source.getAnnotation(Description.class).value());
        }
    }

    @Override
    public void resolveStructure(Class<?> source, Structure target) {
        if (source.isAnnotationPresent(Description.class)) {
            target.setDescription(source.getAnnotation(Description.class).value());
        }
    }

    @Override
    public void resolveProperty(BeanProperty source, Property target) {
        for (AnnotatedElement member : new AnnotatedElement[] { source.getField(), source.getComponent(), source.getGetter() }) {
            if (member != null && member.isAnnotationPresent(Description.class)) {
                target.setDescription(member.getAnnotation(Description.class).value());
            }
        }
    }

    @Override
    public void resolveFunction(Method source, Function target) {
        if (source.isAnnotationPresent(Description.class)) {
            target.setDescription(source.getAnnotation(Description.class).value());
        }
    }

    @Override
    public void resolveParameter(java.lang.reflect.Parameter source, Parameter target) {
        if (source.isAnnotationPresent(Description.class)) {
            target.setDescription(source.getAnnotation(Description.class).value());
        }
    }

    @Override
    public EnumElement resolveEnum(Field source, EnumElement target) {
        if (source.isAnnotationPresent(Description.class)) {
            target.setDescription(source.getAnnotation(Description.class).value());
        }
        return target;
    }
}
