/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DataTreeTest {
    @Test
    void writesOnlyRetainedValuesInOrderWithFinalSizes() throws IOException {
        List<Object> items = new ArrayList<>(Arrays.asList(1, 2, true, null));
        Map<String, Object> input = new LinkedHashMap<>();
        input.put("items", items);
        input.put("debug", true);
        Transformer change = (at, value, path, ctx, edits) -> {
            switch (path) {
                case "" -> edits.addProperty("role", "guest");
                case "/items/0", "/debug" -> edits.drop();
                case "/items/1" -> edits.replace(new BigDecimal("2.50"));
            }
        };
        VisitResult result = TreeTraverser.of(new AnyType()).visit(input, change);
        DataTree tree = result.output();
        assertSame(result.data(), tree.root());
        items.clear();
        input.clear();
        Map<?, ?> root = (Map<?, ?>) tree.root();
        assertThrows(UnsupportedOperationException.class, root::clear);
        assertThrows(UnsupportedOperationException.class, () -> ((List<?>) root.get("items")).clear());

        Trace trace = new Trace();
        tree.writeTo(trace);
        assertEquals(Arrays.asList("object:2", "name:items", "array:3", new BigDecimal("2.50"), true, null, "endArray", "name:role", "guest", "endObject"), trace.events);
    }

    @Test
    void callerSuppliedResultsOwnNestedContainers() {
        List<Integer> values = new ArrayList<>(List.of(1));
        Map<String, Object> source = new HashMap<>();
        source.put("values", values);
        VisitResult result = new VisitResult(source, List.of(), false);
        source.clear();
        values.clear();
        assertEquals(Map.of("values", List.of(BigDecimal.ONE)), result.output().root());
    }

    @Test
    void scalarRootsNullAndEmptyContainersHaveDistinctEvents() throws IOException {
        JsonTraverser reader = JsonTraverser.of(new AnyType());
        Trace trace = new Trace();
        reader.visit("null").output().writeTo(trace);
        reader.visit("42").output().writeTo(trace);
        reader.visit("[{},[]]").output().writeTo(trace);
        assertEquals(Arrays.asList(null, BigDecimal.valueOf(42), "array:2", "object:0", "endObject", "array:0", "endArray", "endArray"), trace.events);
    }

    static class User {
        int reads;

        public String getName() {
            reads++;
            return "Ada";
        }
    }

    @Test
    void aFailedWriteCanBeRetriedWithoutReadingTheBeanAgain() throws IOException {
        User user = new User();
        DataTree tree = BeanTraverser.of(new AnyType()).visit(user).output();
        IOException failure = new IOException("closed");
        Trace broken = new Trace() {
            @Override
            public void value(Object value) throws IOException {
                throw failure;
            }
        };
        assertSame(failure, assertThrows(IOException.class, () -> tree.writeTo(broken)));
        assertEquals(List.of("object:1", "name:name"), broken.events);
        for (int i = 0; i < 2; i++) {
            Trace trace = new Trace();
            tree.writeTo(trace);
            assertEquals(List.of("object:1", "name:name", "Ada", "endObject"), trace.events);
        }
        assertEquals(1, user.reads);
    }

    private static class Trace implements DataWriter {
        final List<Object> events = new ArrayList<>();

        @Override
        public void beginObject(int size) {
            events.add("object:" + size);
        }

        @Override
        public void name(String name) {
            events.add("name:" + name);
        }

        @Override
        public void endObject() {
            events.add("endObject");
        }

        @Override
        public void beginArray(int size) {
            events.add("array:" + size);
        }

        @Override
        public void endArray() {
            events.add("endArray");
        }

        @Override
        public void value(Object value) throws IOException {
            events.add(value);
        }
    }
}
