/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.io.IOException;

/**
 * Receives one complete value from {@link DataTree#writeTo(DataWriter)}.
 * Each object member starts with a name followed by its value. Array items
 * have no names. Sizes reflect the final contents after all edits.
 */
public interface DataWriter {
    void beginObject(int size) throws IOException;

    void name(String name) throws IOException;

    void endObject() throws IOException;

    void beginArray(int size) throws IOException;

    void endArray() throws IOException;

    /** A String, BigDecimal, Boolean or explicit null, including a scalar root. */
    void value(Object value) throws IOException;
}
