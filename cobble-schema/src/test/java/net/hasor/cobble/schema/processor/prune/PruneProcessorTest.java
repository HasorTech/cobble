/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.prune;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PruneProcessorTest {
    @Test
    void undeclaredPropertiesAreRemovedWithoutAnExplicitProhibition() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"name":{"type":"string"}}}
                """);
        VisitResult result = TreeTraverser.of(schema).visit(Map.of("name", "li", "extra", 1), new PruneProcessor());
        assertEquals(Map.of("name", "li"), result.data());
    }

    @Test
    void nestedPruningFollowsTheSchema() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"users":{"type":"array","items":{
                    "type":"object","properties":{"id":{"type":"integer"}},"required":["id"],"additionalProperties":false}}},
                 "required":["users"],"additionalProperties":false}
                """);
        var data = Map.of("users", List.of(Map.of("id", 1, "junk", true), Map.of("id", 2)));
        VisitResult result = TreeTraverser.of(schema).visit(data, new PruneProcessor());
        assertEquals(Map.of("users", List.of(Map.of("id", new java.math.BigDecimal(1)), Map.of("id", new java.math.BigDecimal(2)))), result.data());
    }

    @Test
    void pruningOnlyLooksAtDeclarationsAndLeavesValidationAndDefaultsAlone() {
        Schema schema = JsonSchemaProvider.read("""
                {"properties":{"age":{"type":"integer","minimum":18},"count":{"default":7}},
                 "required":["count"],"additionalProperties":true}
                """);
        var visitor = TreeTraverser.of(schema);
        var input = Map.of("age", "bad", "unknown", true);
        var prune = new PruneProcessor();
        var result = visitor.visit(input, prune);
        assertEquals(Map.of("age", "bad"), result.data());
        assertTrue(result.isValid());
        assertEquals(List.of("/unknown"), result.findings().stream().map(f -> f.path()).toList());
        assertEquals(2, input.size());
    }

    @Test
    void typedMapsPatternsAndAnyValuesAreDeclarations() {
        Schema schema = JsonSchemaProvider.read("""
                {"properties":{
                  "tags":{"type":"object","additionalProperties":{"type":"object","properties":{"ok":{}}}},
                  "payload":{}},
                 "patternProperties":{"^x-":{"type":"string"}}}
                """);
        var nested = List.of(Map.of("arbitrary", Map.of("key", true)));
        var input = Map.of("tags", Map.of("anyKey", Map.of("ok", true, "extra", false)), "payload", nested, "x-a", false, "other", true);
        var result = TreeTraverser.of(schema).visit(input, new PruneProcessor());
        assertEquals(Map.of("tags", Map.of("anyKey", Map.of("ok", true)), "payload", nested, "x-a", false), result.data());
        assertEquals(2, result.findings().size());
    }

    @Test
    void tuplesDropOnlyUndeclaredPositionsAndKeepTheOriginalPaths() {
        Schema schema = JsonSchemaProvider.read("""
                {"prefixItems":[{"type":"integer"},{}]}
                """);
        var nested = Map.of("child", true);
        var result = TreeTraverser.of(schema).visit(List.of("bad", nested, 3, 4), new PruneProcessor());
        assertEquals(List.of("bad", nested), result.data());
        assertEquals(List.of("/2", "/3"), result.findings().stream().map(f -> f.path()).toList());
    }

    @Test
    void fieldsDeclaredByEitherBranchAreKeptRegardlessOfTheCondition() {
        Schema schema = JsonSchemaProvider.read("""
                {"then":{"properties":{"yes":{}}},"else":{"properties":{"no":{}}},
                 "if":{"properties":{"key":{"const":true}}}}
                """);
        var visitor = TreeTraverser.of(schema);
        for (boolean key : List.of(true, false)) {
            var result = visitor.visit(Map.of("yes", true, "no", true, "key", key, "junk", 3), new PruneProcessor());
            assertEquals(Map.of("yes", true, "no", true, "key", key), result.data());
            assertEquals(List.of("/junk"), result.findings().stream().map(f -> f.path()).toList());
        }
    }

    @Test
    void pruneNeverEvaluatesBranchConstraints() {
        Schema schema = JsonSchemaProvider.read("""
                {"oneOf":[{"properties":{"a":{"type":"integer"}}},{"properties":{"b":{}}}]}
                """);
        var result = TreeTraverser.of(schema).visit(Map.of("a", "bad", "b", true, "unknown", 0), new PruneProcessor());
        assertEquals(Map.of("a", "bad", "b", true), result.data());
        assertTrue(result.isValid());
    }
}
