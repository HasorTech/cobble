/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate.jsonschema;
import java.math.BigDecimal;
import java.util.List;
import net.hasor.cobble.schema.processor.validate.ValidationContext;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;

final class Contains {
    void evaluate(List<Constraint> group, ValidationContext ctx) {
        if (!(ctx.value() instanceof List<?> data)) {
            return;
        }
        for (Constraint rule : group) {
            if (!"contains".equals(rule.getKind())) {
                continue;
            }
            int count = 0;
            for (int i = 0; i < data.size(); i++) {
                if (ctx.evaluateChild(i, (Type) rule.getValue(), data.get(i), ctx.sourceLocation() + "/contains").isValid()) {
                    ctx.cover(i);
                    count++;
                }
            }
            checkBounds(ctx, rule, group, count);
        }
    }

    private void checkBounds(ValidationContext ctx, Constraint rule, List<Constraint> group, int count) {
        boolean minimum = false;
        for (Constraint bound : group) {
            if (!"minContains".equals(bound.getKind()) && !"maxContains".equals(bound.getKind())) {
                continue;
            }
            if (bound.getName() != null && !bound.getName().equals(rule.getName())) {
                continue;
            }
            Number limit = (Number) bound.getValue();
            int order = BigDecimal.valueOf(count).compareTo(new BigDecimal(limit.toString()));
            if ("minContains".equals(bound.getKind())) {
                minimum = true;
                if (order < 0) {
                    ctx.reject(bound.getKind(), "Minimum {0}", limit);
                }
            } else if (order > 0) {
                ctx.reject(bound.getKind(), "Maximum {0}", limit);
            }
        }
        if (!minimum && count == 0) {
            ctx.reject(rule.getKind(), "No matching item");
        }
    }
}
