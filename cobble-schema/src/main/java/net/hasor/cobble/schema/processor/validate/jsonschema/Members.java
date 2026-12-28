/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate.jsonschema;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.MatchUtils;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.processor.validate.ValidationContext;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.struct.ChildMapping;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.MapType;

/** Specific keys and ordinal positions take precedence over local fallbacks.
 * Remaining-position rules also see coverage from successful branches. */
final class Members {
    void propertyNames(Type type, ValidationContext ctx) {
        for (String name : InnerJsonUtils.map(ctx.value()).keySet()) {
            ctx.checkChild(name, type, name, ctx.sourceLocation() + "/propertyNames");
        }
    }

    void properties(List<Constraint> group, ValidationContext ctx) {
        Type fallback = null;
        if (ctx.type() instanceof MapType map) {
            if (!ctx.override("propertyNames", map.getKeyType())) {
                propertyNames(map.getKeyType(), ctx);
            }
            if (!ctx.override("additionalProperties", map.getValueType())) {
                fallback = map.getValueType();
            }
        }
        for (var entry : InnerJsonUtils.map(ctx.value()).entrySet()) {
            String name = entry.getKey();
            for (Constraint rule : group) {
                if (!"patternProperties".equals(rule.getKind())) {
                    continue;
                }
                if (rule instanceof ChildMapping mapping) {
                    mapping.match(name, (step, type) -> {
                        ctx.cover(name);
                        if (!ctx.local()) {
                            checkPattern(ctx, name, entry.getValue(), step.getName(), type);
                        }
                    });
                } else {
                    for (var pattern : ((Map<?, ?>) rule.getValue()).entrySet()) {
                        String expression = (String) pattern.getKey();
                        if (MatchUtils.compileUnicodePattern(expression).matcher(name).find()) {
                            ctx.cover(name);
                            checkPattern(ctx, name, entry.getValue(), expression, (Type) pattern.getValue());
                        }
                    }
                }
            }
            if (!ctx.directlyCovered(name)) {
                if (fallback != null) {
                    check(ctx, "additionalProperties", fallback, name, entry.getValue(), true);
                }
                for (Constraint rule : group) {
                    if ("additionalProperties".equals(rule.getKind())) {
                        check(ctx, rule, name, entry.getValue(), ctx.type() instanceof MapType || rule instanceof ChildMapping);
                    }
                }
            }
        }
    }

    private void checkPattern(ValidationContext ctx, String name, Object value, String expression, Type type) {
        String address = ctx.sourceLocation() + "/patternProperties/" + expression.replace("~", "~0").replace("/", "~1");
        ctx.checkChild(name, type, value, address);
    }

    void items(List<Constraint> group, ValidationContext ctx) {
        Type element = null;
        if (ctx.type() instanceof ArrayType array && array.hasElementType() && ctx.constraints().stream().noneMatch(c -> "items".equals(c.getKind())) && !ctx.override("items", array.getElementType())) {
            element = array.getElementType();
        }
        List<?> data = InnerJsonUtils.list(ctx.value());
        for (int i = 0; i < data.size(); i++) {
            boolean fixed = false;
            for (Constraint rule : group) {
                if ("prefixItems".equals(rule.getKind()) && rule.getValue() instanceof List<?> tuple && i < tuple.size()) {
                    fixed = true;
                    ctx.cover(i);
                    if (!ctx.local() || !(rule instanceof ChildMapping)) {
                        ctx.checkChild(i, (Type) tuple.get(i), data.get(i), ctx.sourceLocation() + "/prefixItems/" + i);
                    }
                }
            }
            if (!fixed) {
                if (element != null) {
                    check(ctx, "items", element, i, data.get(i), true);
                }
                for (Constraint rule : group) {
                    if ("items".equals(rule.getKind())) {
                        boolean mapped = ctx.type() instanceof ArrayType array && array.getElementType() == rule.getValue();
                        check(ctx, rule, i, data.get(i), mapped);
                    }
                }
            }
        }
    }

    void remainingProperties(Constraint rule, ValidationContext ctx) {
        InnerJsonUtils.map(ctx.value()).forEach((name, value) -> {
            if (!ctx.covered(name)) {
                check(ctx, rule, name, value, false);
            }
        });
    }

    void remainingItems(Constraint rule, ValidationContext ctx) {
        List<?> data = InnerJsonUtils.list(ctx.value());
        for (int i = 0; i < data.size(); i++) {
            if (!ctx.covered(i)) {
                check(ctx, rule, i, data.get(i), false);
            }
        }
    }

    // An overridden mapping can still occupy the traversal position. Its fallback then has no child event.
    private boolean shadowed(ValidationContext ctx, Object key) {
        for (Constraint declaration : ctx.constraints()) {
            if (declaration instanceof ChildMapping mapping && !mapping.fallback()) {
                boolean[] matched = { false };
                mapping.match(key, (step, child) -> matched[0] = true);
                if (matched[0]) {
                    return true;
                }
            }
        }
        return false;
    }

    private void check(ValidationContext ctx, Constraint rule, Object key, Object value, boolean mapped) {
        check(ctx, rule.getKind(), rule.getValue(), key, value, mapped);
    }

    private void check(ValidationContext ctx, String kind, Object declaration, Object key, Object value, boolean mapped) {
        ctx.cover(key);
        String address = ctx.sourceLocation() + "/" + kind;
        if (Boolean.FALSE.equals(declaration)) {
            if (key instanceof String name) {
                ctx.forbid(name, address);
            } else {
                ctx.report(new Violation(ctx.childPath(key), address, "false", "Value not allowed"));
            }
        } else if (declaration instanceof Type type && (!ctx.local() || !mapped || shadowed(ctx, key))) {
            ctx.checkChild(key, type, value, address);
        }
    }
}
