/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse.yml;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.AbstractTraverser;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.YAMLException;

/** Traverses YAML text or an already parsed tree. */
public final class YmlTraverser extends AbstractTraverser {
    private YmlTraverser(Schema document) {
        super(document);
    }

    private YmlTraverser(Type type) {
        super(type);
    }

    public static YmlTraverser of(Schema document) {
        return new YmlTraverser(document);
    }

    public static YmlTraverser of(Type type) {
        return new YmlTraverser(type);
    }

    @Override
    protected Object decode(Object data, Type selected) {
        if (!(data instanceof String text)) {
            return data;
        }

        try {
            return new Yaml().load(text);
        } catch (YAMLException e) {
            throw new IllegalArgumentException("Invalid YAML document", e);
        }
    }

    @Override
    protected Object read(Object value) {
        if (value instanceof java.util.Date date) {
            var time = date.toInstant().atOffset(java.time.ZoneOffset.UTC);
            return time.toLocalTime().equals(java.time.LocalTime.MIDNIGHT) ? time.toLocalDate().toString() : time.toInstant().toString();
        }
        return super.read(value);
    }
}
