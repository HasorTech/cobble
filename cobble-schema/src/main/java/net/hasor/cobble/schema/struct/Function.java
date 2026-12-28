/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct;
import java.util.Objects;
import net.hasor.cobble.schema.struct.types.FunctionType;

/** Named function declaration, either standalone or owned by a structure. */
public class Function extends Member {
    private final FunctionType type;

    public Function(String name, FunctionType type) {
        super(name);
        this.type = Objects.requireNonNull(type, "type");
    }

    @Override
    public FunctionType getType() {
        return type;
    }
}
