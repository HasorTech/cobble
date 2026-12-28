/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.Objects;
import net.hasor.cobble.schema.struct.AttributeBag;

public class EnumElement extends AttributeBag {
    private final String name;
    private final Object value;
    private       String description;

    public EnumElement(String name, Object value) {
        this.name = Objects.requireNonNull(name, "name");
        this.value = snapshot(value);
    }

    public String getName() {
        return name;
    }

    public Object getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        checkMutable();
        this.description = description;
    }
}
