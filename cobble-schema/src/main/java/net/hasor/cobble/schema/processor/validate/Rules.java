/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.math.BigDecimal;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntPredicate;
import java.util.regex.Pattern;
import net.hasor.cobble.MatchUtils;
import net.hasor.cobble.schema.struct.Constraint;

/** Checks for scalar and Bean constraints. Malformed arguments fail at evaluation. */
final class Rules {
    private static final Pattern              EMAIL    = Pattern.compile("[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(\\.[a-zA-Z0-9]([a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)+");
    private final        Map<String, Pattern> patterns = new ConcurrentHashMap<>();

    Map<String, Validator> builtins() {
        Map<String, Validator> rules = new HashMap<>();
        rules.put("type", (rule, ctx) -> type(rule.getValue(), ctx));
        rules.put("const", this::constant);
        rules.put("enum", (rule, ctx) -> enumeration(rule.getValue(), ctx));
        rules.put("minimum", this::minimum);
        rules.put("maximum", this::maximum);
        rules.put("exclusiveMinimum", this::above);
        rules.put("exclusiveMaximum", this::below);
        rules.put("multipleOf", this::multipleOf);
        rules.put("minLength", this::size);
        rules.put("maxLength", this::size);
        rules.put("pattern", this::pattern);
        rules.put("totalDigits", this::totalDigits);
        rules.put("fractionDigits", this::fractionDigits);
        rules.put("minItems", this::size);
        rules.put("maxItems", this::size);
        rules.put("uniqueItems", (rule, ctx) -> uniqueItems(rule.getValue(), ctx));
        rules.put("minProperties", this::size);
        rules.put("maxProperties", this::size);
        rules.put("exactlyOneGroup", this::groups);
        rules.put("atMostOneGroup", this::groups);
        rules.put("dependentRequired", this::dependentRequired);
        rules.put("notBlank", this::notBlank);
        rules.put("email", this::email);
        rules.put("digits", this::digits);
        rules.put("required", (rule, ctx) -> ((List<?>) rule.getValue()).forEach(name -> ctx.require((String) name)));
        rules.put("never", (rule, ctx) -> {
            if (Boolean.TRUE.equals(rule.getValue())) {
                ctx.deny();
            }
        });
        TemporalRule temporal = new TemporalRule(Clock.systemDefaultZone());
        for (String kind : List.of("past", "pastOrPresent", "future", "futureOrPresent")) {
            rules.put(kind, temporal);
        }
        return Map.copyOf(rules);
    }

    private void groups(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof List<?> options)) {
            throw invalid(name, argument);
        }
        if (!(value instanceof Map<?, ?> data)) {
            return;
        }
        int count = 0;
        for (Object option : options) {
            if (!(option instanceof List<?> fields)) {
                throw invalid(name, argument);
            }
            if (data.keySet().containsAll(fields)) {
                count++;
            } else if (fields.stream().anyMatch(data::containsKey)) {
                ctx.reject(name, "Incomplete group");
                return;
            }
        }
        if (count != 1 && (count != 0 || !"atMostOneGroup".equals(name))) {
            ctx.reject(name, "Invalid group selection");
        }
    }

    // ---------- what a value is ----------

    void type(Object argument, ValidationContext ctx) {
        Object value = ctx.value();
        List<Object> expected = argument instanceof List<?> listed ? List.copyOf(listed) : List.of(argument);
        for (Object kind : expected) {
            if (!(kind instanceof String text) || !isKind(text)) {
                throw invalid("type", argument);
            }
        }
        for (Object kind : expected) {
            if (is(kind, value)) {
                return;
            }
        }
        ctx.reject("type", "Expected {0}", String.valueOf(argument));
    }

    private boolean isKind(String keyword) {
        return Set.of("boolean", "null", "integer", "string", "number", "array", "object", "float", "decimal", "char", "date", "time", "datetime", "duration", "binary").contains(keyword);
    }

    // Integers are judged by value: 1 and 1.0 are the same integer.
    private boolean is(Object kind, Object value) {
        return switch ((String) kind) {
            case "null" -> value == null;
            case "boolean" -> value instanceof Boolean;
            case "object" -> value instanceof Map;
            case "array" -> value instanceof List;
            case "number", "float", "decimal" -> value instanceof Number;
            case "integer" -> value instanceof Number n && decimal(n).stripTrailingZeros().scale() <= 0;
            case "char" -> value instanceof String text && text.codePointCount(0, text.length()) == 1;
            case "string", "date", "time", "datetime", "duration", "binary" -> value instanceof String;
            default -> true;
        };
    }

    private void constant(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!Objects.equals(normalize(argument), normalize(value))) {
            ctx.reject(name, "Expected constant value");
        }
    }

    void enumeration(Object argument, ValidationContext ctx) {
        Object value = ctx.value();
        if (!(argument instanceof List<?> options)) {
            throw invalid("enum", argument);
        }
        if (options.stream().noneMatch(option -> Objects.equals(normalize(option), normalize(value)))) {
            ctx.reject("enum", "Unknown value");
        }
    }

    // ---------- how large a number ----------

    private void minimum(Constraint rule, ValidationContext ctx) {
        bound(rule, ctx, order -> order >= 0);
    }

    private void maximum(Constraint rule, ValidationContext ctx) {
        bound(rule, ctx, order -> order <= 0);
    }

    private void above(Constraint rule, ValidationContext ctx) {
        bound(rule, ctx, order -> order > 0);
    }

    private void below(Constraint rule, ValidationContext ctx) {
        bound(rule, ctx, order -> order < 0);
    }

    private void bound(Constraint rule, ValidationContext ctx, IntPredicate accepted) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof Number limit)) {
            throw invalid(name, argument);
        }
        if (!(value instanceof Number n)) {
            return;
        }
        if (!accepted.test(decimal(n).compareTo(decimal(limit)))) {
            ctx.reject(name, "Expected {0} {1}", name, limit);
        }
    }

    private void multipleOf(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof Number divisor) || decimal(divisor).signum() <= 0) {
            throw invalid(name, argument);
        }
        if (!(value instanceof Number n)) {
            return;
        }
        if (!(decimal(n).remainder(decimal(divisor)).signum() == 0)) {
            ctx.reject(name, "Expected {0} {1}", name, divisor);
        }
    }

    private void size(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        if (!(rule.getValue() instanceof Number limit)) {
            throw invalid(name, rule.getValue());
        }
        Object value = ctx.value();
        int count = switch (name) {
            case "minLength", "maxLength" -> value instanceof String text ? text.codePointCount(0, text.length()) : -1;
            case "minItems", "maxItems" -> value instanceof List<?> items ? items.size() : -1;
            case "minProperties", "maxProperties" -> value instanceof Map<?, ?> properties ? properties.size() : -1;
            default -> throw invalid(name, limit);
        };
        if (count >= 0) {
            boolean minimum = name.startsWith("min");
            int order = BigDecimal.valueOf(count).compareTo(decimal(limit));
            if (minimum ? order < 0 : order > 0) {
                ctx.reject(name, minimum ? "Minimum {0}" : "Maximum {0}", limit);
            }
        }
    }

    private void pattern(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof String expression)) {
            throw invalid(name, argument);
        }
        if (value instanceof String text && !matches(expression, text)) {
            ctx.reject(name, "Pattern mismatch");
        }
    }

    private boolean matches(String expression, String text) {
        return patterns.computeIfAbsent(expression, MatchUtils::compileUnicodePattern).matcher(text).find();
    }

    // ---------- how many elements or members ----------

    void uniqueItems(Object argument, ValidationContext ctx) {
        Object value = ctx.value();
        if (!(argument instanceof Boolean required)) {
            throw invalid("uniqueItems", argument);
        }
        if (!required || !(value instanceof List<?> items)) {
            return;
        }
        Set<Object> seen = new HashSet<>();
        for (Object item : items) {
            if (!seen.add(normalize(item))) {
                ctx.reject("uniqueItems", "Duplicate item");
                return;
            }
        }
    }

    /** Having one member means having the others named with it. */
    private void dependentRequired(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof Map<?, ?> rules)) {
            throw invalid(name, argument);
        }
        if (value instanceof Map<?, ?> data) {
            rules.forEach((trigger, required) -> {
                if (!(required instanceof List<?> names)) {
                    throw invalid(name, argument);
                }
                if (!data.containsKey(trigger)) {
                    return;
                }
                for (Object missing : names) {
                    if (!data.containsKey(missing)) {
                        ctx.report(new Violation(ctx.childPath(missing), ctx.sourceLocation(), name, "Missing property"));
                    }
                }
            });
        }
    }

    // ---------- the JSR-380 extension vocabulary ----------

    private void notBlank(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof Boolean required)) {
            throw invalid(name, argument);
        }
        boolean broken = required && value instanceof String text && text.isBlank();
        if (broken) {
            ctx.reject(name, "Expected non-blank text");
        }
    }

    private void email(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof Boolean required)) {
            throw invalid(name, argument);
        }
        boolean broken = required && value instanceof String text && !EMAIL.matcher(text).matches();
        if (broken) {
            ctx.reject(name, "Expected an email address");
        }
    }

    // Bean @Digits limits the two parts independently and preserves the supplied decimal scale.
    private void digits(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        if (!(argument instanceof Map<?, ?> limits)) {
            throw invalid(name, argument);
        }
        int integer = limit(name, limits.get("integer"));
        int fraction = limit(name, limits.get("fraction"));
        if (value == null) {
            return;
        }
        BigDecimal number;
        try {
            number = value instanceof Number n ? decimal(n) : new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            ctx.reject(name, "Expected a decimal value");
            return;
        }
        long whole = (long) number.precision() - number.scale();
        if (whole > integer || number.scale() > fraction) {
            ctx.reject(name, "Expected at most {0} integer and {1} fractional digits", integer, fraction);
        }
    }

    // XSD facets concern the numeric value. Avoid expanding large positive exponents.
    private void totalDigits(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        int total = limit(name, argument);
        if (total == 0) {
            throw invalid(name, argument);
        }
        if (value instanceof Number n) {
            BigDecimal number = decimal(n).stripTrailingZeros();
            if ((long) number.precision() - Math.min(0, number.scale()) > total) {
                ctx.reject(name, "Expected at most {0} digits", total);
            }
        }
    }

    private void fractionDigits(Constraint rule, ValidationContext ctx) {
        String name = rule.getKind();
        Object argument = rule.getValue();
        Object value = ctx.value();
        int fraction = limit(name, argument);
        boolean broken = value instanceof Number n && decimal(n).stripTrailingZeros().scale() > fraction;
        if (broken) {
            ctx.reject(name, "Expected at most {0} fractional digits", fraction);
        }
    }

    private int limit(String name, Object argument) {
        if (argument instanceof Number n) {
            try {
                int number = decimal(n).intValueExact();
                if (number >= 0) {
                    return number;
                }
            } catch (ArithmeticException e) {
                throw invalid(name, argument);
            }
        }
        throw invalid(name, argument);
    }

    // ---------- helpers ----------

    private IllegalArgumentException invalid(String name, Object argument) {
        return new IllegalArgumentException("Invalid constraint " + name + ": " + argument);
    }

    private BigDecimal decimal(Number number) {
        return number instanceof BigDecimal d ? d : new BigDecimal(number.toString());
    }

    private Object normalize(Object value) {
        if (value instanceof Number n) {
            return decimal(n).stripTrailingZeros();
        }
        if (value instanceof List<?> list) {
            return list.stream().map(this::normalize).toList();
        }
        if (value instanceof Map<?, ?> map) {
            Map<Object, Object> values = new HashMap<>();
            map.forEach((key, item) -> values.put(key, normalize(item)));
            return values;
        }
        return value;
    }
}
