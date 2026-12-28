/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.struct.types.UnionType;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Observers and transformers share events but have different capabilities. */
class ProcessorDispatchTest {
    @Test
    void observationNeverExecutesDeclaredRules() {
        BasicType text = new BasicType("Code", BasicType.STRING);
        text.addConstraint(new Constraint("pattern", "["));
        Structure variant = new Structure("Variant");
        variant.addProperty("code", text);
        Type root = new UnionType(new StructureType(variant), BasicType.INTEGER);
        List<String> events = new ArrayList<>();
        Processor observer = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                events.add(path);
                if (path.equals("/code")) {
                    assertSame(text, type);
                    assertEquals("[", ctx.constraints().get(0).getValue());
                }
            }
        };
        var result = TreeTraverser.of(root).visit(Map.of("code", "a"), TraversalMode.SCHEMA_ONLY, observer);
        assertEquals(List.of("", "/code"), events);
        assertTrue(result.findings().isEmpty());
    }

    @Test
    void allCandidatesRemainVisibleWithoutReplayingEvents() {
        Structure a = new Structure("A");
        a.addProperty("first", BasicType.INTEGER);
        Structure b = new Structure("B");
        b.addProperty("second", BasicType.INTEGER);
        Type selected = new StructureType(b);
        Type root = new UnionType(new StructureType(a), selected);
        List<String> events = new ArrayList<>();
        Processor observer = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                events.add(path);
            }
        };
        var input = new java.util.LinkedHashMap<String, Integer>();
        input.put("first", 1);
        input.put("second", 2);
        TreeTraverser.of(root).visit(input, TraversalMode.SCHEMA_ONLY, observer);
        assertEquals(List.of("", "/first", "/second"), events);
    }

    @Test
    void completionReceivesTheSelectedDefinitionAndFinalValueOnce() {
        Schema catalog = new Schema("example");
        catalog.addType("Code", BasicType.STRING);
        List<String> events = new ArrayList<>();
        Transformer replace = new Transformer() {
            @Override
            public void transform(Type type, Object value, String path, VisitContext ctx, Edits edits) {
                events.add("enter");
                edits.replace("new");
            }
        };
        ResultProcessor finish = (type, value, location, ctx) -> {
            events.add("finish");
            assertSame(BasicType.STRING, type);
            assertEquals("Code", location);
            assertEquals("new", value);
            assertEquals("old", ctx.rootInput());
            assertTrue(ctx.replaced());
            assertNull(ctx.parent());
            ctx.report(new Violation("", location, "test", "Reported by the test processor"));
        };
        var result = TreeTraverser.of(catalog).visitAt("Code", "old", finish, replace);
        assertEquals(List.of("enter", "finish"), events);
        assertEquals("new", result.data());
        assertFalse(result.isValid());
        assertEquals(1, result.findings().size());
    }

    @Test
    void originalInputIsSharedAcrossNestedEventsAndIsolatedBetweenVisits() {
        JsonTraverser traverser = JsonTraverser.of(BasicType.STRING);
        String json = "{\"items\":[1]}";
        List<String> paths = new ArrayList<>();
        ResultProcessor nested = (type, value, reference, ctx) -> {
            assertNull(ctx.rootInput());
            assertNull(value);
        };
        Processor observer = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                assertSame(json, ctx.rootInput());
                paths.add(path);
                if (path.equals("/items/0")) {
                    traverser.visit(null, nested);
                    assertSame(json, ctx.rootInput());
                    assertSame(json, ctx.parent().rootInput());
                    assertInstanceOf(Number.class, value);
                }
            }
        };
        ResultProcessor finish = (type, value, reference, ctx) -> {
            assertSame(json, ctx.rootInput());
            assertInstanceOf(Map.class, value);
        };
        traverser.visit(json, observer, finish);
        assertEquals(List.of("", "/items", "/items/0"), paths);
    }

    @Test
    void readOnlyObserversCannotSkipValidationOrUseExpiredEdits() {
        Structure row = new Structure("Row");
        row.addProperty("x", BasicType.INTEGER);
        var visitor = TreeTraverser.of(new StructureType(row));
        List<Transformer.Edits> saved = new ArrayList<>();
        Transformer transform = (at, value, path, ctx, edits) -> saved.add(edits);
        Processor observer = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                assertFalse(ctx instanceof Transformer.Edits);
                if ("/x".equals(path)) {
                    assertThrows(IllegalStateException.class, () -> saved.get(1).drop());
                    assertThrows(IllegalStateException.class, () -> saved.get(1).replace(1));
                }
            }

            @Override
            public void processed(Type type, Object value, String path, VisitContext ctx) {
                if (value instanceof Map<?, ?> data) {
                    assertThrows(UnsupportedOperationException.class, () -> data.remove("x"));
                }
            }
        };
        var bad = Map.of("x", "bad");
        var result = visitor.visit(bad, transform, observer, ValidateProcessor.validate());
        assertEquals(bad, result.data());
        assertEquals("/x", result.firstError().path());
    }
}
