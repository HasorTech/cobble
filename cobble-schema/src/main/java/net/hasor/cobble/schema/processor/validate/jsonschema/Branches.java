/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate.jsonschema;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.hasor.cobble.schema.processor.validate.ValidationContext;
import net.hasor.cobble.schema.processor.validate.ValidationResult;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;

/** Only selected trials publish their errors and coverage. */
final class Branches {
    void all(Constraint rule, ValidationContext ctx) {
        int i = 0;
        for (Object candidate : (List<?>) rule.getValue()) {
            ctx.include(ctx.evaluate(rule, i++, (Type) candidate));
        }
    }

    void alternatives(Constraint rule, ValidationContext ctx) {
        List<ValidationResult> matches = new ArrayList<>();
        int i = 0;
        for (Object candidate : (List<?>) rule.getValue()) {
            ValidationResult result = ctx.evaluate(rule, i++, (Type) candidate);
            if (result.isValid()) {
                matches.add(result);
            }
        }
        String kind = rule.getKind();
        if (matches.isEmpty() || matches.size() > 1 && "oneOf".equals(kind)) {
            ctx.reject(kind, "Matched {0} alternatives", matches.size());
        } else {
            matches.forEach(ctx::include);
        }
    }

    void not(Constraint rule, ValidationContext ctx) {
        if (ctx.evaluate(rule, null, (Type) rule.getValue()).isValid()) {
            ctx.reject(rule.getKind(), "Matched excluded schema");
        }
    }

    void reference(Constraint rule, ValidationContext ctx) {
        ctx.apply(rule, null, (Type) rule.getValue());
    }

    void dependencies(Constraint rule, ValidationContext ctx) {
        if (ctx.value() instanceof Map<?, ?> data) {
            ((Map<?, ?>) rule.getValue()).forEach((key, candidate) -> {
                if (data.containsKey(key)) {
                    ctx.apply(rule, key, (Type) candidate);
                }
            });
        }
    }

    void conditional(List<Constraint> group, ValidationContext ctx) {
        for (Constraint condition : group) {
            if (!"if".equals(condition.getKind())) {
                continue;
            }
            ValidationResult trial = ctx.evaluate(condition, null, (Type) condition.getValue());
            if (trial.isValid()) {
                ctx.include(trial);
            }
            String selected = trial.isValid() ? "then" : "else";
            for (Constraint branch : group) {
                if (selected.equals(branch.getKind()) && Objects.equals(condition.getName(), branch.getName())) {
                    ctx.apply(branch, null, (Type) branch.getValue());
                }
            }
        }
    }
}
