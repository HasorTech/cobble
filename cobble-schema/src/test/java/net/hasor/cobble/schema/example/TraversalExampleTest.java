/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.example;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.bean.BeanTraverser;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;
import net.hasor.cobble.schema.traverse.yml.YmlTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TraversalExampleTest {
    public static class Order {
        public int id = 7;
    }

    /** 数据适配器由输入形式决定，结构和处理器可以复用。 */
    @Test
    void readFiveInputsWithOneSchema() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"id":{"type":"integer"}},"required":["id"]}
                """);
        var validate = ValidateProcessor.validate();
        var tree = TreeTraverser.of(schema).visit(Map.of("id", 7), validate);
        var json = JsonTraverser.of(schema).visit("{\"id\":7}", validate);
        var xml = XmlTraverser.of(schema).visit("<Order><id>7</id></Order>", validate);
        var yaml = YmlTraverser.of(schema).visit("id: 7", validate);
        var bean = BeanTraverser.of(schema).visit(new Order(), validate);

        for (var result : List.of(tree, json, xml, yaml, bean)) {
            assertTrue(result.isValid());
            assertEquals(tree.data(), result.data());
        }
    }

    /** 只观察数据。每个位置同时拿到实际值、路径和当前位置的类型。 */
    @Test
    void observeUndeclaredFields() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"id":{"type":"integer"}}}
                """);
        var visitor = JsonTraverser.of(schema);
        String input = """
                {"id":7,"extra":{"tags":["vip"]}}
                """;
        List<String> paths = new ArrayList<>();
        List<String> unknown = new ArrayList<>();
        Processor trace = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                paths.add(path);
                if (type == null) {
                    unknown.add(path);
                }
                if (path.equals("/id")) {
                    assertSame(schema.getProperty("id"), ctx.property());
                    assertEquals("id", ctx.location().toString());
                }
            }
        };

        var full = visitor.visit(input, TraversalMode.FULL, trace);
        assertEquals(List.of("", "/id", "/extra", "/extra/tags", "/extra/tags/0"), paths);
        assertEquals(List.of("/extra", "/extra/tags", "/extra/tags/0"), unknown);

        paths.clear();
        unknown.clear();
        var partial = visitor.visit(input, TraversalMode.SCHEMA_ONLY, trace);
        assertEquals(List.of("", "/id"), paths);
        assertTrue(unknown.isEmpty());
        assertEquals(full.data(), partial.data());
    }

    /** 两份结构同时声明同一个字段时，数据回调一次，可读取两处声明。 */
    @Test
    void inspectAllDeclarationsForOneValue() {
        Schema schema = JsonSchemaProvider.read("""
                {"allOf":[
                  {"properties":{"age":{"type":"integer","minimum":18}}},
                  {"properties":{"age":{"maximum":65}}}
                ]}
                """);
        List<String> locations = new ArrayList<>();
        Processor observer = new Processor() {
            @Override
            public void enter(Type type, Object value, String path, VisitContext ctx) {
                if (path.equals("/age")) {
                    for (Declaration declaration : ctx.declarations()) {
                        locations.add(declaration.location().toString());
                    }
                }
            }
        };
        var result = TreeTraverser.of(schema).visit(Map.of("age", 12), observer);
        assertEquals(List.of("@constraint[0]<0>.age", "@constraint[0]<1>.age"), locations);
        assertTrue(result.findings().isEmpty());
    }
}
