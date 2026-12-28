/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.hasor.cobble.schema.struct.Type;

public class EnumType extends Type {
    private final Type                     underlyingType;
    private final Map<String, EnumElement> elements = new LinkedHashMap<>();

    public EnumType(Type underlyingType) {
        this.underlyingType = Objects.requireNonNull(underlyingType, "underlyingType");
    }

    public Type getUnderlyingType() {
        return underlyingType;
    }

    public void addElement(EnumElement element) {
        checkMutable();
        if (elements.putIfAbsent(element.getName(), element) != null) {
            throw new IllegalArgumentException("Duplicate enum element: " + element.getName());
        }
    }

    public List<EnumElement> getElements() {
        return List.copyOf(elements.values());
    }

    public EnumElement getElement(String name) {
        return elements.get(name);
    }
}
