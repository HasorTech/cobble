/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.List;

public interface Constrained {
    List<Constraint> getConstraints();

    default List<Constraint> getConstraints(String kind) {
        return getConstraints().stream().filter(c -> c.getKind().equals(kind)).toList();
    }

    void addConstraint(Constraint constraint);
}
