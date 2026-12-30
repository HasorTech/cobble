/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import net.hasor.cobble.schema.InnerJsonUtils;

/** Compact JSON preserving field order and decimal precision. */
public final class JsonTarget implements DataTarget<String> {
    @Override
    public String convert(DataTree tree) {
        return InnerJsonUtils.write(tree.root());
    }
}
