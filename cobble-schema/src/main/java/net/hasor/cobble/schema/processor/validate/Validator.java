/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import net.hasor.cobble.schema.struct.Constraint;

/** Validate one declaration. Report zero or more violations through the supplied context. */
@FunctionalInterface
public interface Validator {
    void validate(Constraint constraint, ValidationContext context);
}
