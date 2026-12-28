/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate.jsr380;
import java.util.List;
import java.util.Objects;
import javax.validation.ConstraintViolation;
import javax.validation.ElementKind;
import javax.validation.Path;
import javax.validation.Validator;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.ResultProcessor;
import net.hasor.cobble.schema.traverse.VisitContext;

/**
 * Applies Bean Validation 2.0 once to the original root bean. The supplied validator
 * owns cascading, groups and message interpolation. Traversal edits never change the bean.
 */
public final class Jsr380Processor implements ResultProcessor {
    private final Validator  validator;
    private final Class<?>[] groups;

    public Jsr380Processor(Validator validator, Class<?>... groups) {
        this.validator = Objects.requireNonNull(validator, "validator");
        this.groups = groups.clone();
    }

    /** Validate a bean directly, without normalizing its object graph. A null root is skipped. */
    public List<Violation> validate(Object bean) {
        if (bean == null) {
            return List.of();
        }
        return validator.validate(bean, groups).stream().map(this::violation).toList();
    }

    @Override
    public void finish(Type root, Object value, String reference, VisitContext ctx) {
        validate(ctx.rootInput()).forEach(ctx::report);
    }

    private Violation violation(ConstraintViolation<?> problem) {
        String keyword = problem.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName();
        // A Bean constraint need not have a corresponding schema declaration.
        return new Violation(pointer(problem.getPropertyPath()), null, keyword, problem.getMessage());
    }

    private String pointer(Path path) {
        StringBuilder result = new StringBuilder();
        for (Path.Node node : path) {
            // In a cascade the index/key is carried by the *following* property or bean node.
            if (node.getIndex() != null) {
                result.append('/').append(node.getIndex());
            } else if (node.getKey() != null) {
                append(result, node.getKey().toString());
            }
            if (node.getKind() == ElementKind.PROPERTY) {
                append(result, node.getName());
            }
        }
        return result.toString();
    }

    private void append(StringBuilder pointer, String token) {
        pointer.append('/').append(token.replace("~", "~0").replace("/", "~1"));
    }
}
