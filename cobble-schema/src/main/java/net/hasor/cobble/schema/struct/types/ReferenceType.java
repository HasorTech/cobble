/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.types;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import net.hasor.cobble.schema.struct.Type;

/** A late-bound edge for recursive or scope-dependent references. Ordinary uses share a Type directly. */
public final class ReferenceType extends Type {
    private final String                     reference;
    private final Function<List<Type>, Type> target;

    public ReferenceType(String reference, Function<List<Type>, Type> target) {
        this.reference = Objects.requireNonNull(reference);
        this.target = Objects.requireNonNull(target);
    }

    public String getReference() {
        return reference;
    }

    public Type resolve(List<Type> scope) {
        return target.apply(List.copyOf(scope));
    }
}
