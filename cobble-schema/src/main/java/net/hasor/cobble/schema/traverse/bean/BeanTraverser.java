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
import net.hasor.cobble.schema.provider.bean.BeanProperty;
import net.hasor.cobble.schema.provider.bean.BeanSemantics;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.AbstractTraverser;
import net.hasor.cobble.schema.traverse.DataKind;

/** Reads one level of a live Java object graph at a time. */
public final class BeanTraverser extends AbstractTraverser {
    private final BeanSemantics.Options options;

    private BeanTraverser(Schema document, BeanSemantics.Options options) {
        super(document);
        this.options = Objects.requireNonNull(options, "options");
    }

    private BeanTraverser(Type type, BeanSemantics.Options options) {
        super(type);
        this.options = Objects.requireNonNull(options, "options");
    }

    public static BeanTraverser of(Schema document) {
        return of(document, false);
    }

    public static BeanTraverser of(Schema document, boolean fieldsOnly) {
        return of(document, accessors(fieldsOnly));
    }

    public static BeanTraverser of(Schema document, BeanSemantics.Options options) {
        return new BeanTraverser(document, options);
    }

    public static BeanTraverser of(Type type) {
        return of(type, false);
    }

    public static BeanTraverser of(Type type, boolean fieldsOnly) {
        return of(type, accessors(fieldsOnly));
    }

    public static BeanTraverser of(Type type, BeanSemantics.Options options) {
        return new BeanTraverser(type, options);
    }

    private static BeanSemantics.Options accessors(boolean fieldsOnly) {
        return fieldsOnly ? new BeanSemantics.Options(BeanSemantics.AccessorPolicy.FIELDS_ONLY, false) : BeanSemantics.Options.defaults();
    }

    @Override
    protected Object read(Object value) {
        while (value instanceof Optional<?> optional) {
            value = optional.orElse(null);
        }
        if (value instanceof Enum<?> item) {
            return super.read(options.enumValue(item));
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
        Collection<BeanProperty> accessors = options.properties(value.getClass()).values();
        Iterable<Map.Entry<String, Object>> fields = () -> accessors.stream().filter(BeanProperty::isReadable).map(property -> readMember(value, property)).filter(Objects::nonNull).iterator();
        return fields;
    }

    private Map.Entry<String, Object> readMember(Object bean, BeanProperty property) {
        try {
            Method getter = property.getGetter();
            Object value = getter != null ? getter.invoke(bean) : property.getField().get(bean);
            // A null Java property is absent. Explicit null map entries are retained.
            return value == null ? null : Map.entry(property.getName(), value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read property " + property.getJavaName() + " of " + bean.getClass(), e);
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
