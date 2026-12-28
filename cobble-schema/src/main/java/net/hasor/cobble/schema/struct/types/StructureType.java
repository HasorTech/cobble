/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.Objects;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;

public class StructureType extends Type {
    private final Structure structure;

    public StructureType(Structure structure) {
        this.structure = Objects.requireNonNull(structure, "structure");
    }

    public Structure getStructure() {
        return structure;
    }
}
