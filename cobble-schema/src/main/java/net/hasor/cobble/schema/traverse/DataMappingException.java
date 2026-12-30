/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;

/** A conversion error at a JSON Pointer in the processed data. */
public final class DataMappingException extends IllegalArgumentException {
    private final String   path;
    private final Class<?> targetType;

    DataMappingException(String path, Class<?> targetType, String reason) {
        this(path, targetType, reason, null);
    }

    DataMappingException(String path, Class<?> targetType, String reason, Throwable cause) {
        super("#" + path + " -> " + targetType.getTypeName() + ": " + reason, cause);
        this.path = path;
        this.targetType = targetType;
    }

    /** Unprefixed JSON Pointer, empty for the root. */
    public String path() {
        return path;
    }

    public Class<?> targetType() {
        return targetType;
    }
}
