/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.function.Function;
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.ClassUtils;
import net.hasor.cobble.reflect.resolvable.ResolvableType;
import net.hasor.cobble.schema.struct.types.BasicType;

/**
 * Maps the retained values to a Java type. Targets are immutable. A binding applies
 * to the current bean, including each occurrence inside a list, map or array.
 */
public final class JavaTarget<T> implements DataTarget<T> {
    private static final Map<Class<?>, Function<String, ?>> TEXT_READERS = Map.ofEntries(Map.entry(byte[].class, Base64.getDecoder()::decode), Map.entry(UUID.class, UUID::fromString), Map.entry(LocalDate.class, LocalDate::parse), Map.entry(LocalTime.class, LocalTime::parse), Map.entry(LocalDateTime.class, LocalDateTime::parse), Map.entry(OffsetDateTime.class, OffsetDateTime::parse), Map.entry(OffsetTime.class, OffsetTime::parse), Map.entry(ZonedDateTime.class, ZonedDateTime::parse), Map.entry(Instant.class, Instant::parse), Map.entry(Date.class, value -> Date.from(Instant.parse(value))));

    private final ResolvableType      type;
    private final Map<String, String> bindings;

    public JavaTarget(Class<T> javaType) {
        this(ResolvableType.forClass(Objects.requireNonNull(javaType, "javaType")), Map.of());
        if (Collection.class.isAssignableFrom(javaType) || Map.class.isAssignableFrom(javaType)) {
            throw new IllegalArgumentException("Specify the element target and call list() or map()");
        }
    }

    private JavaTarget(ResolvableType type, Map<String, String> bindings) {
        this.type = type;
        this.bindings = bindings;
    }

    /** Map one source field to a writable Java property. */
    public JavaTarget<T> bind(String sourceName, String propertyName) {
        Objects.requireNonNull(sourceName, "sourceName");
        if (propertyName.isBlank()) {
            throw new IllegalArgumentException("Expected a property name");
        }
        Map<String, String> copy = new LinkedHashMap<>(bindings);
        copy.put(sourceName, propertyName);
        return new JavaTarget<>(type, Map.copyOf(copy));
    }

    /** Apply this target to each element in input order. */
    public JavaTarget<List<T>> list() {
        return new JavaTarget<>(ResolvableType.forClassWithGenerics(List.class, type), bindings);
    }

    /** Keep the keys and apply this target to each value in input order. */
    public JavaTarget<Map<String, T>> map() {
        return new JavaTarget<>(ResolvableType.forClassWithGenerics(Map.class, ResolvableType.forClass(String.class), type), bindings);
    }

    @Override
    @SuppressWarnings("unchecked")
    public T convert(DataTree tree) {
        // Only the typed constructor, list() and map() can construct the root binding.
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
        Object bean = raw.getDeclaredConstructor().newInstance();
        Set<Member> assigned = new HashSet<>();
        for (var entry : fields.entrySet()) {
            String key = (String) entry.getKey();
            String name = names.getOrDefault(key, key);
            String location = child(path, key);
            Member member = BeanUtils.getWriteMethod(raw, name);
            try {
                if (member == null) {
                    member = raw.getField(name);
                }
                if (Modifier.isStatic(member.getModifiers()) || member instanceof Field && Modifier.isFinal(member.getModifiers())) {
                    throw new DataMappingException(location, raw, "Property is not writable: " + name);
                }
                if (!assigned.add(member)) {
                    throw new DataMappingException(location, raw, "Multiple fields map to property " + name);
                }
                if (member instanceof Method setter) {
                    ResolvableType owner = target.as(setter.getDeclaringClass());
                    ResolvableType parameter = ResolvableType.forType(setter.getGenericParameterTypes()[0], owner);
                    setter.invoke(bean, read(entry.getValue(), model.child(key), parameter, Map.of(), location));
                } else {
                    Field field = (Field) member;
                    ResolvableType fieldType = ResolvableType.forField(field, target);
                    field.set(bean, read(entry.getValue(), model.child(key), fieldType, Map.of(), location));
                }
            } catch (ReflectiveOperationException e) {
                throw new DataMappingException(location, raw, "Cannot write property " + name, e);
            }
        }
        return bean;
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
            if (boxed.isEnum()) {
                for (Object item : boxed.getEnumConstants()) {
                    if (((Enum<?>) item).name().equals(text)) {
                        return item;
                    }
                }
            }
        }
        throw new DataMappingException(path, raw, "Incompatible " + value.getClass().getSimpleName() + " value");
    }
}
