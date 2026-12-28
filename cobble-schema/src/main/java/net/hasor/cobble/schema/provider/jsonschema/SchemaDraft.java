/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;

/**
 * JSON Schema publications this provider reads. A draft names a keyword spelling and a set
 * of semantics; {@link DialectCompiler} turns any of them into the structure vocabulary.
 */
public enum SchemaDraft {
    D03,
    D04,
    D06,
    D07,
    D2019,
    D2020;

    /** Draft declared by a document, or {@code fallback} when it declares none or an unknown one. */
    public static SchemaDraft detect(Object document, SchemaDraft fallback) {
        SchemaDraft detected = of(document instanceof java.util.Map<?, ?> map ? map.get("$schema") : null);
        return detected == null ? fallback : detected;
    }

    /** Draft named by a {@code $schema} URI, or null when the URI is not a known publication. */
    public static SchemaDraft of(Object uri) {
        if (!(uri instanceof String text) || text.isEmpty()) {
            return null;
        }
        String name = text.endsWith("#") ? text.substring(0, text.length() - 1) : text;
        return switch (name.replaceFirst("^https://", "http://")) {
            case "http://json-schema.org/draft-03/schema" -> D03;
            case "http://json-schema.org/draft-04/schema" -> D04;
            case "http://json-schema.org/draft-06/schema" -> D06;
            case "http://json-schema.org/draft-07/schema" -> D07;
            case "http://json-schema.org/draft/2019-09/schema" -> D2019;
            case "http://json-schema.org/draft/2020-12/schema" -> D2020;
            default -> null;
        };
    }

    /** {@code $id}, dependent keywords and tuple-less {@code items} arrived in 2019-09. */
    public boolean before2019() {
        return compareTo(D07) <= 0;
    }

    /** {@code $id}, {@code const}, {@code contains} and numeric exclusive bounds arrived in draft-06. */
    public boolean beforeDraftSix() {
        return this == D03 || this == D04;
    }

    /** The canonical {@code $schema} URI of this publication. */
    public String uri() {
        return switch (this) {
            case D03 -> "http://json-schema.org/draft-03/schema#";
            case D04 -> "http://json-schema.org/draft-04/schema#";
            case D06 -> "http://json-schema.org/draft-06/schema#";
            case D07 -> "http://json-schema.org/draft-07/schema#";
            case D2019 -> "https://json-schema.org/draft/2019-09/schema";
            case D2020 -> "https://json-schema.org/draft/2020-12/schema";
        };
    }

    /** The publication a test-suite version label refers to, such as {@code "4"} or {@code "2020"}. */
    public static SchemaDraft ofVersion(String version) {
        return switch (version) {
            case "3" -> D03;
            case "4" -> D04;
            case "6" -> D06;
            case "7" -> D07;
            case "2019" -> D2019;
            case "2020" -> D2020;
            default -> throw new IllegalArgumentException("Unknown JSON Schema version " + version);
        };
    }
}
