/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.util.List;
import java.util.Set;

class JsonKeywords {
    static final Set<String>  SOURCE_ONLY      = Set.of("prefixItems", "patternProperties", "dependentSchemas", "contains", "unevaluatedProperties", "unevaluatedItems", "not", "if", "$recursiveRef", "$dynamicRef");
    static final Set<String>  KINDS            = Set.of("string", "null", "boolean", "integer", "number", "array", "object");
    /** Keywords that hold named subschemas. */
    static final Set<String>  GROUPS           = Set.of("properties", "patternProperties", "$defs", "definitions", "dependentSchemas");
    /** Keywords under which named definitions live. */
    static final Set<String>  DEFINITIONS      = Set.of("$defs", "definitions");
    /** Keywords that hold one subschema. */
    static final Set<String>  SINGLES          = Set.of("items", "additionalProperties", "propertyNames", "contains", "not", "if", "then", "else", "unevaluatedProperties", "unevaluatedItems", "contentSchema");
    /** Keywords that list subschemas. */
    static final Set<String>  SEQUENCES        = Set.of("allOf", "anyOf", "oneOf", "prefixItems");
    static final List<String> REFERENCES       = List.of("$ref", "$dynamicRef", "$recursiveRef");
    /** Keywords through which a type composes key/value members. A type carrying one of them is a structure. */
    static final Set<String>  MEMBERS          = Set.of("properties", "patternProperties", "dependentSchemas", "additionalProperties", "propertyNames", "unevaluatedProperties", "required");
    /** Keywords through which a type composes array elements. */
    static final Set<String>  ELEMENTS         = Set.of("items", "prefixItems", "contains", "unevaluatedItems");
    /** Keywords that say what a type is rather than what it carries: its kind, its name, its references. */
    static final Set<String>  IDENTITY         = Set.of("type", "$id", "$anchor", "$dynamicAnchor", "$recursiveAnchor", "$ref", "$dynamicRef", "$recursiveRef", "$schema", "required");
    /** Keywords that document a type without saying anything about the data. */
    static final Set<String>  METADATA         = Set.of("title", "description", "default", "examples", "deprecated", "readOnly", "writeOnly", "$comment", "format", "contentEncoding", "contentMediaType");
    /** Provider extension keys. */
    static final String       ATTRIBUTES       = "$attributes";   // a type's set
    static final String       STRUCTURE_ATTRS  = "$structure";    // a structure's own set
    static final String       MEMBER_ATTRS     = "$member";       // a member's own set
    static final String       CONSTRAINT_ATTRS = "$constraint";   // a rule's own set

    static final Set<String> EXTENSIONS = Set.of(ATTRIBUTES, STRUCTURE_ATTRS, MEMBER_ATTRS, CONSTRAINT_ATTRS, "$document", "$rules", "$collection", "$basic", "$enumElements", "$mapKey", "$catalog", "$primitive", "$model", "$documentDescription", "$structureDescription", "$memberDescription");
}
