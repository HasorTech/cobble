/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.bean;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.MapType;
import net.hasor.cobble.schema.struct.types.StructureType;

/** Accumulates validation rules for one use of a type without loading a validation provider. */
final class ConstraintVocabulary {
    private final Type                target;
    private final Map<String, Object> rules    = new LinkedHashMap<>();
    private final Set<String>         patterns = new LinkedHashSet<>();
    private       boolean             required;

    ConstraintVocabulary(Type target) {
        this.target = target;
    }

    boolean apply(AnnotatedElement... sources) {
        for (AnnotatedElement source : sources) {
            if (source != null) {
                for (Annotation annotation : source.getAnnotations()) {
                    apply(annotation);
                }
            }
        }
        if (!patterns.isEmpty()) {
            rules.put("pattern", patterns.iterator().next());
            if (patterns.size() > 1) {
                rules.put("allOf", patterns.stream().skip(1).map(pattern -> Map.of("pattern", pattern)).toList());
            }
        }
        rules.forEach((key, value) -> target.addConstraint(new Constraint(key, value)));
        return required;
    }

    private void apply(Annotation annotation) {
        String namespace = annotation.annotationType().getPackageName();
        if (!"javax.validation.constraints".equals(namespace) && !"jakarta.validation.constraints".equals(namespace)) {
            return;
        }
        String name = annotation.annotationType().getSimpleName();
        if ("NotNull".equals(name) || "NotBlank".equals(name) || "NotEmpty".equals(name)) {
            required = true;
            if (target instanceof AnyType) {
                rules.put("not", Map.of("type", "null"));
            }
        }
        String unit = target instanceof MapType || target instanceof StructureType ? "Properties" : target instanceof ArrayType ? "Items" : "Length";
        switch (name) {
            case "List":
                // Repeated constraints are wrapped in the annotation's nested List.
                for (Annotation item : invoke(annotation, "value", Annotation[].class, new Annotation[0])) {
                    apply(item);
                }
                return;
            case "Null":
                rules.put("type", "null");
                return;
            case "NotNull":
                return;
            case "NotBlank":
                rules.put("notBlank", Boolean.TRUE);
                return;
            case "NotEmpty":
                lower("min" + unit, 1);
                return;
            case "Size":
                int min = invoke(annotation, "min", Integer.class, 0);
                int max = invoke(annotation, "max", Integer.class, Integer.MAX_VALUE);
                if (min > 0) {
                    lower("min" + unit, min);
                }
                if (max != Integer.MAX_VALUE) {
                    upper("max" + unit, max);
                }
                return;
            case "Min":
                lower("minimum", new BigDecimal(String.valueOf(invoke(annotation, "value", Number.class, null))));
                return;
            case "Max":
                upper("maximum", new BigDecimal(String.valueOf(invoke(annotation, "value", Number.class, null))));
                return;
            case "DecimalMin": {
                BigDecimal bound = new BigDecimal(invoke(annotation, "value", String.class, null));
                boolean inclusive = invoke(annotation, "inclusive", Boolean.class, true);
                lower(inclusive ? "minimum" : "exclusiveMinimum", bound);
                return;
            }
            case "DecimalMax": {
                BigDecimal bound = new BigDecimal(invoke(annotation, "value", String.class, null));
                boolean inclusive = invoke(annotation, "inclusive", Boolean.class, true);
                upper(inclusive ? "maximum" : "exclusiveMaximum", bound);
                return;
            }
            case "Pattern":
                // A bare $ also matches before a final line terminator in Java.
                patterns.add("^(?:" + invoke(annotation, "regexp", String.class, null) + ")(?![\\s\\S])");
                return;
            case "Email":
                // "format" stays a pure annotation; the assertion rides a dedicated keyword.
                rules.putIfAbsent("email", Boolean.TRUE);
                return;
            case "Digits": {
                int integral = invoke(annotation, "integer", Integer.class, 0);
                int fraction = invoke(annotation, "fraction", Integer.class, 0);
                if (integral < 0 || fraction < 0) {
                    throw new IllegalArgumentException("Negative @Digits limit");
                }
                if (rules.get("digits") instanceof Map<?, ?> previous) {
                    integral = Math.min(integral, (int) previous.get("integer"));
                    fraction = Math.min(fraction, (int) previous.get("fraction"));
                }
                rules.put("digits", Map.of("integer", integral, "fraction", fraction));
                return;
            }
            case "Positive":
                lower("exclusiveMinimum", BigDecimal.ZERO);
                return;
            case "PositiveOrZero":
                lower("minimum", BigDecimal.ZERO);
                return;
            case "Negative":
                upper("exclusiveMaximum", BigDecimal.ZERO);
                return;
            case "NegativeOrZero":
                upper("maximum", BigDecimal.ZERO);
                return;
            case "Past":
                rules.putIfAbsent("past", Boolean.TRUE);
                return;
            case "PastOrPresent":
                rules.putIfAbsent("pastOrPresent", Boolean.TRUE);
                return;
            case "Future":
                rules.putIfAbsent("future", Boolean.TRUE);
                return;
            case "FutureOrPresent":
                rules.putIfAbsent("futureOrPresent", Boolean.TRUE);
                return;
            case "AssertTrue":
                rules.putIfAbsent("const", Boolean.TRUE);
                return;
            case "AssertFalse":
                rules.putIfAbsent("const", Boolean.FALSE);
                return;
            default:
        }
    }

    // Never loosen a derived Java range or a bound declared on the other accessor.
    private void lower(String key, Number bound) {
        if (target.getConstraints(key).stream().noneMatch(rule -> compare(rule.getValue(), bound) >= 0)) {
            rules.merge(key, bound, (a, b) -> compare(a, b) >= 0 ? a : b);
        }
    }

    private void upper(String key, Number bound) {
        if (target.getConstraints(key).stream().noneMatch(rule -> compare(rule.getValue(), bound) <= 0)) {
            rules.merge(key, bound, (a, b) -> compare(a, b) <= 0 ? a : b);
        }
    }

    private int compare(Object a, Object b) {
        return new BigDecimal(a.toString()).compareTo(new BigDecimal(b.toString()));
    }

    /** Read an annotation attribute by name, tolerating Jakarta types that are absent at compile time. */
    private <T> T invoke(Annotation annotation, String attribute, Class<T> type, T fallback) {
        try {
            Object value = annotation.annotationType().getMethod(attribute).invoke(annotation);
            return value == null ? fallback : type.cast(value);
        } catch (ReflectiveOperationException e) {
            return fallback;
        }
    }
}
