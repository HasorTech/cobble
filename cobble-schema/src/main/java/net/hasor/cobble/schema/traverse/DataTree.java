/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.hasor.cobble.schema.struct.Type;

/**
 * The read-only result of a visit and the selected model declaration.
 * The declaration is shared. The tree does not need the input, processors or findings.
 */
public final class DataTree {
    private final Type   type;
    private final Object root;

    /** The engine has already built or reused a deeply immutable tree. */
    DataTree(Type type, Object root) {
        this.type = Objects.requireNonNull(type, "type");
        this.root = root;
    }

    /** The selected entry type, even if a processor replaced the root value. */
    public Type type() {
        return this.type;
    }

    /** A read-only string-keyed map, list, string, BigDecimal, boolean or null. */
    public Object root() {
        return this.root;
    }

    /** Convert the retained value without re-reading the input or invoking processors. */
    public <T> T to(DataTarget<T> target) {
        return Objects.requireNonNull(target, "target").convert(this);
    }

    /** Write the completed tree in order. The caller owns the writer. */
    public void writeTo(DataWriter writer) throws IOException {
        write(this.root, Objects.requireNonNull(writer, "writer"));
    }

    private void write(Object node, DataWriter writer) throws IOException {
        if (node instanceof Map<?, ?> object) {
            writer.beginObject(object.size());
            for (var field : object.entrySet()) {
                writer.name((String) field.getKey());
                write(field.getValue(), writer);
            }
            writer.endObject();
        } else if (node instanceof List<?> array) {
            writer.beginArray(array.size());
            for (Object item : array) {
                write(item, writer);
            }
            writer.endArray();
        } else {
            writer.value(node);
        }
    }
}
