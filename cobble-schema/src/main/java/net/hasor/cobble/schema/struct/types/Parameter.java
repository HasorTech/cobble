/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.hasor.cobble.schema.struct.AttributeBag;
import net.hasor.cobble.schema.struct.Constrained;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Type;

public class Parameter extends AttributeBag implements Constrained {
    private final String           name;
    private final Type             type;
    private final ParameterMode    mode;
    private       int              index       = -1;
    private       String           description;
    private       boolean          hasDefault;
    private       Object           defaultValue;
    private final List<Constraint> constraints = new ArrayList<>();

    public Parameter(String name, Type type) {
        this(name, type, ParameterMode.IN);
    }

    public Parameter(String name, Type type, ParameterMode mode) {
        this.name = name;
        this.type = Objects.requireNonNull(type, "type");
        this.mode = Objects.requireNonNull(mode, "mode");
    }

    void attach(int index) {
        checkMutable();
        if (this.index >= 0) {
            throw new IllegalArgumentException("Parameter already attached: " + name);
        }
        this.index = index;
    }

    public int getIndex() {
        return index;
    }

    public String getName() {
        return name;
    }

    public Type getType() {
        return type;
    }

    public ParameterMode getMode() {
        return mode;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        checkMutable();
        this.description = description;
    }

    public boolean hasDefaultValue() {
        return hasDefault;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(Object value) {
        checkMutable();
        defaultValue = snapshot(value);
        hasDefault = true;
    }

    public void clearDefaultValue() {
        checkMutable();
        defaultValue = null;
        hasDefault = false;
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
