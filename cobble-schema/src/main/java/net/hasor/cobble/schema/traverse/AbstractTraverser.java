/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.TypeResolver;
import net.hasor.cobble.schema.struct.types.StructureType;

/** Formats decode the input once and expose one level of data. Engine alone drives descent. */
public abstract class AbstractTraverser implements Traverser {
    private final Schema document;
    private final Type   root;

    protected AbstractTraverser(Schema document) {
        this.document = Objects.requireNonNull(document, "document");
        this.root = null;
    }

    protected AbstractTraverser(Type type) {
        this.document = null;
        this.root = Objects.requireNonNull(type, "type");
    }

    protected Type type() {
        return document == null ? root : document.getRootType();
    }

    /** The document the type belongs to. */
    protected Schema document() {
        return this.document;
    }

    @Override
    public VisitResult visit(Object data, TraversalMode mode, Processor... processors) {
        return visitAt("#", data, mode, processors);
    }

    @Override
    public VisitResult visitAt(String reference, Object data, TraversalMode mode, Processor... processors) {
        Objects.requireNonNull(mode, "mode");
        Type selected = select(Objects.requireNonNull(reference, "reference"));
        return new Engine(this, selected, reference, mode, data, List.of(processors)).run(decode(data, selected));
    }

    private Type select(String reference) {
        Type start = type();
        if ("#".equals(reference)) {
            if (start == null) {
                throw new IllegalArgumentException("Select a catalog entry with visitAt");
            }
            return start;
        }
        if (document != null) {
            Type type = document.findType(reference);
            if (type != null) {
                return type;
            }
            if (document.findStructure(reference) != null) {
                return new StructureType(document.findStructure(reference));
            }
        }
        if (document instanceof TypeResolver resolver) {
            return resolver.resolve(reference);
        }
        if (start != null && start.getResolver() != null) {
            return start.getResolver().resolve(reference);
        }
        throw new IllegalArgumentException("Unknown definition: " + reference);
    }

    /** Parse text when needed. Object inputs pass through by reference. */
    protected Object decode(Object data, Type selected) {
        return data;
    }

    /** True only if decoding produced a deeply immutable, already normalized result. */
    protected boolean reusable(Object input) {
        return false;
    }

    /** Normalize one scalar or return the current container without reading its children. */
    protected Object read(Object source) {
        if (source instanceof Number number && !(number instanceof BigDecimal)) {
            return new BigDecimal(number.toString());
        }
        return source;
    }

    /** Actual shape after reading the current value, irrespective of its declared type. */
    protected DataKind kind(Object value) {
        if (value == null) {
            return DataKind.NULL;
        }
        if (value instanceof Map) {
            return DataKind.OBJECT;
        }
        if (value instanceof List) {
            return DataKind.ARRAY;
        }
        if (value instanceof Number || value instanceof String || value instanceof Boolean) {
            return DataKind.SCALAR;
        }
        throw new IllegalArgumentException("Unsupported JSON value " + value.getClass());
    }

    /** Return immediate members in input order. Reading later members can be deferred. */
    protected Iterable<? extends Map.Entry<?, ?>> properties(Object value) {
        return ((Map<?, ?>) value).entrySet();
    }

    protected String propertyName(Object key) {
        if (key instanceof String name) {
            return name;
        }
        throw new IllegalArgumentException("Expected a JSON property name");
    }

    protected Iterable<?> items(Object value) {
        return (Iterable<?>) value;
    }
}
