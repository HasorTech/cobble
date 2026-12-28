/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse.bean;
import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.*;
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.function.Property;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.AbstractTraverser;
import net.hasor.cobble.schema.traverse.DataKind;

/** Reads one level of a live Java object graph at a time. */
public final class BeanTraverser extends AbstractTraverser {
    private final boolean fieldsOnly;

    private BeanTraverser(Schema document, boolean fieldsOnly) {
        super(document);
        this.fieldsOnly = fieldsOnly;
    }

    private BeanTraverser(Type type, boolean fieldsOnly) {
        super(type);
        this.fieldsOnly = fieldsOnly;
    }

    public static BeanTraverser of(Schema document) {
        return of(document, false);
    }

    public static BeanTraverser of(Schema document, boolean fieldsOnly) {
        return new BeanTraverser(document, fieldsOnly);
    }

    public static BeanTraverser of(Type type) {
        return of(type, false);
    }

    public static BeanTraverser of(Type type, boolean fieldsOnly) {
        return new BeanTraverser(type, fieldsOnly);
    }

    @Override
    protected Object read(Object value) {
        while (value instanceof Optional<?> optional) {
            value = optional.orElse(null);
        }
        if (value instanceof Enum<?> item) {
            return item.name();
        }
        if (value instanceof Date date) {
            return date.toInstant().toString();
        }
        if (value instanceof ZonedDateTime zoned) {
            return zoned.toOffsetDateTime().toString();
        }
        if (value instanceof byte[] bytes) {
            return Base64.getEncoder().encodeToString(bytes);
        }
        if (value instanceof Character || value instanceof CharSequence || value instanceof TemporalAccessor || value instanceof UUID) {
            return value.toString();
        }
        return super.read(value);
    }

    @Override
    protected DataKind kind(Object value) {
        if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean) {
            return super.kind(value);
        }
        return value instanceof Collection || value.getClass().isArray() ? DataKind.ARRAY : DataKind.OBJECT;
    }

    @Override
    protected Iterable<? extends Map.Entry<?, ?>> properties(Object value) {
        if (value instanceof Map<?, ?> map) {
            return map.entrySet();
        }
        Map<String, Property> accessors = new LinkedHashMap<>();
        for (Class<?> owner = value.getClass(); owner != null && owner != Object.class; owner = owner.getSuperclass()) {
            BeanUtils.getDeclaredReadableProperties(owner, fieldsOnly).forEach(accessors::putIfAbsent);
        }
        Iterable<Map.Entry<String, Object>> fields = () -> accessors.entrySet().stream().map(entry -> readMember(value, entry.getKey(), entry.getValue())).filter(Objects::nonNull).iterator();
        return fields;
    }

    private Map.Entry<String, Object> readMember(Object bean, String name, Property property) {
        try {
            Object value = property.getReaderHandler() instanceof Method getter ? getter.invoke(bean) : property.getField().get(bean);
            // A null Java property is absent. Explicit null map entries are retained.
            return value == null ? null : Map.entry(name, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read property " + name + " of " + bean.getClass(), e);
        }
    }

    @Override
    protected String propertyName(Object key) {
        return String.valueOf(key);
    }

    @Override
    protected Iterable<?> items(Object value) {
        if (!value.getClass().isArray()) {
            return super.items(value);
        }
        return new AbstractList<Object>() {
            @Override
            public Object get(int index) {
                return Array.get(value, index);
            }

            @Override
            public int size() {
                return Array.getLength(value);
            }
        };
    }
}
