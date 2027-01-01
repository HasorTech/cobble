/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.prune.Pruned;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;
import net.hasor.cobble.schema.traverse.yml.YmlTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FormatTraversersTest {
    static final Schema USER = JsonSchemaProvider.read("""
            {"type":"object","properties":{
                "name":{"type":"string","minLength":2},
                "age":{"type":"integer","minimum":18}},
             "required":["name","age"]}
            """);

    @Test
    void jsonTextAndParsedTreesBehaveIdentically() {
        String text = "{\"name\":\"li\",\"age\":21}";
        assertTrue(JsonTraverser.of(USER).visit(text, ValidateProcessor.validate()).isValid());
        assertTrue(JsonTraverser.of(USER).visit(InnerJsonUtils.parse(text), ValidateProcessor.validate()).isValid());
        assertFalse(JsonTraverser.of(USER).visit("{\"name\":\"li\",\"age\":9}", ValidateProcessor.validate()).isValid());
        assertEquals(Map.of("name", "li", "age", new java.math.BigDecimal(21)), JsonTraverser.of(USER).visit(text).data());
        assertThrows(IllegalArgumentException.class, () -> JsonTraverser.of(USER).visit("{bad json", ValidateProcessor.validate()));
    }

    @Test
    void yamlDocumentsTraverseLikeJson() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"name":{"type":"string"},"tags":{"type":"array","items":{"type":"string"}}},"required":["name"]}
                """);
        String yaml = """
                name: hasor
                tags:
                  - a
                  - b
                """;
        assertTrue(YmlTraverser.of(schema).visit(yaml, ValidateProcessor.validate()).isValid());
        assertEquals(Map.of("name", "hasor", "tags", List.of("a", "b")), YmlTraverser.of(schema).visit(yaml).data());
        assertFalse(YmlTraverser.of(schema).visit("age: 9", ValidateProcessor.validate()).isValid());
        assertThrows(IllegalArgumentException.class, () -> YmlTraverser.of(schema).visit("tags: ["));
    }

    @Test
    void xmlDocumentsMapElementsAttributesAndScalarGuessing() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{
                    "@id":{"type":"integer"},
                    "name":{"type":"string"},
                    "active":{"type":"boolean"},
                    "score":{"type":"number"},
                    "tags":{"type":"array","items":{"type":"string"}}},
                 "required":["name","@id"]}
                """);
        String xml = """
                <user id="7">
                    <name>li</name>
                    <active>true</active>
                    <score>9.5</score>
                    <tags>a</tags>
                    <tags>b</tags>
                </user>
                """;
        assertTrue(XmlTraverser.of(schema).visit(xml, ValidateProcessor.validate()).isValid());
        assertEquals(Map.of("@id", new java.math.BigDecimal(7), "name", "li", "active", Boolean.TRUE, "score", new java.math.BigDecimal("9.5"), "tags", List.of("a", "b")), XmlTraverser.of(schema).visit(xml).data());
        assertFalse(XmlTraverser.of(schema).visit("<user id=\"x\"><name>li</name></user>", ValidateProcessor.validate()).isValid());
        assertThrows(IllegalArgumentException.class, () -> XmlTraverser.of(schema).visit("<not closed", ValidateProcessor.validate()));
    }

    @Test
    void formatsRespectTheDeclaredScalar() {
        Schema schema = JsonSchemaProvider.read("""
                {"properties":{"code":{"type":"string"},"dob":{"type":"string"}}}
                """);
        assertEquals(Map.of("code", "0012"), XmlTraverser.of(schema).visit("<row><code>0012</code></row>").data());
        assertEquals(Map.of("dob", "1990-01-02"), YmlTraverser.of(schema).visit("dob: 1990-01-02").data());
    }

    @Test
    void notificationsAndPruneOnlyVisitsDoNotChangeOneOfValidation() {
        Schema schema = JsonSchemaProvider.read("""
                {"oneOf":[{"type":"integer"},{"type":"string"}]}
                """);
        Processor info = new Processor() {
            @Override
            public void enter(net.hasor.cobble.schema.struct.Type at, Object value, String path, VisitContext ctx) {
                if (ctx.declarations().stream().anyMatch(d -> d.type() instanceof BasicType b && b.getPrimitive() == BasicType.INTEGER)) {
                    ctx.report(new Pruned(path));
                }
            }
        };
        assertTrue(TreeTraverser.of(schema).visit(1, ValidateProcessor.validate(), info).isValid());
        assertTrue(TreeTraverser.of(schema).visit(1, PruneProcessor.prune()).isValid());
    }

    @Test
    void identicalViolationsFromDifferentLocationsAreRetained() {
        Schema schema = JsonSchemaProvider.read("""
                {"allOf":[{"minimum":18},{"minimum":18}]}
                """);
        var result = TreeTraverser.of(schema).visit(16, ValidateProcessor.validate());
        assertEquals(List.of("#/allOf/0", "#/allOf/1"), result.findings().stream().map(f -> ((Violation) f).schemaLocation()).toList());
    }
}
