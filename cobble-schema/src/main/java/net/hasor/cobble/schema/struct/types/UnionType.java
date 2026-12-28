/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.List;
import net.hasor.cobble.schema.struct.Type;

public class UnionType extends Type {
    private final List<Type> alternatives;
    private       boolean    exclusive;

    public UnionType(Type... alternatives) {
        if (alternatives.length == 0) {
            throw new IllegalArgumentException("Empty union");
        }
        this.alternatives = List.of(alternatives);
    }

    public List<Type> getAlternatives() {
        return alternatives;
    }

    public boolean isExclusive() {
        return exclusive;
    }

    public void setExclusive(boolean exclusive) {
        checkMutable();
        this.exclusive = exclusive;
    }
}
