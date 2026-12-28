/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.*;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;
import net.hasor.cobble.schema.traverse.yml.YmlTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TraversalModeTest {
    private final String    data = """
            {"id":1,"extra":{"tags":[null,{"a/b~c":true}]}}
            """;
    private final Structure row  = new Structure("Row");
    private final Property  id   = row.addProperty("id", BasicType.INTEGER);
    private final Type      root = new StructureType(row);

    @Test
    void fullWalkFollowsTheDataAndClearsMissingDeclarations() {
        Trace trace = new Trace();
        JsonTraverser.of(root).visit(data, trace);
        assertEquals(List.of("", "/id", "/extra", "/extra/tags", "/extra/tags/0", "/extra/tags/1", "/extra/tags/1/a~1b~0c"), trace.entered);
        assertEquals(List.of("/id", "/extra/tags/0", "/extra/tags/1/a~1b~0c", "/extra/tags/1", "/extra/tags", "/extra", ""), trace.left);
        assertEquals(List.of("/id", "/extra", "/extra/tags", "/extra/tags/1/a~1b~0c"), trace.fields);
        assertEquals(List.of("/extra/tags/0", "/extra/tags/1"), trace.items);
        assertSame(root, trace.types.get(""));
        assertSame(BasicType.INTEGER, trace.types.get("/id"));
        assertSame(id, trace.properties.get("/id"));
        assertSame(row, trace.objects.get(""));
        assertNull(trace.objects.get("/extra"));
        assertEquals(List.of("/extra/tags"), trace.arrays);
        for (String path : trace.entered.subList(2, trace.entered.size())) {
            assertNull(trace.types.get(path));
            assertNull(trace.locations.get(path));
            assertNull(trace.properties.get(path));
        }
    }

    @Test
    void schemaOnlySuppressesUnknownFieldAndItemEventsWithoutPruning() {
        var visitor = JsonTraverser.of(root);
        Trace trace = new Trace();
        VisitResult result = visitor.visit(data, TraversalMode.SCHEMA_ONLY, trace, PruneProcessor.prune());
        assertEquals(List.of("", "/id"), trace.entered);
        assertEquals(List.of("/id"), trace.fields);
        assertTrue(trace.items.isEmpty());
        assertEquals(visitor.visit(data).data(), result.data());

        Schema tuple = JsonSchemaProvider.read("""
                {"type":"array","prefixItems":[{"type":"integer"}]}
                """);
        trace = new Trace();
        var input = List.of(1, Map.of("x", 2));
        var array = TreeTraverser.of(tuple);
        assertEquals(array.visit(input).data(), array.visit(input, TraversalMode.SCHEMA_ONLY, trace, PruneProcessor.prune()).data());
        assertEquals(List.of("", "/0"), trace.entered);
        assertEquals(List.of("/0"), trace.items);
    }

    @Test
    void mapKeysAreNotSeparateDataValuesAndAnyStopsAtItsOwnBoundary() {
        var visitor = TreeTraverser.of(new MapType(BasicType.STRING, new AnyType()));
        var input = Map.of("x", List.of(Map.of("y", 3)));
        Trace trace = new Trace();
        visitor.visit(input, TraversalMode.FULL, trace);
        assertEquals(List.of("", "/x", "/x/0", "/x/0/y"), trace.entered);
        assertInstanceOf(AnyType.class, trace.types.get("/x"));
        assertNull(trace.properties.get("/x"));
        trace = new Trace();
        visitor.visit(input, TraversalMode.SCHEMA_ONLY, trace);
        assertEquals(List.of("", "/x"), trace.entered);
    }

    @Test
    void typeMismatchStillWalksActualContainersAndReportsTheDeclaredType() {
        var visitor = TreeTraverser.of(root);
        var input = Map.of("id", List.of(Map.of("value", 5)));
        Trace trace = new Trace();
        assertFalse(visitor.visit(input, TraversalMode.FULL, trace, ValidateProcessor.validate()).isValid());
        assertEquals(List.of("", "/id", "/id/0", "/id/0/value"), trace.entered);
        assertSame(BasicType.INTEGER, trace.types.get("/id"));
        assertNull(trace.types.get("/id/0"));
        trace = new Trace();
        assertFalse(visitor.visit(input, TraversalMode.SCHEMA_ONLY, trace, ValidateProcessor.validate()).isValid());
        assertEquals(List.of("", "/id"), trace.entered);
    }

    @Test
    void referencesAndDynamicDeclarationsAreFollowedInBothModes() {
        var visitor = JsonTraverser.of(JsonSchemaProvider.read("""
                {"$defs":{"Row":{"type":"object","properties":{"id":{"type":"integer"}},
                  "patternProperties":{"^x":{"type":"string"}},"additionalProperties":{"type":"boolean"}}}}
                """));
        for (TraversalMode mode : TraversalMode.values()) {
            Trace trace = new Trace();
            visitor.visitAt("#/$defs/Row", """
                    {"id":1,"x1":"value","active":true}
                    """, mode, trace);
            assertEquals(List.of("", "/id", "/x1", "/active"), trace.entered);
            assertEquals("id", trace.locations.get("/id"));
            assertSame(BasicType.STRING, ((BasicType) trace.types.get("/x1")).getPrimitive());
            assertSame(BasicType.BOOLEAN, ((BasicType) trace.types.get("/active")).getPrimitive());
            assertNull(trace.properties.get("/active"));
        }
    }

    @Test
    void branchTrialsAndOverlappingDeclarationsDoNotDuplicateCallbacks() {
        Schema schema = JsonSchemaProvider.read("""
                {"anyOf":[{"type":"object","properties":{"a":{"type":"integer"}},"required":["a"]},
                          {"type":"object","properties":{"b":{"type":"string"}},"required":["b"]},
                          {"type":"object","properties":{"other":{"type":"integer"}},"required":["absent"]}],
                 "allOf":[{"properties":{"a":{"minimum":1}}}],"propertyNames":{"type":"string"}}
                """);
        Trace trace = new Trace();
        var result = JsonTraverser.of(schema).visit("""
                {"a":1,"b":"s","other":2}
                """, TraversalMode.SCHEMA_ONLY, trace, ValidateProcessor.validate());
        assertTrue(result.isValid());
        assertEquals(List.of("", "/a", "/b", "/other"), trace.entered);
        assertEquals(List.of("/a", "/b", "/other"), trace.fields);
    }

    @Test
    void traversalModeDoesNotDisableExplicitProhibitions() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"id":{"type":"integer"}},"additionalProperties":false}
                """);
        var visitor = JsonTraverser.of(schema);
        for (TraversalMode mode : TraversalMode.values()) {
            Trace trace = new Trace();
            VisitResult result = visitor.visit(data, mode, trace, ValidateProcessor.validate());
            assertFalse(result.isValid());
            assertEquals("/extra", result.findings().get(0).path());
            assertEquals(mode == TraversalMode.FULL, trace.entered.contains("/extra/tags/0"));
        }
        VisitResult pruned = visitor.visit(data, TraversalMode.FULL, PruneProcessor.prune(), ValidateProcessor.validate());
        assertTrue(pruned.isValid());
        assertEquals(Set.of("id"), ((Map<?, ?>) pruned.data()).keySet());
    }

    @Test
    void transformationsOnUnboundValuesAreLocalToTheSelectedPath() {
        var visitor = JsonTraverser.of(root);
        Transformer transformer = new Transformer() {
            @Override
            public void transform(Type at, Object value, String path, VisitContext ctx, Edits edits) {
                if (path.equals("/extra/tags/0")) {
                    edits.replace("filled");
                }
                if (path.equals("/extra/tags/1")) {
                    edits.drop();
                }
            }
        };
        var result = visitor.visit(data, TraversalMode.FULL, transformer);
        assertEquals(Map.of("tags", List.of("filled")), ((Map<?, ?>) result.data()).get("extra"));
        assertEquals(visitor.visit(data).data(), visitor.visit(data, TraversalMode.SCHEMA_ONLY, transformer).data());
    }

    @Test
    void formatAdaptersShareTheSameScopeRules() {
        Map<Traverser, Object> inputs = Map.of(TreeTraverser.of(root), Map.of("extra", Map.of("value", "abc")), JsonTraverser.of(root), "{\"extra\":{\"value\":\"abc\"}}", XmlTraverser.of(root), "<row><extra><value>abc</value></extra></row>", YmlTraverser.of(root), "extra: {value: abc}", BeanTraverser.of(root), new Bean());
        inputs.forEach((visitor, input) -> {
            Trace full = new Trace();
            Trace declared = new Trace();
            var result = visitor.visit(input, TraversalMode.FULL, full);
            assertEquals(result.data(), visitor.visit(input, TraversalMode.SCHEMA_ONLY, declared).data());
            assertEquals(List.of("", "/extra", "/extra/value"), full.entered);
            assertEquals(List.of(""), declared.entered);
        });
    }

    @Test
    void namedCatalogEntryControlsXmlConversionAndBinding() {
        Schema catalog = new Schema("Catalog");
        catalog.addStructure(row);
        var visitor = XmlTraverser.of(catalog.freeze());
        Trace trace = new Trace();
        var result = visitor.visitAt("Row", "<row><id>2</id><extra>x</extra></row>", TraversalMode.SCHEMA_ONLY, trace, ValidateProcessor.validate());
        assertTrue(result.isValid());
        assertEquals(List.of("", "/id"), trace.entered);
        assertSame(id, trace.properties.get("/id"));
        assertEquals(new java.math.BigDecimal(2), ((Map<?, ?>) result.data()).get("id"));
        assertThrows(IllegalArgumentException.class, () -> visitor.visit("<row/>"));
        assertThrows(IllegalArgumentException.class, () -> visitor.visitAt("missing", "<row/>"));
    }

    @Test
    void recursiveDefinitionsReusePropertiesWhileDataPathsRemainDistinct() {
        Schema model = JsonSchemaProvider.read("""
                {"$defs":{"Node":{"type":"object","properties":{
                  "next":{"$ref":"#/$defs/Node"},"id":{"type":"integer"}}}},"$ref":"#/$defs/Node"}
                """);
        Trace trace = new Trace();
        JsonTraverser.of(model).visit("""
                {"id":1,"next":{"id":2,"extra":true,"next":{"id":3}}}
                """, TraversalMode.SCHEMA_ONLY, trace);
        assertEquals(List.of("", "/id", "/next", "/next/id", "/next/next", "/next/next/id"), trace.entered);
        assertSame(model.getProperty("id"), trace.properties.get("/next/next/id"));
        assertSame(trace.types.get(""), trace.types.get("/next"));
    }

    @Test
    void replacingDataPrecedesValidationAndSkipsDescendants() {
        Transformer replace = new Transformer() {
            @Override
            public void transform(Type at, Object value, String path, VisitContext ctx, Edits edits) {
                if (path.equals("/id")) {
                    edits.replace(12);
                }
            }
        };
        Trace trace = new Trace();
        var result = TreeTraverser.of(root).visit(Map.of("id", List.of("bad")), ValidateProcessor.validate(), replace, trace);
        assertTrue(result.isValid());
        assertEquals(List.of("", "/id"), trace.entered);
        assertEquals(Map.of("id", new java.math.BigDecimal(12)), result.data());
    }

    public static class Bean {
        public Map<String, String> getExtra() {
            return Map.of("value", "abc");
        }
    }

    private static class Trace implements Processor {
        final List<String>           entered    = new ArrayList<>();
        final List<String>           left       = new ArrayList<>();
        final List<String>           fields     = new ArrayList<>();
        final List<String>           items      = new ArrayList<>();
        final List<String>           arrays     = new ArrayList<>();
        final Map<String, Structure> objects    = new HashMap<>();
        final Map<String, Type>      types      = new HashMap<>();
        final Map<String, Property>  properties = new HashMap<>();
        final Map<String, String>    locations  = new HashMap<>();

        @Override
        public void enter(Type at, Object value, String path, VisitContext ctx) {
            entered.add(path);
            assertSame(at, ctx.type());
            types.put(path, at);
            properties.put(path, ctx.property());
            locations.put(path, Objects.toString(ctx.location(), null));
            if (at == null) {
                assertTrue(ctx.constraints().isEmpty());
            }
        }

        @Override
        public void object(Structure at, Object value, String path, VisitContext ctx) {
            objects.put(path, at);
        }

        @Override
        public void property(String name, Structure owner, Property declared, String path, VisitContext ctx) {
            fields.add(path);
            assertSame(declared, ctx.property());
        }

        @Override
        public void array(ArrayType at, String path, VisitContext ctx) {
            arrays.add(path);
        }

        @Override
        public void item(int index, Type declared, String path, VisitContext ctx) {
            items.add(path);
            assertSame(declared, ctx.type());
        }

        @Override
        public void leave(Type at, Object value, String path, VisitContext ctx) {
            left.add(path);
            assertSame(types.get(path), at);
        }
    }
}
