/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider;
import net.hasor.cobble.schema.struct.Schema;

/** A document format reads and writes the same model, independently of other formats. */
public interface SchemaProvider {
    Schema decode(String document);

    String encode(Schema schema);
}