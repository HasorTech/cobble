/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Describes the values accepted at a position. A type can be shared by many members. */
public abstract class Type extends AttributeBag implements Constrained {
    private       String           description;
    private       TypeResolver     resolver;
    private       boolean          inferred;
    private final List<Constraint> constraints = new ArrayList<>();

    protected Type() {
    }

    /** Origin for address-based lookup when a type is used outside its catalog. */
    public TypeResolver getResolver() {
        return resolver;
    }

    public void setResolver(TypeResolver resolver) {
        checkMutable();
        this.resolver = resolver;
    }

    /** A shape inferred from members describes matching values without requiring that kind. */
    public boolean isInferred() {
        return inferred;
    }

    public void setInferred(boolean inferred) {
        checkMutable();
        this.inferred = inferred;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        checkMutable();
        this.description = description;
    }

    @Override
    public List<Constraint> getConstraints() {
        return Collections.unmodifiableList(constraints);
    }

    @Override
    public void addConstraint(Constraint constraint) {
        checkMutable();
        constraints.add(Objects.requireNonNull(constraint, "constraint"));
    }
}
