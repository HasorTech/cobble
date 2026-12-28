/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.search;
import java.util.Objects;
import net.hasor.cobble.schema.struct.AttributeBag;

public class FindResult<T extends AttributeBag> {
    private final T          target;
    private final SchemaPath path;

    public FindResult(T target, SchemaPath path) {
        this.target = Objects.requireNonNull(target, "target");
        this.path = Objects.requireNonNull(path, "path");
    }

    public T getTarget() {
        return target;
    }

    public SchemaPath getPath() {
        return path;
    }
}
