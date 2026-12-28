/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.util.*;
import net.hasor.cobble.schema.processor.validate.jsonschema.JsonValidation;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.Declaration;
import net.hasor.cobble.schema.traverse.VisitContext;

/** State of one validation event, including any nested trials. */
final class Validation {
    private static final Rules                  RULES    = new Rules();
    private static final Map<String, Validator> BUILTINS = RULES.builtins();
    private static final JsonValidation         JSON     = new JsonValidation();
    private final        Map<String, Validator> overrides;
    private final        Map<Type, Set<String>> active   = new IdentityHashMap<>();
    final                VisitContext           event;
    final                List<Type>             scope    = new ArrayList<>();

    Validation(Map<String, Validator> overrides, VisitContext event) {
        this.event = event;
        this.overrides = overrides;
    }

    // Branches are evaluated together on the final parent value. A replaced mapping owns its children.
    boolean handledByParent(Declaration at) {
        for (Declaration current = at; current.parent() != null; current = current.parent()) {
            if (current.origin() instanceof BranchConstraint || JSON.overriddenMapping(current, overrides.keySet())) {
                return true;
            }
            Type parent = current.parent().type();
            if (current.origin() == null && (parent instanceof UnionType || parent instanceof IntersectionType || parent instanceof EnumType)) {
                return true;
            }
        }
        return false;
    }

    ValidationResult start(Declaration at, Object value, String path, boolean local) {
        scope.clear();
        if (at.parent() != null) {
            scope.addAll(at.parent().scope());
        }
        return visit(at, value, path, at.location().toString(), local, event.hasSource());
    }

    ValidationResult visit(Declaration at, Object value, String path, String fallback, boolean local, boolean hasSource) {
        Type type = at.type();
        if (scope.size() >= 512 || !active.computeIfAbsent(type, k -> new HashSet<>()).add(path)) {
            throw new IllegalArgumentException("Non-progressing reference or excessive nesting at #" + path);
        }
        scope.add(type);
        try {
            if (type instanceof ReferenceType ref) {
                return visit(new Declaration(ref.resolve(scope), at.property()), value, path, ref.getReference(), false, hasSource);
            }
            String address = type.getResolver() == null ? null : type.getResolver().location(type);
            ValidationContext ctx = new ValidationContext(this, at, value, path, address == null ? fallback : address, local, hasSource);
            checkType(ctx);
            List<Constraint> remaining = new ArrayList<>();
            for (Constraint rule : at.constraints()) {
                String kind = rule.getKind();
                Validator validator = overrides.getOrDefault(kind, BUILTINS.get(kind));
                if (validator != null) {
                    validator.validate(rule, ctx);
                } else {
                    remaining.add(rule);
                }
            }
            JSON.check(ctx, remaining);
            return ctx.result;
        } finally {
            scope.remove(scope.size() - 1);
            active.get(type).remove(path);
        }
    }

    private void checkType(ValidationContext ctx) {
        Type type = ctx.type();
        if (!type.isInferred()) {
            if (type instanceof BasicType basic) {
                checkTypeName(ctx, basic.getPrimitive().getName().toLowerCase(Locale.ROOT));
            } else if (type instanceof StructureType || type instanceof MapType) {
                checkTypeName(ctx, "object");
            } else if (type instanceof ArrayType) {
                checkTypeName(ctx, "array");
            }
        }
        if (type instanceof EnumType enumeration) {
            List<Object> values = enumeration.getElements().stream().map(EnumElement::getValue).toList();
            if (!override(ctx, "enum", values)) {
                RULES.enumeration(values, ctx);
            }
            ctx.include(ctx.evaluate(enumeration.getUnderlyingType(), ctx.value()));
        } else if (type instanceof ArrayType array && "SET".equalsIgnoreCase(array.getCollectionType()) && ctx.constraints().stream().noneMatch(rule -> "uniqueItems".equals(rule.getKind()))) {
            if (!override(ctx, "uniqueItems", true)) {
                RULES.uniqueItems(true, ctx);
            }
        }
        Structure structure = ctx.declaration().structure();
        if (structure != null && ctx.value() instanceof Map<?, ?> data) {
            List<Property> fields = structure.getProperties();
            if (overrides.containsKey("required")) {
                List<String> required = fields.stream().filter(Property::isRequired).map(Property::getName).toList();
                if (!required.isEmpty()) {
                    override(ctx, "required", required);
                }
            }
            for (Property field : fields) {
                String key = field.getName();
                if (field.isRequired() && !overrides.containsKey("required")) {
                    ctx.require(key);
                }
                if (data.containsKey(key)) {
                    ctx.cover(key);
                    if (!ctx.local()) {
                        ctx.checkProperty(field, data.get(key));
                    }
                }
            }
        }
    }

    private void checkTypeName(ValidationContext ctx, String name) {
        if (!override(ctx, "type", name)) {
            RULES.type(name, ctx);
        }
    }

    boolean override(ValidationContext ctx, String kind, Object argument) {
        Validator handler = overrides.get(kind);
        if (handler == null) {
            return false;
        }
        handler.validate(new Constraint(kind, argument), ctx);
        return true;
    }
}
