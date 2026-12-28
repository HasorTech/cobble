/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.jsonschema;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Everything that differs between JSON Schema publications is settled here, at read time. */
class JsonSchemaProviderTest {
    static boolean valid(Schema schema, Object data) {
        return TreeTraverser.of(schema).visit(data, ValidateProcessor.validate()).isValid();
    }

    @Test
    void olderDraftsAreRewrittenIntoTheSharedVocabulary() {
        Schema schema = JsonSchemaProvider.read("""
                {"$schema":"http://json-schema.org/draft-04/schema#",
                 "id":"https://example.org/order","definitions":{"Count":{"type":"integer","minimum":1}},
                 "required":["id"],"dependencies":{"card":["cvv"],"total":{"type":"number"}},
                 "properties":{
                   "id":{"type":"string","minLength":2},
                   "amount":{"type":"number","minimum":0,"exclusiveMinimum":true},
                   "tags":{"type":"array","items":[{"type":"string"},{"type":"integer"}],"additionalItems":false},
                   "count":{"$ref":"#/definitions/Count","title":"a count"}}}
                """, SchemaDraft.D04);
        var root = JsonSchemaProvider.toMap(schema);
        assertEquals("https://example.org/order", root.get("$id"));
        assertEquals(Map.of("card", List.of("cvv")), root.get("dependentRequired"));

        assertEquals(Map.of("total", Map.of("type", "number")), root.get("dependentSchemas"));
        var properties = (Map<?, ?>) root.get("properties");
        assertEquals(Map.of("type", "number", "exclusiveMinimum", BigDecimal.ZERO), properties.get("amount"));
        var tags = (Map<?, ?>) properties.get("tags");
        assertEquals(List.of(Map.of("type", "string"), Map.of("type", "integer")), tags.get("prefixItems"));
        assertEquals(Boolean.FALSE, tags.get("items"));
        // Before 2019-09 a reference replaces its node; nothing needs to be composed.
        assertEquals(Map.of("$ref", "#/definitions/Count", "title", "a count"), properties.get("count"));
        assertTrue(valid(schema, Map.of("id", "ok", "amount", 5, "tags", List.of("a", 1), "count", 3)));
        assertFalse(valid(schema, Map.of("id", "x", "amount", 5)));
        assertFalse(valid(schema, Map.of("id", "ok", "amount", 0)));
        assertFalse(valid(schema, Map.of("id", "ok", "amount", -1)));
        assertFalse(valid(schema, Map.of("id", "ok", "tags", List.of("a", 1, "extra"))));
        assertFalse(valid(schema, Map.of("id", "ok", "card", "x")));
        assertFalse(valid(schema, Map.of("id", "ok", "count", 0)));
    }

    @Test
    void aReferenceIntoAMovedDefinitionFollowsIt() {
        Schema legacy = JsonSchemaProvider.read("{\"items\":[{\"type\":\"integer\"},{\"$ref\":\"#/items/0\"}]}", SchemaDraft.D04);
        var prefix = (List<?>) JsonSchemaProvider.toMap(legacy).get("prefixItems");
        assertEquals("#/prefixItems/0", ((Map<?, ?>) prefix.get(1)).get("$ref"));
        Schema modern = JsonSchemaProvider.read("{\"prefixItems\":[{\"type\":\"integer\"},{\"$ref\":\"#/prefixItems/0\"}]}");
        assertEquals(JsonSchemaProvider.toValue(modern), JsonSchemaProvider.toValue(legacy));
        for (Schema schema : List.of(legacy, modern)) {
            assertTrue(valid(schema, List.of(1, 2)));
            assertFalse(valid(schema, List.of(1, "foo")));
        }
    }

    @Test
    void keywordsNextToAReferenceApplyOnlyFrom2019() {
        String rule = "{\"definitions\":{\"n\":{\"type\":\"number\"}},\"$ref\":\"#/definitions/n\",\"minimum\":2}";
        Schema draft06 = JsonSchemaProvider.read(rule, SchemaDraft.D06);
        assertTrue(valid(JsonSchemaProvider.read(JsonSchemaProvider.write(draft06)), 1));
        assertTrue(valid(draft06, 1));
        Schema draft2019 = JsonSchemaProvider.read(rule, SchemaDraft.D2019);
        assertEquals(List.of(Map.of("$ref", "#/definitions/n")), JsonSchemaProvider.toMap(draft2019).get("allOf"));
        assertFalse(valid(draft2019, 1));
        assertTrue(valid(draft2019, 3));
        // Definitions never assert, so a reference may keep them as neighbours.
        Schema definitions = JsonSchemaProvider.read("{\"$defs\":{\"a\":{\"type\":\"integer\"}},\"$ref\":\"#/$defs/a\"}");
        assertFalse(JsonSchemaProvider.toMap(definitions).containsKey("allOf"));
        assertTrue(valid(definitions, 1));
    }

    @Test
    void draftThreeCompilesIntoModernApplicators() {
        Schema schema = JsonSchemaProvider.read("""
                {"$schema":"http://json-schema.org/draft-03/schema#",
                 "properties":{
                   "name":{"type":"string","required":true,"minLength":2},
                   "kind":{"type":["string",{"type":"integer","minimum":1}]},
                   "score":{"type":"integer","divisibleBy":5,"maximum":100},
                   "flags":{"type":["any"]}},
                 "extends":{"properties":{"id":{"type":"string","required":true}}},
                 "disallow":["boolean"]}
                """, SchemaDraft.D03);
        var root = JsonSchemaProvider.toMap(schema);
        assertEquals(List.of("name"), root.get("required"));
        var properties = (Map<?, ?>) root.get("properties");
        assertEquals(Map.of("type", "string", "minLength", new BigDecimal(2)), properties.get("name"));
        assertEquals(Map.of("type", "integer", "multipleOf", new BigDecimal(5), "maximum", new BigDecimal(100)), properties.get("score"));
        assertEquals(Map.of(), properties.get("flags"));
        var kind = (Map<?, ?>) properties.get("kind");
        // type with a schema inside becomes an alternative next to the node's other keywords.
        assertEquals(List.of(Map.of("anyOf", List.of(Map.of("type", "string"), Map.of("type", "integer", "minimum", BigDecimal.ONE)))), kind.get("allOf"));
        assertTrue(valid(schema, Map.of("name", "ab", "kind", 2, "score", 10, "flags", true, "id", "i")));
        assertTrue(valid(schema, Map.of("name", "ab", "id", "i")));
        assertFalse(valid(schema, Map.of("kind", "x", "id", "i")));
        assertFalse(valid(schema, Map.of("name", "ab", "score", 7, "id", "i")));
        assertFalse(valid(schema, Map.of("name", "ab", "kind", true, "id", "i")));
        assertFalse(valid(schema, Map.of("name", "ab", "kind", 0, "id", "i")));
    }

    @Test
    void aDraftIsChosenPerDocumentAndNeverInheritedByAResource() {
        Schema request = JsonSchemaProvider.read("{\"$ref\":\"https://example.org/rule\"}");
        Schema legacy = JsonSchemaProvider.read("{\"const\":1}", SchemaDraft.D04);
        assertTrue(valid(JsonSchemaProvider.withResource(request, "https://example.org/rule", legacy), 2));
        assertFalse(valid(JsonSchemaProvider.withResource(request, "https://example.org/rule", JsonSchemaProvider.read("{\"const\":1}")), 2));
        Schema declared = JsonSchemaProvider.read("{\"$schema\":\"http://json-schema.org/draft-04/schema#\",\"const\":1}");
        assertTrue(valid(JsonSchemaProvider.withResource(request, "https://example.org/rule", declared), 2));
    }

    @Test
    void aVocabularyWithoutValidationOnlyAnnotates() {
        String dialect = "https://example.org/meta/no-validation";
        Map<String, Object> annotating = Map.of(dialect, Map.of("$vocabulary", Map.of("https://json-schema.org/draft/2020-12/vocab/core", true, "https://json-schema.org/draft/2020-12/vocab/applicator", true)));
        Schema schema = JsonSchemaProvider.read("""
                {"$schema":"https://example.org/meta/no-validation",
                 "required":["label"],"contains":{"type":"integer"},
                 "properties":{"badProperty":false,"numberProperty":{"minimum":10},"label":{"type":"string"}}}
                """, SchemaDraft.D2020, annotating);
        assertEquals(BigDecimal.ZERO, JsonSchemaProvider.toMap(schema).get("minContains"));
        assertTrue(valid(schema, Map.of("numberProperty", 1)));
        assertTrue(valid(schema, Map.of()));
        assertTrue(valid(schema, List.of("a")));
        assertFalse(valid(schema, Map.of("badProperty", "x")));
        Map<String, Object> asserting = Map.of(dialect, Map.of("$vocabulary", Map.of("https://json-schema.org/draft/2020-12/vocab/validation", true)));
        Schema strict = JsonSchemaProvider.read("{\"$schema\":\"https://example.org/meta/no-validation\",\"type\":\"number\"}", SchemaDraft.D2020, asserting);
        assertFalse(valid(strict, "text"));
    }

    @Test
    void writingEmitsTheSharedVocabularyAsJsonSchema202012() {
        Schema legacy = JsonSchemaProvider.read("""
                {"$schema":"http://json-schema.org/draft-04/schema#","items":[{"type":"integer"}],"additionalItems":false}
                """, SchemaDraft.D04);
        String json = JsonSchemaProvider.write(legacy);
        assertFalse(json.contains("$schema"));
        assertEquals(JsonSchemaProvider.toValue(legacy), JsonSchemaProvider.toValue(JsonSchemaProvider.read(json)));
        assertTrue(valid(JsonSchemaProvider.read(json), List.of(1)));
    }

    @Test
    void integersAreReadAlikeInEveryDraft() {
        for (SchemaDraft draft : SchemaDraft.values()) {
            assertTrue(valid(JsonSchemaProvider.read("{\"type\":\"integer\"}", draft), new BigDecimal("1.0")), draft.name());
            assertFalse(valid(JsonSchemaProvider.read("{\"type\":\"integer\"}", draft), new BigDecimal("1.5")), draft.name());
        }
    }

    @Test
    void dialectsAndMalformedDocuments() {
        assertEquals(SchemaDraft.D04, SchemaDraft.detect(Map.of("$schema", "http://json-schema.org/draft-04/schema#"), SchemaDraft.D2020));
        assertEquals(SchemaDraft.D2020, SchemaDraft.detect(Map.of("$schema", "https://example.org/unknown"), SchemaDraft.D2020));
        assertNull(SchemaDraft.of("https://example.org/unknown"));
        Map<SchemaDraft, String> releases = Map.of(SchemaDraft.D03, "3", SchemaDraft.D04, "4", SchemaDraft.D06, "6", SchemaDraft.D07, "7", SchemaDraft.D2019, "2019", SchemaDraft.D2020, "2020");
        releases.forEach((draft, release) -> {
            assertEquals(draft, SchemaDraft.of(draft.uri()));
            assertEquals(draft, SchemaDraft.ofVersion(release));
        });
        assertThrows(IllegalArgumentException.class, () -> JsonSchemaProvider.read("{\"minimum\":1,\"exclusiveMinimum\":\"yes\"}", SchemaDraft.D04));
        assertThrows(IllegalArgumentException.class, () -> JsonSchemaProvider.read("{\"allOf\":[]}", SchemaDraft.D2020));
        // A malformed structure position is rejected when read.
        assertThrows(IllegalArgumentException.class, () -> JsonSchemaProvider.read("{\"properties\":\"not an object\"}"));
        // The argument of a rule is judged by whoever applies it, so it fails when data is checked against it.
        Schema malformed = JsonSchemaProvider.read("{\"properties\":{\"a\":{\"maximum\":\"low\"}}}");
        assertThrows(IllegalArgumentException.class, () -> valid(malformed, Map.of("a", 1)));
    }

    @Test
    void annotationScopeTracksEvaluationAcrossBranches() {
        Schema schema = JsonSchemaProvider.read("""
                {"anyOf":[{"properties":{"a":true}},{"properties":{"b":{"type":"integer"}}}],"unevaluatedProperties":false}
                """);
        assertTrue(valid(schema, Map.of("a", true, "b", 1)));
        assertFalse(valid(schema, Map.of("a", true, "b", "bad")));
        assertFalse(valid(JsonSchemaProvider.read("""
                {"contains":{"type":"integer"},"unevaluatedItems":false}
                """), List.of(1, "x")));
    }

    @Test
    void aDocumentIsImmutableAndWritesItselfBack() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"number","multipleOf":0.1,"maximum":9007199254740993}
                """);
        assertThrows(UnsupportedOperationException.class, () -> JsonSchemaProvider.toMap(schema).clear());
        assertEquals(JsonSchemaProvider.write(schema), JsonSchemaProvider.write(JsonSchemaProvider.read(JsonSchemaProvider.write(schema))));
        assertTrue(valid(schema, new BigDecimal("0.3")));
        assertFalse(valid(schema, new BigDecimal("9007199254740993.1")));
        Schema strings = JsonSchemaProvider.read("{\"const\":\"😀\\n\\t\\\"\\\\\"}");
        assertEquals(JsonSchemaProvider.write(strings), JsonSchemaProvider.write(JsonSchemaProvider.read(JsonSchemaProvider.write(strings))));
        assertTrue(valid(strings, "😀\n\t\"\\"));
        for (String invalid : List.of("01", "[,]", "1e", "nullx", "{\"a\":1,\"a\":2}", "\"\\uZZZZ\"")) {
            assertThrows(IllegalArgumentException.class, () -> JsonSchemaProvider.read(invalid));
        }
    }

    @Test
    void rebasingLeavesLiteralReferencesAlone() {
        Schema schema = JsonSchemaProvider.read("""
                {"$defs":{"x":{"type":"number"}},"allOf":[{"$ref":"#/$defs/x"}],"examples":[{"$ref":"#"}]}
                """);
        assertTrue(TreeTraverser.of(schema).visitAt("#/$defs/x", 42, ValidateProcessor.validate()).isValid());
        var rebased = (Map<?, ?>) new JsonPointers().rewrite(JsonSchemaProvider.toValue(schema), ref -> "#/definitions/X" + ref.substring(1));
        assertEquals(List.of(Map.of("$ref", "#/definitions/X/$defs/x")), rebased.get("allOf"));
        assertEquals(List.of(Map.of("$ref", "#")), rebased.get("examples"));
    }
}
