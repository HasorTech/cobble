/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.reflect.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.temporal.TemporalAccessor;
import java.util.*;
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.function.Property;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;

/** Describes Java types using the same member discovery as Bean data traversal. */
public final class BeanSemantics {
    /** Property comes from a record component or getter when available, else from a visible field. */
    public enum AccessorPolicy {
        GETTER_FIRST,
        FIELDS_ONLY
    }

    /** Disable mapValidationAnnotations when a Bean Validation provider owns annotation processing. */
    public record Options(AccessorPolicy policy, boolean deriveRanges, boolean mapValidationAnnotations) {
        public Options(AccessorPolicy policy, boolean deriveRanges) {
            this(policy, deriveRanges, true);
        }

        public Options withoutValidationAnnotations() {
            return new Options(policy, deriveRanges, false);
        }

        public boolean fieldsOnly() {
            return policy == AccessorPolicy.FIELDS_ONLY;
        }

        public static Options defaults() {
            return new Options(AccessorPolicy.GETTER_FIRST, false);
        }
    }

    private BeanSemantics() {
    }

    // ---------- description side ----------
    static net.hasor.cobble.schema.struct.Type describe(Type type, Options options) {
        return describe(type, options, null);
    }

    static net.hasor.cobble.schema.struct.Type describe(Type type, Options options, AnnotatedElement member) {
        var builder = new Compiler(options);
        var root = builder.describe(type, Map.of(), 0);
        // Inline a non-recursive root so its properties are directly available to API tooling.
        if (root.get("$ref") instanceof String ref) {
            String name = ref.substring("#/$defs/".length());
            if (!builder.repeated.contains(name)) {
                root = builder.definitions.remove(name);
            }
        }
        if (!builder.definitions.isEmpty()) {
            root.put("$defs", builder.definitions);
        }
        if (member != null && options.mapValidationAnnotations()) {
            Compiler.applyAll(root, member, new ArrayList<>(), "");
        }
        return JsonSchemaProvider.read(root).getRootType();
    }

    private static final class Compiler {
        private final Options                          options;
        private final Map<String, Map<String, Object>> definitions = new LinkedHashMap<>();
        private final Set<String>                      repeated    = new HashSet<>();
        private final Map<String, String>              names       = new HashMap<>();

        Compiler(Options options) {
            this.options = options;
        }

        Map<String, Object> describe(Type type, Map<TypeVariable<?>, Type> bindings, int depth) {
            if (depth > 128) {
                throw new IllegalArgumentException("Unbounded generic type " + type);
            }
            if (type instanceof TypeVariable<?> variable) {
                return describe(bindings.getOrDefault(variable, Object.class), bindings, depth + 1);
            }
            if (type instanceof WildcardType wildcard) {
                return describe(wildcard.getUpperBounds()[0], bindings, depth + 1);
            }
            var schema = new LinkedHashMap<String, Object>();
            if (type instanceof GenericArrayType array) {
                schema.put("type", "array");
                schema.put("items", describe(array.getGenericComponentType(), bindings, depth + 1));
                return schema;
            }
            Class<?> raw = raw(type);
            if (raw == Object.class) {
                return schema;
            }
            if (raw == boolean.class || raw == Boolean.class) {
                schema.put("type", "boolean");
            } else if (raw == char.class || raw == Character.class || CharSequence.class.isAssignableFrom(raw) || raw == UUID.class) {
                schema.put("type", "string");
            } else if (raw.isEnum()) {
                schema.put("type", "string");
                schema.put("enum", Arrays.stream(raw.getEnumConstants()).map(item -> ((Enum<?>) item).name()).toList());
            } else if (raw.isPrimitive() || Number.class.isAssignableFrom(raw)) {
                boolean integer = Set.of(byte.class, short.class, int.class, long.class, Byte.class, Short.class, Integer.class, Long.class, BigInteger.class).contains(raw);
                schema.put("type", integer ? "integer" : "number");
                if (options.deriveRanges()) {
                    numericRange(schema, raw);
                }
            } else if (raw == byte[].class) {
                schema.put("type", "string");
                schema.put("contentEncoding", "base64");
            } else if (raw.isArray() || Collection.class.isAssignableFrom(raw)) {
                schema.put("type", "array");
                schema.put("items", describe(raw.isArray() ? raw.getComponentType() : argument(type, 0), bindings, depth + 1));
                if (Set.class.isAssignableFrom(raw)) {
                    schema.put("uniqueItems", true);
                }
            } else if (raw == Optional.class) {
                var inner = describe(argument(type, 0), bindings, depth + 1);
                schema.put("anyOf", List.of(inner, Map.of("type", "null")));
                return schema;
            } else if (Map.class.isAssignableFrom(raw)) {
                schema.put("type", "object");
                schema.put("additionalProperties", describe(argument(type, 1), bindings, depth + 1));
            } else if (TemporalAccessor.class.isAssignableFrom(raw) || Date.class.isAssignableFrom(raw)) {
                schema.put("type", "string");
                schema.put("format", format(raw));
            } else {
                String key = signature(type, bindings);
                String name = names.get(key);
                if (name == null) {
                    name = raw.getSimpleName() + "_" + names.size();
                    names.put(key, name);
                    definitions.put(name, bean(type, bindings, depth + 1));
                } else {
                    repeated.add(name);
                }
                schema.put("$ref", "#/$defs/" + name);
            }
            return schema;
        }

        private Map<String, Object> bean(Type type, Map<TypeVariable<?>, Type> inherited, int depth) {
            var properties = new LinkedHashMap<String, Object>();
            var required = new ArrayList<String>();
            var bindings = new HashMap<>(inherited);
            for (Class<?> owner = raw(type); owner != Object.class; owner = owner.getSuperclass()) {
                if (type instanceof ParameterizedType parameterized) {
                    Type[] arguments = parameterized.getActualTypeArguments();
                    for (int i = 0; i < arguments.length; i++) {
                        Type arg = arguments[i];
                        if (arg instanceof TypeVariable<?> variable) {
                            arg = bindings.getOrDefault(variable, Object.class);
                        }
                        bindings.put(owner.getTypeParameters()[i], arg);
                    }
                }
                for (var member : BeanUtils.getDeclaredReadableProperties(owner, options.fieldsOnly()).entrySet()) {
                    if (properties.containsKey(member.getKey())) {
                        continue;
                    }
                    Property property = member.getValue();
                    Type propertyType = property.getReaderHandler() instanceof Method getter ? getter.getGenericReturnType() : property.getField().getGenericType();
                    var propertySchema = describe(propertyType, bindings, depth);
                    if (options.mapValidationAnnotations()) {
                        constraints(propertySchema, property, required, member.getKey());
                    }
                    properties.put(member.getKey(), propertySchema);
                }
                type = owner.getGenericSuperclass();
                if (type == null) {
                    break;
                }
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("type", "object");
            result.put("properties", properties);
            if (!required.isEmpty()) {
                result.put("required", required.stream().distinct().toList());
            }
            return result;
        }

        private static void constraints(Map<String, Object> schema, Property member, List<String> required, String name) {
            if (member.getField() != null) {
                applyAll(schema, member.getField(), required, name);
            }
            if (member.getReaderHandler() instanceof Method getter) {
                applyAll(schema, getter, required, name);
            }
        }

        private static void applyAll(Map<String, Object> schema, java.lang.reflect.AnnotatedElement element, List<String> required, String name) {
            for (java.lang.annotation.Annotation annotation : element.getAnnotations()) {
                ConstraintVocabulary.apply(schema, annotation, required, name);
            }
            AnnotatedType annotated = element instanceof Field f ? f.getAnnotatedType() : element instanceof Method m ? m.getAnnotatedReturnType() : ((Parameter) element).getAnnotatedType();
            nested(schema, annotated);
        }

        @SuppressWarnings("unchecked")
        private static void nested(Map<String, Object> schema, AnnotatedType annotated) {
            AnnotatedType child;
            String key;
            if (annotated instanceof AnnotatedParameterizedType param) {
                AnnotatedType[] types = param.getAnnotatedActualTypeArguments();
                if (schema.containsKey("additionalProperties")) {
                    key = "additionalProperties";
                    child = types[1];
                } else if (schema.containsKey("items")) {
                    key = "items";
                    child = types[0];
                } else {
                    return;
                }
            } else if (annotated instanceof AnnotatedArrayType array && schema.containsKey("items")) {
                key = "items";
                child = array.getAnnotatedGenericComponentType();
            } else {
                return;
            }
            Map<String, Object> item = (Map<String, Object>) schema.get(key);
            for (var annotation : child.getAnnotations()) {
                ConstraintVocabulary.apply(item, annotation, new ArrayList<>(), "");
            }
            nested(item, child);
        }

        private static void numericRange(Map<String, Object> schema, Class<?> raw) {
            if (raw == byte.class || raw == Byte.class) {
                schema.put("minimum", -128);
                schema.put("maximum", 127);
            } else if (raw == short.class || raw == Short.class) {
                schema.put("minimum", Short.MIN_VALUE);
                schema.put("maximum", Short.MAX_VALUE);
            } else if (raw == int.class || raw == Integer.class) {
                schema.put("minimum", Integer.MIN_VALUE);
                schema.put("maximum", Integer.MAX_VALUE);
            } else if (raw == long.class || raw == Long.class) {
                schema.put("minimum", new BigDecimal(Long.MIN_VALUE));
                schema.put("maximum", new BigDecimal(Long.MAX_VALUE));
            }
        }

        private static String format(Class<?> raw) {
            if (raw == LocalDate.class) {
                return "date";
            }
            if (raw == LocalTime.class || raw == OffsetTime.class) {
                return "time";
            }
            return "date-time";
        }
    }

    private static Type argument(Type type, int index) {
        return type instanceof ParameterizedType p ? p.getActualTypeArguments()[index] : Object.class;
    }

    private static Class<?> raw(Type type) {
        return type instanceof ParameterizedType p ? (Class<?>) p.getRawType() : (Class<?>) type;
    }

    private static String signature(Type type, Map<TypeVariable<?>, Type> bindings) {
        if (type instanceof TypeVariable<?> v) {
            return signature(bindings.getOrDefault(v, Object.class), bindings);
        }
        if (type instanceof ParameterizedType p) {
            var key = new StringJoiner(",", p.getRawType().getTypeName() + "<", ">");
            for (Type argument : p.getActualTypeArguments()) {
                key.add(signature(argument, bindings));
            }
            return key.toString();
        }
        return type.getTypeName();
    }
}
