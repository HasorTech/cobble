/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.Objects;

public class Property extends Member {
    private final Type    type;
    private       boolean required;
    private       boolean hasDefault;
    private       Object  defaultValue;

    public Property(String name, Type type) {
        super(name);
        this.type = Objects.requireNonNull(type, "type");
    }

    @Override
    public Type getType() {
        return type;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        checkMutable();
        this.required = required;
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
}
