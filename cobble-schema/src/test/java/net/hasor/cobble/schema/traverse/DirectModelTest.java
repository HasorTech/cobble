/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.*;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DirectModelTest {
    @Test
    void eachVisitReadsTheCurrentModel() {
        Schema schema = new Schema("Live");
        Structure row = new Structure("Row");
        schema.setRootType(row);
        var visitor = TreeTraverser.of(schema);
        assertTrue(visitor.visit(Map.of(), ValidateProcessor.validate()).isValid());
        Property id = row.addProperty("id", BasicType.INTEGER);
        id.setRequired(true);
        assertFalse(visitor.visit(Map.of(), ValidateProcessor.validate()).isValid());
        assertTrue(visitor.visit(Map.of("id", 2), ValidateProcessor.validate()).isValid());
        schema.setRootType(BasicType.STRING);
        assertFalse(visitor.visit(Map.of("id", 2), ValidateProcessor.validate()).isValid());
        assertTrue(visitor.visit("hello", ValidateProcessor.validate()).isValid());
    }

    @Test
    void reusedStructureRetainsDynamicChildrenAndProhibitions() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"id":{"type":"integer"}},
                 "patternProperties":{"^x":{"type":"string"}},"additionalProperties":false}
                """);
        assertEquals(StructureType.class, schema.getRootType().getClass());
        Structure row = ((StructureType) schema.getRootType()).getStructure();
        Type reused = new StructureType(row);
        Type exported = JsonSchemaProvider.read(JsonSchemaProvider.write(reused)).getRootType();
        for (Type root : List.of(reused, exported)) {
            Structure owner = ((StructureType) root).getStructure();
            Constraint rule = owner.getConstraints("patternProperties").get(0);
            Type child = (Type) ((Map<?, ?>) rule.getValue()).get("^x");
            assertTrue(child.isFrozen());
            Trace trace = new Trace();
            var visitor = TreeTraverser.of(root);
            var input = Map.of("x1", "ok", "extra", 0);
            visitor.visit(input, TraversalMode.SCHEMA_ONLY, trace);
            assertEquals(Map.of("", root, "/x1", child), trace.types);
            assertFalse(visitor.visit(input, ValidateProcessor.validate()).isValid());
            assertFalse(visitor.visit(Map.of("x1", 0), ValidateProcessor.validate()).isValid());
            assertEquals(Map.of("x1", "ok"), visitor.visit(input, PruneProcessor.prune()).data());
        }
    }

    @Test
    void constraintChildrenParticipateInSearchFreezeAndTraversal() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","if":{"required":["flag"]},
                 "then":{"properties":{"a":{"type":"integer"}}},
                 "else":{"properties":{"b":{"prefixItems":[{"properties":{"nested":{"type":"integer"}}}]}}}}
                """);
        for (String field : List.of("a", "b", "nested")) {
            var hit = schema.findProperty(field).get(0);
            assertTrue(hit.getTarget().isFrozen());
            assertSame(hit.getTarget(), schema.getProperty(hit.getPath()));
        }
        var data = Map.of("a", 1, "b", List.of(Map.of("nested", 3)), "unrelated", 5);
        var visitor = TreeTraverser.of(schema);
        Trace all = new Trace();
        visitor.visit(data, TraversalMode.SCHEMA_ONLY, all);
        assertEquals(Set.of("", "/a", "/b", "/b/0", "/b/0/nested"), all.types.keySet());
        Trace selected = new Trace();
        visitor.visit(data, TraversalMode.SCHEMA_ONLY, selected, ValidateProcessor.validate());
        assertEquals(all.types, selected.types);
    }

    @Test
    void extractedTypeResolvesCatalogEntriesByIdentity() {
        Schema schema = JsonSchemaProvider.read("""
                {"$defs":{"Id":{"type":"integer"}},"type":"object","properties":{"id":{"$ref":"#/$defs/Id"}}}
                """);
        var visitor = TreeTraverser.of(schema.getRootType());
        Trace trace = new Trace();
        visitor.visitAt("#/$defs/Id", 12, trace);
        assertSame(schema.getProperty("id").getType(), trace.types.get(""));
        assertFalse(visitor.visitAt("#/$defs/Id", "bad", ValidateProcessor.validate()).isValid());
    }

    @Test
    void constraintsFollowTheirObjectOrArrayInATypeList() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":["object","array","null"],"properties":{"id":{"type":"integer"}},
                 "additionalProperties":false,"prefixItems":[{"type":"string"}],"items":false}
                """);
        var visitor = TreeTraverser.of(schema);
        assertTrue(visitor.visit(Map.of("id", 1), ValidateProcessor.validate()).isValid());
        assertFalse(visitor.visit(Map.of("x", 1), ValidateProcessor.validate()).isValid());
        assertTrue(visitor.visit(List.of("a"), ValidateProcessor.validate()).isValid());
        assertFalse(visitor.visit(List.of("a", 2), ValidateProcessor.validate()).isValid());
    }

    @Test
    void explicitSubschemaArgumentsWorkBeforeAndAfterExport() {
        Structure row = new Structure("Row");
        row.addConstraint(new Constraint("patternProperties", Map.of("^x", BasicType.INTEGER)));
        row.addConstraint(new Constraint("additionalProperties", BasicType.STRING));
        Type original = new StructureType(row);
        for (Type type : List.of(original, JsonSchemaProvider.read(JsonSchemaProvider.write(original)).getRootType())) {
            var visitor = TreeTraverser.of(type);
            assertTrue(visitor.visit(Map.of("x", 1, "a", "ok"), ValidateProcessor.validate()).isValid());
            assertFalse(visitor.visit(Map.of("x", "bad"), ValidateProcessor.validate()).isValid());
            assertFalse(visitor.visit(Map.of("a", 1), ValidateProcessor.validate()).isValid());
        }
    }

    @Test
    void modelPathAndProviderAddressAreIndependent() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":["null","object"],"properties":{"x":{"type":"integer"}}}
                """);
        var observer = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                if ("/x".equals(path)) {
                    assertEquals("@constraint[0]<1>.x", ctx.location().toString());
                    assertSame(ctx.property(), schema.getProperty(ctx.location()));
                    assertEquals("#/properties/x", type.getResolver().location(type));
                }
            }
        };
        TreeTraverser.of(schema).visit(Map.of("x", 2), observer, ValidateProcessor.validate());
        var result = TreeTraverser.of(schema.getProperty("@constraint[0]<1>.x").getType()).visit("bad", ValidateProcessor.validate());
        assertEquals("#/properties/x", ((Violation) result.firstError()).schemaLocation());
    }

    @Test
    void dynamicFieldAndTupleLocationsRoundTripThroughModelSearch() {
        Schema schema = JsonSchemaProvider.read("""
                {"patternProperties":{"^x/":{"prefixItems":[{"properties":{"id":{"type":"integer"}}}]}}}
                """);
        List<String> seen = new ArrayList<>();
        var observer = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                if (ctx.property() != null) {
                    seen.add(path);
                    assertSame(ctx.property(), schema.getProperty(ctx.location()));
                    assertEquals(schema.findProperty("id").get(0).getPath(), ctx.location());
                }
            }
        };
        TreeTraverser.of(schema).visit(Map.of("x/a", List.of(Map.of("id", 1))), TraversalMode.SCHEMA_ONLY, observer);
        assertEquals(List.of("/x~1a/0/id"), seen);
    }

    @Test
    void openArrayDiffersFromExplicitAnyElementDeclaration() {
        for (Object element : List.of(true, Map.of())) {
            Trace trace = new Trace();
            Schema schema = JsonSchemaProvider.read(Map.of("type", "array", "items", element));
            TreeTraverser.of(schema).visit(List.of(1), TraversalMode.SCHEMA_ONLY, trace);
            assertEquals(Set.of("", "/0"), trace.types.keySet());
        }
        Trace trace = new Trace();
        TreeTraverser.of(JsonSchemaProvider.read(Map.of("type", "array"))).visit(List.of(1), TraversalMode.SCHEMA_ONLY, trace);
        assertEquals(Set.of(""), trace.types.keySet());
    }

    @Test
    void unusedCandidatesDoNotRequireResourcesOrExpandCycles() {
        for (String reference : List.of("#", "https://example.org/unbound")) {
            Schema schema = JsonSchemaProvider.read(Map.of("if", Map.of("required", List.of("flag")), "then", Map.of("$ref", reference)));
            var visitor = TreeTraverser.of(schema);
            assertTrue(visitor.visit(Map.of(), ValidateProcessor.validate()).isValid());
            assertThrows(IllegalArgumentException.class, () -> visitor.visit(Map.of("flag", true), ValidateProcessor.validate()));
        }
    }

    private static class Trace implements Processor {
        private final Map<String, Type> types = new LinkedHashMap<>();

        @Override
        public void enter(Type type, Object value, String path, VisitContext ctx) {
            types.put(path, type);
        }
    }
}
