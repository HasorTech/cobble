/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate.jsonschema;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.hasor.cobble.schema.processor.validate.ValidationContext;
import net.hasor.cobble.schema.struct.ChildMapping;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.IntersectionType;
import net.hasor.cobble.schema.struct.types.UnionType;
import net.hasor.cobble.schema.traverse.Declaration;

/** JSON Schema applicators share coverage only within one validation attempt. */
public final class JsonValidation {
    private final Branches branches = new Branches();
    private final Members  members  = new Members();
    private final Contains contains = new Contains();

    public boolean overriddenMapping(Declaration at, Set<String> overrides) {
        if (overrides.isEmpty()) {
            return false;
        }
        if (at.origin() instanceof ChildMapping) {
            return overrides.contains(at.origin().getKind());
        }
        if (at.origin() != null || at.location().getLast() == null) {
            return false;
        }
        return switch (at.location().getLast().getKind()) {
            case ELEMENT -> overrides.contains("items");
            case MAP_VALUE -> overrides.contains("additionalProperties");
            default -> false;
        };
    }

    public void check(ValidationContext ctx, List<Constraint> rules) {
        if (ctx.type() instanceof UnionType union) {
            String kind = union.isExclusive() ? "oneOf" : "anyOf";
            if (!ctx.override(kind, union.getAlternatives())) {
                branches.alternatives(kind, union.getAlternatives(), ctx);
            }
        } else if (ctx.type() instanceof IntersectionType intersection && !ctx.override("allOf", intersection.getComponents())) {
            branches.all("allOf", intersection.getComponents(), ctx);
        }
        boolean conditional = false;
        boolean count = false;
        for (Constraint rule : rules) {
            switch (rule.getKind()) {
                case "allOf" -> branches.all(rule, ctx);
                case "anyOf", "oneOf" -> branches.alternatives(rule, ctx);
                case "if" -> conditional = true;
                case "not" -> branches.not(rule, ctx);
                case "dependentSchemas" -> branches.dependencies(rule, ctx);
                case "$dynamicRef", "$recursiveRef" -> branches.reference(rule, ctx);
                case "propertyNames" -> members.propertyNames((Type) rule.getValue(), ctx);
                case "contains" -> count = true;
            }
        }
        if (conditional) {
            branches.conditional(rules, ctx);
        }
        if (ctx.value() instanceof Map<?, ?>) {
            members.properties(rules, ctx);
        } else if (ctx.value() instanceof List<?>) {
            members.items(rules, ctx);
            if (count) {
                contains.evaluate(rules, ctx);
            }
        }
        for (Constraint rule : rules) {
            switch (rule.getKind()) {
                case "unevaluatedProperties" -> members.remainingProperties(rule, ctx);
                case "unevaluatedItems" -> members.remainingItems(rule, ctx);
            }
        }
    }
}
