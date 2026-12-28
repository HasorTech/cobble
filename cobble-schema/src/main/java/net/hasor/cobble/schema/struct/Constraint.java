/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.Objects;

/** A possibly named declaration. Interpretation belongs to its consumer. */
public class Constraint extends AttributeBag {
    private final String kind;
    private final String name;
    private final Object value;

    public Constraint(String kind, Object value) {
        this(kind, null, value);
    }

    public Constraint(String kind, String name, Object value) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.name = name;
        this.value = snapshot(value);
    }

    public String getKind() {
        return kind;
    }

    public String getName() {
        return name;
    }

    public Object getValue() {
        return value;
    }
}
