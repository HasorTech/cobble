/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.search;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Immutable relative model path. Array steps describe elements, never row indices. */
public class SchemaPath {
    private final List<PathSegment> segments;

    public SchemaPath(String expression) {
        this(new PathParser(expression).parse());
    }

    public SchemaPath(List<PathSegment> segments) {
        this.segments = List.copyOf(segments);
    }

    public SchemaPath append(PathSegment segment) {
        List<PathSegment> path = new ArrayList<>(segments);
        path.add(Objects.requireNonNull(segment));
        return new SchemaPath(path);
    }

    public SchemaPath getRoot() {
        return new SchemaPath(List.of());
    }

    public SchemaPath getParent() {
        return segments.isEmpty() ? null : new SchemaPath(segments.subList(0, segments.size() - 1));
    }

    public List<PathSegment> getSegments() {
        return segments;
    }

    public PathSegment getLast() {
        return segments.isEmpty() ? null : segments.get(segments.size() - 1);
    }

    public int getDepth() {
        return segments.size();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof SchemaPath path && segments.equals(path.segments);
    }

    @Override
    public int hashCode() {
        return segments.hashCode();
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder();
        for (PathSegment segment : segments) {
            String piece = segment.toString();
            if (!text.isEmpty() && "[{<".indexOf(piece.charAt(0)) < 0) {
                text.append('.');
            }
            text.append(piece);
        }
        return text.toString();
    }
}
