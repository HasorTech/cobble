/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.List;
import net.hasor.cobble.schema.struct.Type;

public class IntersectionType extends Type {
    private final List<Type> components;

    public IntersectionType(Type... components) {
        if (components.length == 0) {
            throw new IllegalArgumentException("Empty intersection");
        }
        this.components = List.of(components);
    }

    public List<Type> getComponents() {
        return components;
    }
}
