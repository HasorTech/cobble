/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.validate;
import java.util.Arrays;
import net.hasor.cobble.schema.traverse.Finding;

/**
 * A finding reported by a processor when data violates a declaration.
 * Carries the data path, declaration location and reason for the failure.
 */
public final class Violation implements Finding {
    private final String   path;
    private final String   schemaLocation;
    private final String   keyword;
    private final String   message;
    private final Object[] args;

    public Violation(String path, String schemaLocation, String keyword, String message, Object... args) {
        this.path = path;
        this.schemaLocation = schemaLocation;
        this.keyword = keyword;
        this.message = message;
        this.args = args == null ? new Object[0] : args;
    }

    @Override
    public String kind() {
        return "violation";
    }

    @Override
    public boolean isError() {
        return true;
    }

    @Override
    public String path() {
        return this.path;
    }

    /** Source address or model path, or null for a constraint outside the schema. */
    public String schemaLocation() {
        return this.schemaLocation;
    }

    /** The constraint keyword that rejected the value. */
    public String keyword() {
        return this.keyword;
    }

    @Override
    public String message() {
        return this.message;
    }

    @Override
    public Object[] args() {
        return this.args;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Violation that && path.equals(that.path) && java.util.Objects.equals(schemaLocation, that.schemaLocation) && keyword.equals(that.keyword) && message.equals(that.message) && Arrays.equals(args, that.args);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(path, keyword, message);
    }

    @Override
    public String toString() {
        return "#" + path + " [" + keyword + "] " + text();
    }
}
