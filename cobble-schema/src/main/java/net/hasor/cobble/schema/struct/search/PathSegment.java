/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.struct.search;
import java.util.Objects;

public class PathSegment {
    private final PathKind kind;
    private final String   name;
    private final int      index;

    public PathSegment(PathKind kind, String name, int index) {
        this.kind = Objects.requireNonNull(kind, "kind");
        this.name = name;
        this.index = index;
        boolean indexed = switch (kind) {
            case PROPERTY, ELEMENT, MAP_KEY, MAP_VALUE, RETURN, UNDERLYING -> false;
            default -> true;
        };
        if ((kind == PathKind.PROPERTY) == (name == null) || (indexed ? index < 0 : index != -1)) {
            throw new IllegalArgumentException("Invalid path segment for " + kind);
        }
    }

    public PathKind getKind() {
        return kind;
    }

    public String getName() {
        return name;
    }

    public int getIndex() {
        return index;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof PathSegment other && kind == other.kind && index == other.index && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, name, index);
    }

    @Override
    public String toString() {
        return switch (kind) {
            case PROPERTY -> name.matches("[\\p{L}\\p{N}_]+") ? name : "[\"" + name.replace("\\", "\\\\").replace("\"", "\\\"") + "\"]";
            case ELEMENT -> "[]";
            case MAP_KEY -> "{key}";
            case MAP_VALUE -> "{}";
            case BRANCH -> "<" + index + ">";
            case GLOBAL_FUNCTION -> "@global[" + index + "]";
            case FUNCTION -> "@fn[" + index + "]";
            case PARAMETER -> "@arg[" + index + "]";
            case RETURN -> "@return";
            case CONSTRAINT -> "@constraint[" + index + "]";
            case ENUM_ELEMENT -> "@enum[" + index + "]";
            case UNDERLYING -> "@base";
        };
    }
}
