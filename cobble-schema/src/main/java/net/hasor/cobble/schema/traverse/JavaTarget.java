/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.function.Function;
import net.hasor.cobble.ClassUtils;
import net.hasor.cobble.reflect.resolvable.ResolvableType;
import net.hasor.cobble.schema.provider.bean.BeanProperty;
import net.hasor.cobble.schema.provider.bean.BeanSemantics;
import net.hasor.cobble.schema.struct.types.BasicType;

/**
 * Maps the retained values to a Java type. Targets are immutable. A binding applies
 * to the current bean, including each occurrence inside a list, map or array.
 */
public final class JavaTarget<T> implements DataTarget<T> {
    private static final Map<Class<?>, Function<String, ?>> TEXT_READERS = Map.ofEntries(Map.entry(byte[].class, Base64.getDecoder()::decode), Map.entry(UUID.class, UUID::fromString), Map.entry(LocalDate.class, LocalDate::parse), Map.entry(LocalTime.class, LocalTime::parse), Map.entry(LocalDateTime.class, LocalDateTime::parse), Map.entry(OffsetDateTime.class, OffsetDateTime::parse), Map.entry(OffsetTime.class, OffsetTime::parse), Map.entry(ZonedDateTime.class, ZonedDateTime::parse), Map.entry(Instant.class, Instant::parse), Map.entry(Date.class, value -> Date.from(Instant.parse(value))));

    private final ResolvableType        type;
    private final Map<String, String>   bindings;
    private final BeanSemantics.Options options;

    public JavaTarget(Class<T> javaType) {
        this(javaType, BeanSemantics.Options.defaults());
    }

    /** Apply the same metadata to all beans and enums in the target graph. */
    public JavaTarget(Class<T> javaType, BeanSemantics.Options options) {
        this(ResolvableType.forClass(Objects.requireNonNull(javaType, "javaType")), Map.of(), options);
        if (Collection.class.isAssignableFrom(javaType) || Map.class.isAssignableFrom(javaType)) {
            throw new IllegalArgumentException("Specify the element target and call list() or map()");
        }
    }

    /** Keep generic bindings such as Query<Long> from a declared method parameter. */
    public static JavaTarget<?> forParameter(Parameter parameter) {
        return forParameter(parameter, BeanSemantics.Options.defaults());
    }

    public static JavaTarget<?> forParameter(Parameter parameter, BeanSemantics.Options options) {
        return new JavaTarget<>(ResolvableType.forType(parameter.getParameterizedType()), Map.of(), options);
    }

    private JavaTarget(ResolvableType type, Map<String, String> bindings, BeanSemantics.Options options) {
        this.type = type;
        this.bindings = bindings;
        this.options = Objects.requireNonNull(options, "options");
    }

    /** Map one source field to a writable Java property. */
    public JavaTarget<T> bind(String sourceName, String propertyName) {
        Objects.requireNonNull(sourceName, "sourceName");
        if (propertyName.isBlank()) {
            throw new IllegalArgumentException("Expected a property name");
        }
        Map<String, String> copy = new LinkedHashMap<>(bindings);
        copy.put(sourceName, propertyName);
        return new JavaTarget<>(type, Map.copyOf(copy), options);
    }

    /** Apply this target to each element in input order. */
    public JavaTarget<List<T>> list() {
        return new JavaTarget<>(ResolvableType.forClassWithGenerics(List.class, type), bindings, options);
    }

    /** Keep the keys and apply this target to each value in input order. */
    public JavaTarget<Map<String, T>> map() {
        return new JavaTarget<>(ResolvableType.forClassWithGenerics(Map.class, ResolvableType.forClass(String.class), type), bindings, options);
    }

    @Override
    @SuppressWarnings("unchecked")
    public T convert(DataTree tree) {
        return (T) read(tree.root(), new SchemaCursor(tree.type()), type, bindings, "");
    }

    private Object read(Object value, SchemaCursor model, ResolvableType target, Map<String, String> names, String path) {
        Class<?> raw = target.resolve();
        if (raw == null) {
            throw new DataMappingException(path, Object.class, "Unresolved Java type " + target);
        }
        if (value == null) {
            if (raw.isPrimitive()) {
                throw new DataMappingException(path, raw, "Cannot assign null to a primitive");
            }
            return null;
        }
        if (raw == Object.class) {
            return value;
        }
        try {
            if (value instanceof List<?> items) {
                return sequence(items, model, target, names, path);
            }
            if (value instanceof Map<?, ?> fields) {
                if (Map.class.isAssignableFrom(raw)) {
                    return dictionary(fields, model, target, names, path);
                }
                if (raw.isArray() || raw.isPrimitive() || raw.isEnum() || raw == String.class || TEXT_READERS.containsKey(raw) || Collection.class.isAssignableFrom(raw)) {
                    throw new DataMappingException(path, raw, "Expected a bean or map target for an object");
                }
                return bean(fields, model, target, names, path);
            }
            return scalar(value, model, raw, path);
        } catch (DataMappingException e) {
            throw e;
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new DataMappingException(path, raw, "Conversion failed: " + e.getMessage(), e);
        }
    }

    private Object sequence(List<?> items, SchemaCursor model, ResolvableType target, Map<String, String> names, String path) {
        Class<?> raw = target.resolve();
        if (raw.isArray()) {
            Object array = Array.newInstance(raw.getComponentType(), items.size());
            ResolvableType component = target.getComponentType();
            for (int i = 0; i < items.size(); i++) {
                Array.set(array, i, read(items.get(i), model.child(i), component, names, path + "/" + i));
            }
            return array;
        }
        Collection<Object> result;
        if (raw.isAssignableFrom(ArrayList.class)) {
            result = new ArrayList<>(items.size());
        } else if (raw.isAssignableFrom(LinkedHashSet.class)) {
            result = new LinkedHashSet<>();
        } else {
            throw new DataMappingException(path, raw, "Expected a collection or array target for a list");
        }
        ResolvableType element = target.asCollection().getGeneric(0);
        if (element.resolve() == null) {
            throw new DataMappingException(path, raw, "Missing collection element type");
        }
        for (int i = 0; i < items.size(); i++) {
            result.add(read(items.get(i), model.child(i), element, names, path + "/" + i));
        }
        return result;
    }

    private Map<String, Object> dictionary(Map<?, ?> fields, SchemaCursor model, ResolvableType target, Map<String, String> names, String path) {
        ResolvableType map = target.asMap();
        if (!target.resolve().isAssignableFrom(LinkedHashMap.class) || map.getGeneric(0).resolve() != String.class || map.getGeneric(1).resolve() == null) {
            throw new DataMappingException(path, target.resolve(), "Expected a map with string keys and a declared value type");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        for (var entry : fields.entrySet()) {
            String key = (String) entry.getKey();
            result.put(key, read(entry.getValue(), model.child(key), map.getGeneric(1), names, child(path, key)));
        }
        return result;
    }

    private Object bean(Map<?, ?> fields, SchemaCursor model, ResolvableType target, Map<String, String> names, String path) throws ReflectiveOperationException {
        Class<?> raw = target.resolve();
        Constructor<?> constructor = raw.getDeclaredConstructor();
        constructor.trySetAccessible();
        Object bean = constructor.newInstance();
        Map<String, BeanProperty> properties = options.properties(raw);
        Set<String> assigned = new HashSet<>();
        for (var entry : fields.entrySet()) {
            String key = (String) entry.getKey();
            String name = names.getOrDefault(key, key);
            String location = child(path, key);
            BeanProperty property = names.containsKey(key) ? properties.values().stream().filter(p -> name.equals(p.getJavaName())).findFirst().orElse(null) : properties.get(key);
            if (property == null || !property.isWritable()) {
                throw new DataMappingException(location, raw, "Property is not writable: " + name);
            }
            if (!assigned.add(property.getJavaName())) {
                throw new DataMappingException(location, raw, "Multiple fields map to property " + name);
            }
            ResolvableType destination = writeType(property, target, location);
            Object value = read(entry.getValue(), model.child(key), destination, Map.of(), location);
            try {
                Method setter = property.getSetter();
                if (setter != null) {
                    setter.invoke(bean, value);
                } else {
                    property.getField().set(bean, value);
                }
            } catch (ReflectiveOperationException | IllegalArgumentException e) {
                throw new DataMappingException(location, raw, "Cannot write property " + name, e);
            }
        }
        return bean;
    }

    private ResolvableType writeType(BeanProperty property, ResolvableType target, String location) {
        Method setter = property.getSetter();
        ResolvableType declared = setter == null ? ResolvableType.forField(property.getField(), target) : ResolvableType.forType(setter.getGenericParameterTypes()[0], target.as(setter.getDeclaringClass()));
        if (!property.isTypeOverridden()) {
            return declared;
        }
        ResolvableType mapped = ResolvableType.forType(property.getType(), target.as(property.getOwner()));
        if (!declared.isAssignableFrom(mapped)) {
            throw new DataMappingException(location, target.resolve(), "Cannot assign " + mapped + " to " + declared);
        }
        return mapped;
    }

    private String child(String path, String key) {
        return path + "/" + key.replace("~", "~0").replace("/", "~1");
    }

    private Object scalar(Object value, SchemaCursor model, Class<?> raw, String path) {
        Class<?> boxed = ClassUtils.primitiveToWrapper(raw);
        if (boxed == Number.class && value instanceof BigDecimal number && model.type() instanceof BasicType basic && basic.getPrimitive() == BasicType.INTEGER) {
            return number.toBigIntegerExact();
        }
        if (boxed.isInstance(value)) {
            return value;
        }
        if (boxed.isEnum()) {
            return options.enumConstant(boxed, value);
        }
        if (value instanceof BigDecimal number) {
            if (boxed == Integer.class) {
                return number.intValueExact();
            } else if (boxed == Long.class) {
                return number.longValueExact();
            } else if (boxed == Short.class) {
                return number.shortValueExact();
            } else if (boxed == Byte.class) {
                return number.byteValueExact();
            } else if (boxed == BigInteger.class) {
                return number.toBigIntegerExact();
            } else if (boxed == Double.class) {
                double result = number.doubleValue();
                if (!Double.isFinite(result) || result == 0 && number.signum() != 0) {
                    throw new DataMappingException(path, raw, "Number out of range");
                }
                return result;
            } else if (boxed == Float.class) {
                float result = number.floatValue();
                if (!Float.isFinite(result) || result == 0 && number.signum() != 0) {
                    throw new DataMappingException(path, raw, "Number out of range");
                }
                return result;
            }
        }
        if (value instanceof String text) {
            if (boxed == Character.class && text.length() == 1) {
                return text.charAt(0);
            }
            Function<String, ?> reader = TEXT_READERS.get(boxed);
            if (reader != null) {
                return reader.apply(text);
            }
        }
        throw new DataMappingException(path, raw, "Incompatible " + value.getClass().getSimpleName() + " value");
    }
}
