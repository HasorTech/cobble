/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse.yml;
import java.io.StringReader;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.AbstractTraverser;

/** Traverser for YAML documents. Parsing runs through snakeyaml when it is on the
 * classpath (including the relocated copy bundled by cobble-all); the parsed tree
 * is then handled like any other tree data. */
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
        Object loaded;
        try {
            Class<?> yaml = probe("org.yaml.snakeyaml.Yaml", "net.hasor.cobble.setting.provider.yaml.lib.Yaml");
            Object instance = yaml.getDeclaredConstructor().newInstance();
            loaded = yaml.getMethod("load", java.io.Reader.class).invoke(instance, new StringReader(text));
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("YAML traversal requires snakeyaml on the classpath", e);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Invalid YAML document", e);
        }
        return loaded;
    }

    @Override
    protected Object read(Object value) {
        if (value instanceof java.util.Date date) {
            var time = date.toInstant().atOffset(java.time.ZoneOffset.UTC);
            return time.toLocalTime().equals(java.time.LocalTime.MIDNIGHT) ? time.toLocalDate().toString() : time.toInstant().toString();
        }
        return super.read(value);
    }

    private static Class<?> probe(String... names) throws ClassNotFoundException {
        for (String name : names) {
            try {
                return Class.forName(name);
            } catch (ClassNotFoundException ignored) {
            }
        }
        throw new ClassNotFoundException("snakeyaml not found: " + String.join(", ", names));
    }
}
