/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;

/**
 * Unified record collected while traversing data. The library only ever handles this
 * interface; concrete message classes belong to the processor that raised them and may
 * carry extra structured fields. Processing the collected list is up to the caller.
 */
public interface Finding {
    /** Processors decide whether the reported outcome is an error. */
    default boolean isError() {
        return false;
    }

    /** Type marker raised by the processor that produced this finding. */
    String kind();

    /** Data location as JSON Pointer, empty string at the root. */
    String path();

    /** Message template in English with "{0}" style placeholders; arguments rendered by {@link #text()}. */
    String message();

    /** Ordered template arguments, never null. */
    Object[] args();

    /** Render the template with its arguments (default English text, locale stable). */
    default String text() {
        String rendered = message();
        Object[] arguments = args();
        for (int i = 0; i < arguments.length; i++) {
            rendered = rendered.replace("{" + i + "}", String.valueOf(arguments[i]));
        }
        return rendered;
    }
}
