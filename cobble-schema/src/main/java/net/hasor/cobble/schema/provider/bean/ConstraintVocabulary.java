/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.annotation.Annotation;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Maps Bean annotations to declarations during model construction.
 * Annotation names are resolved without loading a validation implementation.
 */
final class ConstraintVocabulary {
    private ConstraintVocabulary() {
    }

    /**
     * Apply one annotation to a schema node. {@code requiredSink} collects property names
     * for the enclosing {@code required} list. Returns false when the annotation is not
     * part of the vocabulary.
     */
    static boolean apply(Map<String, Object> property, Annotation annotation, List<String> requiredSink, String memberName) {
        String namespace = annotation.annotationType().getPackageName();
        if (!"javax.validation.constraints".equals(namespace) && !"jakarta.validation.constraints".equals(namespace)) {
            return false;
        }
        String name = annotation.annotationType().getSimpleName();
        if ("NotNull".equals(name) || "NotBlank".equals(name) || "NotEmpty".equals(name)) {
            requiredSink.add(memberName);
            if (!property.containsKey("type") && !property.containsKey("$ref")) {
                property.put("not", Map.of("type", "null"));
            }
        }
        String unit = "object".equals(property.get("type")) ? "Properties" : "array".equals(property.get("type")) ? "Items" : "Length";
        switch (name) {
            case "Null":
                property.remove("$ref");
                property.put("type", "null");
                return true;
            case "NotNull":
                return true;
            case "NotBlank":
                property.put("notBlank", Boolean.TRUE);
                return true;
            case "NotEmpty":
                lower(property, "min" + unit, 1);
                return true;
            case "Size":
                int min = invoke(annotation, "min", Integer.class, 0);
                int max = invoke(annotation, "max", Integer.class, Integer.MAX_VALUE);
                if (min > 0) {
                    lower(property, "min" + unit, min);
                }
                if (max != Integer.MAX_VALUE) {
                    upper(property, "max" + unit, max);
                }
                return true;
            case "Min":
                lower(property, "minimum", new BigDecimal(String.valueOf(invoke(annotation, "value", Number.class, null))));
                return true;
            case "Max":
                upper(property, "maximum", new BigDecimal(String.valueOf(invoke(annotation, "value", Number.class, null))));
                return true;
            case "DecimalMin": {
                BigDecimal bound = new BigDecimal(invoke(annotation, "value", String.class, null));
                boolean inclusive = invoke(annotation, "inclusive", Boolean.class, true);
                lower(property, inclusive ? "minimum" : "exclusiveMinimum", bound);
                return true;
            }
            case "DecimalMax": {
                BigDecimal bound = new BigDecimal(invoke(annotation, "value", String.class, null));
                boolean inclusive = invoke(annotation, "inclusive", Boolean.class, true);
                upper(property, inclusive ? "maximum" : "exclusiveMaximum", bound);
                return true;
            }
            case "Pattern":
                // A bare $ also matches before a final line terminator in Java.
                String expression = "^(?:" + invoke(annotation, "regexp", String.class, null) + ")(?![\\s\\S])";
                if (property.putIfAbsent("pattern", expression) != null && !expression.equals(property.get("pattern"))) {
                    property.put("allOf", List.of(Map.of("pattern", expression)));
                }
                return true;
            case "Email":
                // "format" stays a pure annotation; the assertion rides a dedicated keyword.
                property.putIfAbsent("email", Boolean.TRUE);
                return true;
            case "Digits": {
                int integral = invoke(annotation, "integer", Integer.class, 0);
                int fraction = invoke(annotation, "fraction", Integer.class, 0);
                if (integral < 0 || fraction < 0) {
                    throw new IllegalArgumentException("Negative @Digits limit for " + memberName);
                }
                if (property.get("digits") instanceof Map<?, ?> previous) {
                    integral = Math.min(integral, (int) previous.get("integer"));
                    fraction = Math.min(fraction, (int) previous.get("fraction"));
                }
                property.put("digits", Map.of("integer", integral, "fraction", fraction));
                return true;
            }
            case "Positive":
                lower(property, "exclusiveMinimum", BigDecimal.ZERO);
                return true;
            case "PositiveOrZero":
                lower(property, "minimum", BigDecimal.ZERO);
                return true;
            case "Negative":
                upper(property, "exclusiveMaximum", BigDecimal.ZERO);
                return true;
            case "NegativeOrZero":
                upper(property, "maximum", BigDecimal.ZERO);
                return true;
            case "Past":
                property.putIfAbsent("past", Boolean.TRUE);
                return true;
            case "PastOrPresent":
                property.putIfAbsent("pastOrPresent", Boolean.TRUE);
                return true;
            case "Future":
                property.putIfAbsent("future", Boolean.TRUE);
                return true;
            case "FutureOrPresent":
                property.putIfAbsent("futureOrPresent", Boolean.TRUE);
                return true;
            case "AssertTrue":
                property.putIfAbsent("const", Boolean.TRUE);
                return true;
            case "AssertFalse":
                property.putIfAbsent("const", Boolean.FALSE);
                return true;
            default:
                return false;
        }
    }

    // Derived Java bounds and every field/getter annotation apply simultaneously.
    private static void lower(Map<String, Object> schema, String key, Number bound) {
        schema.merge(key, bound, (a, b) -> compare(a, b) >= 0 ? a : b);
    }

    private static void upper(Map<String, Object> schema, String key, Number bound) {
        schema.merge(key, bound, (a, b) -> compare(a, b) <= 0 ? a : b);
    }

    private static int compare(Object a, Object b) {
        return new BigDecimal(a.toString()).compareTo(new BigDecimal(b.toString()));
    }

    /** Read an annotation attribute by name, tolerating Jakarta types that are absent at compile time. */
    private static <T> T invoke(Annotation annotation, String attribute, Class<T> type, T fallback) {
        try {
            Object value = annotation.annotationType().getMethod(attribute).invoke(annotation);
            return value == null ? fallback : type.cast(value);
        } catch (ReflectiveOperationException e) {
            return fallback;
        }
    }
}
