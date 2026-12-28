/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Member extends AttributeBag implements Constrained {
    private final String           name;
    private       AttributeBag     owner;
    private       String           description;
    private final List<Constraint> constraints = new ArrayList<>();

    protected Member(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public String getName() {
        return name;
    }

    public abstract Type getType();

    public Structure getDeclaringStructure() {
        return owner instanceof Structure structure ? structure : null;
    }

    void attach(AttributeBag owner) {
        checkMutable();
        if (this.owner != null) {
            throw new IllegalArgumentException("Member already attached: " + name);
        }
        this.owner = owner;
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
