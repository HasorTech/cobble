/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.util.HashMap;
import java.util.Map;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.Declaration;
import net.hasor.cobble.schema.traverse.Processor;
import net.hasor.cobble.schema.traverse.VisitContext;

/** Validates retained values. Overrides belong to this processor alone. */
public final class ValidateProcessor implements Processor {
    private static final ValidateProcessor      INSTANCE = new ValidateProcessor();
    private final        Map<String, Validator> overrides;

    public ValidateProcessor() {
        this.overrides = Map.of();
    }

    public ValidateProcessor(Map<String, ? extends Validator> validators) {
        this.overrides = Map.copyOf(validators);
    }

    /** Return a new processor with one added or replaced validator. */
    public ValidateProcessor with(String kind, Validator validator) {
        Map<String, Validator> validators = new HashMap<>(overrides);
        validators.put(kind, validator);
        return new ValidateProcessor(validators);
    }

    public static ValidateProcessor validate() {
        return INSTANCE;
    }

    public static ValidateProcessor validate(Map<String, ? extends Validator> validators) {
        return new ValidateProcessor(validators);
    }

    @Override
    public void processed(Type at, Object value, String path, VisitContext ctx) {
        Validation validation = new Validation(overrides, ctx);
        for (Declaration declaration : ctx.declarations()) {
            if (!validation.handledByParent(declaration)) {
                validation.start(declaration, value, path, !ctx.replaced()).violations().forEach(ctx::report);
            }
        }
    }
}
