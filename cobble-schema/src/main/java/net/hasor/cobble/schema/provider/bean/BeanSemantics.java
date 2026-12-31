/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.EnumElement;

/** Mapping choices shared by Bean modeling, traversal and assignment. */
public final class BeanSemantics {
    public enum AccessorPolicy {
        GETTER_FIRST,
        FIELDS_ONLY
    }

    /** Immutable mapping configuration. Each configuration owns its property and enum mappings. */
    public static final class Options {
        private static final Options                    DEFAULTS = new Options(AccessorPolicy.GETTER_FIRST, false);
        private final        AccessorPolicy             policy;
        private final        boolean                    deriveRanges;
        private final        boolean                    mapValidationAnnotations;
        private final        List<BeanMetadataResolver> custom;
        final                List<BeanMetadataResolver> resolvers;

        private final ClassValue<Map<String, BeanProperty>> mappings = new ClassValue<>() {
            @Override
            protected Map<String, BeanProperty> computeValue(Class<?> type) {
                Map<String, BeanProperty> result = new LinkedHashMap<>();
                for (BeanProperty property : BeanProperty.discover(type, fieldsOnly(), resolvers)) {
                    result.put(property.getName(), property);
                }
                return Collections.unmodifiableMap(result);
            }
        };
        private final ClassValue<EnumMapping>               enums    = new ClassValue<>() {
            @Override
            protected EnumMapping computeValue(Class<?> type) {
                return new EnumMapping(type, resolvers);
            }
        };

        public Options(AccessorPolicy policy, boolean deriveRanges) {
            this(policy, deriveRanges, true);
        }

        public Options(AccessorPolicy policy, boolean deriveRanges, boolean mapValidationAnnotations) {
            this(policy, deriveRanges, mapValidationAnnotations, List.of());
        }

        private Options(AccessorPolicy policy, boolean deriveRanges, boolean validation, List<BeanMetadataResolver> custom) {
            this.policy = Objects.requireNonNull(policy, "policy");
            this.deriveRanges = deriveRanges;
            this.mapValidationAnnotations = validation;
            this.custom = List.copyOf(custom);
            var all = new ArrayList<BeanMetadataResolver>();
            if (validation) {
                all.add(new Jsr380MetadataResolver());
            }
            all.addAll(custom);
            this.resolvers = List.copyOf(all);
        }

        public static Options defaults() {
            return DEFAULTS;
        }

        public AccessorPolicy policy() {
            return policy;
        }

        public boolean fieldsOnly() {
            return policy == AccessorPolicy.FIELDS_ONLY;
        }

        public boolean deriveRanges() {
            return deriveRanges;
        }

        public boolean mapValidationAnnotations() {
            return mapValidationAnnotations;
        }

        /** Keep application metadata when an external Bean Validation engine handles validation. */
        public Options withoutValidationAnnotations() {
            return new Options(policy, deriveRanges, false, custom);
        }

        /** Append a resolver, leaving the original options unchanged. */
        public Options addResolver(BeanMetadataResolver resolver) {
            var next = new ArrayList<>(custom);
            next.add(Objects.requireNonNull(resolver, "resolver"));
            return new Options(policy, deriveRanges, mapValidationAnnotations, next);
        }

        /** All visible read and write mappings keyed by external property name. */
        public Map<String, BeanProperty> properties(Class<?> beanType) {
            return mappings.get(beanType);
        }

        /** The scalar that represents a Java enum constant in data. */
        public Object enumValue(Enum<?> value) {
            return enums.get(value.getDeclaringClass()).elements.get(value).getValue();
        }

        /** Look up a Java constant by its external value, including numeric values read from JSON. */
        public Enum<?> enumConstant(Class<?> type, Object value) {
            Enum<?> result = enums.get(type).constants.get(EnumMapping.key(value));
            if (result == null) {
                throw new IllegalArgumentException("Unknown value for " + type.getName() + ": " + value);
            }
            return result;
        }

        Collection<EnumElement> elements(Class<?> type) {
            return enums.get(type).elements.values();
        }

        String name(AnnotatedElement source, String name) {
            for (var resolver : resolvers) {
                name = resolver.resolveName(source, name);
                if (name == null || name.isBlank()) {
                    throw new IllegalArgumentException("Missing name for " + source);
                }
            }
            return name;
        }

        void nested(Type target, AnnotatedElement first, AnnotatedElement second) {
            if (!custom.isEmpty()) {
                BeanTypeUses.visit(target, first, second, (child, left, right) -> {
                    for (var resolver : custom) {
                        if (left != null) {
                            resolver.resolveType(left, child);
                        }
                        if (right != null) {
                            resolver.resolveType(right, child);
                        }
                    }
                });
            }
        }
    }

    private static final class EnumMapping {
        final Map<Enum<?>, EnumElement> elements  = new LinkedHashMap<>();
        final Map<Object, Enum<?>>      constants = new HashMap<>();

        EnumMapping(Class<?> type, List<BeanMetadataResolver> resolvers) {
            if (!type.isEnum()) {
                throw new IllegalArgumentException("Expected an enum: " + type.getName());
            }
            Set<String> names = new HashSet<>();
            for (Object item : type.getEnumConstants()) {
                Enum<?> constant = (Enum<?>) item;
                Field field;
                try {
                    field = type.getDeclaredField(constant.name());
                } catch (NoSuchFieldException e) {
                    throw new IllegalStateException(e);
                }
                EnumElement element = new EnumElement(constant.name(), constant.name());
                for (var resolver : resolvers) {
                    element = Objects.requireNonNull(resolver.resolveEnum(field, element), "enum element");
                }
                Object value = element.getValue();
                if (!(value instanceof String || value instanceof Number || value instanceof Boolean)) {
                    throw new IllegalArgumentException("Expected a scalar enum value for " + field);
                }
                if (!names.add(element.getName()) || constants.putIfAbsent(key(value), constant) != null) {
                    throw new IllegalArgumentException("Duplicate enum name or value for " + field);
                }
                elements.put(constant, element);
            }
        }

        static Object key(Object value) {
            return value instanceof Number n ? new BigDecimal(n.toString()).stripTrailingZeros() : value;
        }
    }

    private BeanSemantics() {
    }
}
