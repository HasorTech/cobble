/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import net.hasor.cobble.schema.processor.defaults.DefaultProcessor;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;
import net.hasor.cobble.schema.traverse.yml.YmlTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NodeSourceTest {
    static class User {
        final List<String> calls    = new ArrayList<>();
        final Detail       detail   = new Detail();
        final LocalDate    birthday = LocalDate.of(2000, 2, 29);

        public Detail getDetail() {
            calls.add("detail");
            return detail;
        }

        public LocalDate getBirthday() {
            calls.add("birthday");
            return birthday;
        }
    }

    @Test
    void getterFailuresAreReportedWithThePropertyName() {
        IllegalStateException failure = assertThrows(IllegalStateException.class, () -> BeanTraverser.of(new AnyType()).visit(new Detail()));
        assertTrue(failure.getMessage().contains("secret"));
        assertInstanceOf(AssertionError.class, failure.getCause().getCause());
    }

    static class Detail {
        public String getSecret() {
            throw new AssertionError("A discarded subtree must not be read");
        }
    }

    @Test
    void beansAreReadAfterEnterAndEachRetainedMemberIsReadOnce() {
        User user = new User();
        Structure fields = new Structure("User");
        fields.addProperty("birthday", BasicType.STRING);
        Processor trace = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                assertTrue(ctx.hasSource());
                assertSame(user, ctx.rootInput());
                if (path.isEmpty()) {
                    assertTrue(user.calls.isEmpty());
                    assertSame(user, value);
                    assertSame(user, ctx.source());
                    assertEquals(DataKind.OBJECT, ctx.dataKind());
                } else {
                    assertSame(user, ctx.parent().source());
                    if (path.equals("/birthday")) {
                        assertSame(user.birthday, ctx.source());
                        assertEquals("2000-02-29", value);
                        assertEquals(DataKind.SCALAR, ctx.dataKind());
                    } else {
                        assertSame(user.detail, ctx.source());
                    }
                }
            }
        };
        var result = BeanTraverser.of(new StructureType(fields)).visit(user, trace, new PruneProcessor());
        assertEquals(Map.of("birthday", "2000-02-29"), result.data());
        assertEquals(List.of("birthday", "detail"), user.calls.stream().sorted().toList());
    }

    @Test
    void replacingRootSkipsGettersAndKeepsItsOriginalIdentity() {
        User user = new User();
        Transformer edit = (type, value, path, ctx, edits) -> edits.replace(Map.of("id", 1));
        ResultProcessor done = (type, value, reference, ctx) -> {
            assertSame(user, ctx.source());
            assertTrue(ctx.replaced());
            assertEquals(Map.of("id", BigDecimal.ONE), value);
        };
        BeanTraverser.of(new AnyType()).visit(user, edit, done);
        assertTrue(user.calls.isEmpty());
    }

    @Test
    void sourceFollowsInputPositionsWhenItemsAreRemovedAndReplaced() {
        List<Integer> input = new LinkedList<>(List.of(18, 23));
        List<String> seen = new ArrayList<>();
        Transformer edit = (type, value, path, ctx, edits) -> {
            if (path.equals("/0")) {
                edits.drop();
            } else if (path.equals("/1")) {
                edits.replace(42);
            }
        };
        Processor trace = new Processor() {
            @Override
            public void item(int index, Type declared, String path, VisitContext ctx) {
                assertSame(input.get(index), ctx.source());
                assertSame(input, ctx.parent().source());
                seen.add(path);
            }

            @Override
            public void processed(Type type, Object value, String path, VisitContext ctx) {
                if (ctx.parent() != null) {
                    assertEquals("/1", path);
                    assertEquals(23, ctx.source());
                    assertEquals(BigDecimal.valueOf(42), value);
                }
            }
        };
        var result = TreeTraverser.of(new AnyType()).visit(input, edit, trace);
        assertEquals(List.of("/0", "/1"), seen);
        assertEquals(List.of(BigDecimal.valueOf(42)), result.data());
        assertEquals(List.of(18, 23), input);
    }

    @Test
    void explicitNullHasASourceButAnEntireAddedSubtreeDoesNot() {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("nil", null);
        input.put("removed", "existing");
        Structure model = new Structure("Root");
        model.addProperty("nil", BasicType.STRING).setDefaultValue("fallback");
        model.addProperty("removed", BasicType.STRING).setDefaultValue("fallback");
        model.addProperty("added", new AnyType()).setDefaultValue(Map.of("items", List.of("new")));
        List<String> generated = new ArrayList<>();
        Transformer trace = (type, value, path, ctx, edits) -> {
            if (path.equals("/removed")) {
                edits.drop();
            } else if (path.equals("/nil")) {
                assertTrue(ctx.hasSource());
                assertNull(ctx.source());
                assertEquals(DataKind.NULL, ctx.dataKind());
            } else if (!path.isEmpty()) {
                assertFalse(ctx.hasSource());
                assertNull(ctx.source());
                generated.add(path);
            }
        };
        var result = TreeTraverser.of(new StructureType(model)).visit(input, new DefaultProcessor(), trace);
        assertEquals(List.of("/added", "/added/items", "/added/items/0"), generated);
        assertEquals(Set.of("nil", "added"), ((Map<?, ?>) result.data()).keySet());
        assertEquals(1, result.findings().size());
    }

    @Test
    void textInputsExposeParsedNodesAndRetainOriginalDocument() {
        Type type = new AnyType();
        Map<Traverser, String> documents = Map.of(JsonTraverser.of(type), "{\"name\":\"li\"}", YmlTraverser.of(type), "name: li", XmlTraverser.of(type), "<row><name>li</name></row>");
        documents.forEach((visitor, document) -> {
            List<Object> values = new ArrayList<>();
            Processor trace = new Processor() {
                @Override
                public void enter(Type type, Object value, String path, VisitContext ctx) {
                    assertSame(document, ctx.rootInput());
                    assertTrue(ctx.hasSource());
                    values.add(ctx.source());
                }
            };
            visitor.visit(document, trace);
            assertEquals(List.of(Map.of("name", "li"), "li"), values);
        });
    }

    @Test
    void sharedReferencesAreAllowedAndCyclesCanBeCutBeforeDescent() {
        Map<String, Object> input = new LinkedHashMap<>();
        Map<String, String> child = Map.of("name", "ok");
        input.put("first", child);
        input.put("second", child);
        input.put("self", input);
        var visitor = TreeTraverser.of(new AnyType());
        assertThrows(IllegalArgumentException.class, () -> visitor.visit(input));
        Transformer edit = (type, value, path, ctx, edits) -> {
            if (ctx.parent() != null && ctx.source() == input) {
                edits.drop();
            }
        };
        assertEquals(Map.of("first", child, "second", child), visitor.visit(input, edit).data());
    }

    @Test
    void sameInputMayContainJavaArraysOptionalsAndBinaryScalars() {
        byte[] blob = { 1, 2 };
        int[] codes = { 3, 4 };
        Optional<int[]> optional = Optional.of(codes);
        List<Object> input = List.of(blob, optional, Optional.empty());
        Processor trace = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                switch (path) {
                    case "/0" -> {
                        assertSame(blob, ctx.source());
                        assertEquals(DataKind.SCALAR, ctx.dataKind());
                    }
                    case "/1" -> {
                        assertSame(optional, ctx.source());
                        assertSame(codes, value);
                        assertEquals(DataKind.ARRAY, ctx.dataKind());
                    }
                    case "/2" -> {
                        assertSame(Optional.empty(), ctx.source());
                        assertEquals(DataKind.NULL, ctx.dataKind());
                    }
                }
            }
        };
        VisitResult result = BeanTraverser.of(new AnyType()).visit(input, trace);
        assertEquals(Arrays.asList("AQI=", List.of(BigDecimal.valueOf(3), BigDecimal.valueOf(4)), null), result.data());
    }

    @Test
    void immutableJsonCanBeReusedButMutableTreeInputsAreIsolated() {
        var visitor = JsonTraverser.of(new AnyType());
        ResultProcessor completion = (type, result, reference, ctx) -> assertSame(ctx.source(), result);
        String text = "{\"value\":[1]}";
        visitor.visit(text, completion, new Processor() {
        });
        var input = new ArrayList<>(List.of(1));
        Object result = visitor.visit(input).data();
        input.clear();
        assertEquals(List.of(BigDecimal.ONE), result);
    }

    static class Link {
        public Object next;

        Link(Object next) {
            this.next = next;
        }
    }

    @Test
    void beanDepthLimitIsCheckedDuringDescent() {
        Object data = "end";
        for (int i = 0; i < 512; i++) {
            data = new Link(data);
        }
        var visitor = BeanTraverser.of(new AnyType());
        visitor.visit(data, new Processor() {
        });
        Link deeper = new Link(data);
        assertThrows(IllegalArgumentException.class, () -> visitor.visit(deeper));
    }
}
