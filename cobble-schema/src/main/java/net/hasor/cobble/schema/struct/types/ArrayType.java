/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.Objects;
import net.hasor.cobble.schema.struct.Type;

public class ArrayType extends Type {
    private final String  collectionType;
    private final Type    elementType;
    private final boolean declared;

    public ArrayType(Type elementType) {
        this("ARRAY", Objects.requireNonNull(elementType, "elementType"));
    }

    public boolean hasElementType() {
        return declared;
    }

    /** A null elementType denotes an open collection with no element declaration. */
    public ArrayType(String collectionType, Type elementType) {
        this.declared = elementType != null;
        this.collectionType = Objects.requireNonNull(collectionType, "collectionType");
        this.elementType = declared ? elementType : new AnyType();
    }

    public Type getElementType() {
        return elementType;
    }

    public String getCollectionType() {
        return collectionType;
    }

    public int getDimensions() {
        int count = 1;
        Type nested = elementType;
        while (nested instanceof ArrayType array) {
            count++;
            nested = array.elementType;
        }
        return count;
    }
}
