/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.openapi;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Type;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpenApiProviderTest {
    static boolean valid(Type type, Object data) {
        return TreeTraverser.of(type).visit(data, ValidateProcessor.validate()).isValid();
    }

    static class Node {
        @javax.validation.constraints.NotNull
        private String     name;
        private List<Node> children;

        public String getName() {
            return name;
        }

        public List<Node> getChildren() {
            return children;
        }
    }

    @Test
    void documentDialectAppliesBeforeRewritingTupleReferences() {
        var schema = OpenApiProvider.fromOpenApi("""
                {"openapi":"3.1.1","jsonSchemaDialect":"http://json-schema.org/draft-07/schema#",
                 "components":{"schemas":{
                   "Tuple":{"items":[{"$ref":"#/components/schemas/Id"}],"additionalItems":false},
                   "Id":{"type":"integer"}
                 }}}
                """, "Tuple");
        assertTrue(valid(schema, List.of(1)));
        assertFalse(valid(schema, List.of("one")));
        assertFalse(valid(schema, List.of(1, 2)));
    }

    @Test
    void recursiveBeanRoundTrip() {
        var schema = BeanProvider.of(Node.class);
        var document = OpenApiProvider.toOpenApi("Node", schema);
        assertEquals("3.1.1", document.get("openapi"));
        var component = (Map<?, ?>) OpenApiProvider.toComponent("Node", schema);
        assertTrue(component.get("$ref").toString().startsWith("#/components/schemas/Node/$defs/"));
        var restored = OpenApiProvider.fromOpenApi(document, "Node");
        assertEquals(JsonSchemaProvider.toValue(schema), JsonSchemaProvider.toValue(restored));
        assertTrue(valid(restored, Map.of("name", "a", "children", List.of(Map.of("name", "b")))));
        assertFalse(valid(restored, Map.of("name", "a", "children", List.of(Map.of()))));
    }

    @Test
    void mutuallyRecursiveComponentsKeepLocalDefinitions() {
        var schema = JsonSchemaProvider.read("""
                {"type":"object","$defs":{"B":{"type":"integer"}},"required":["n"],
                 "properties":{"n":{"$ref":"#/$defs/B"},"child":{"$ref":"#/components/schemas/B"}}}
                """);
        var other = JsonSchemaProvider.read(Map.of("type", "object", "properties", Map.of("parent", Map.of("$ref", "#/components/schemas/A")), "required", java.util.List.of("parent"))).getRootType();
        var document = OpenApiProvider.toOpenApi("Sample", "2", Map.of("A", schema.getRootType(), "B", other, "Unused", BasicType.STRING));
        var restored = OpenApiProvider.fromOpenApi(document, "A");
        assertEquals(2, ((Map<?, ?>) JsonSchemaProvider.toMap(restored).get("$defs")).size());
        assertTrue(valid(restored, Map.of("n", 1, "child", Map.of("parent", Map.of("n", 2)))));
        assertFalse(valid(restored, Map.of("n", 1, "child", Map.of("parent", Map.of("n", "bad")))));
    }

    @Test
    void componentPointersAndLiteralExamples() {
        var restored = OpenApiProvider.fromOpenApi("""
                {"openapi":"3.2.1","components":{"schemas":{
                  "Root":{"$ref":"#/components/schemas/Other/properties/id","example":{"$ref":"#/literal"}},
                  "Other":{"properties":{"id":{"type":"integer"}}},
                  "Unused":{"$ref":"#/components/schemas/Missing"}
                }}}
                """, "Root");
        assertTrue(valid(restored, 1));
        assertFalse(valid(restored, "one"));
        assertEquals(Map.of("$ref", "#/literal"), JsonSchemaProvider.toMap(restored).get("example"));
    }

    @Test
    void upgradeOpenApi30OnlyAtSchemaPositions() {
        var restored = OpenApiProvider.fromOpenApi("""
                {"openapi":"3.0.3","components":{"schemas":{
                  "Values":{"type":"array","items":{"$ref":"#/components/schemas/Number"}},
                  "Number":{"type":"number","nullable":true,"minimum":1,"exclusiveMinimum":true,
                            "maximum":10,"exclusiveMaximum":false,"example":{"nullable":true}}
                }}}
                """, "Values");
        assertTrue(TreeTraverser.of(restored).visit(InnerJsonUtils.parse("[null,2,10]"), ValidateProcessor.validate()).isValid());
        assertFalse(TreeTraverser.of(restored).visit(InnerJsonUtils.parse("[1]"), ValidateProcessor.validate()).isValid());
        assertFalse(TreeTraverser.of(restored).visit(InnerJsonUtils.parse("[11]"), ValidateProcessor.validate()).isValid());
        assertTrue(JsonSchemaProvider.write(restored).contains("\"example\":{\"nullable\":true}"));
    }

    @Test
    void booleanSchemasAndIndependentScopes() {
        var local = JsonSchemaProvider.read("""
                {"$id":"https://example.org/root","$defs":{"v":{"type":"string"}},"$ref":"#/$defs/v"}
                """);
        var doc = OpenApiProvider.toOpenApi("API", "1", Map.of("Root", local.getRootType(), "Never", JsonSchemaProvider.read("false").getRootType()));
        assertFalse(valid(OpenApiProvider.fromOpenApi(doc, "Never"), null));
        assertEquals(JsonSchemaProvider.toValue(local), JsonSchemaProvider.toValue(OpenApiProvider.fromOpenApi(doc, "Root")));
    }

    @Test
    void failOnInvalidComponentOrUnresolvedDependency() {
        assertThrows(IllegalArgumentException.class, () -> OpenApiProvider.toOpenApi("a/b", BasicType.STRING));
        var doc = OpenApiProvider.toOpenApi("Root", JsonSchemaProvider.read(Map.of("$ref", "#/components/schemas/Missing")).getRootType());
        assertThrows(IllegalArgumentException.class, () -> OpenApiProvider.fromOpenApi(doc, "Root"));
        assertThrows(IllegalArgumentException.class, () -> OpenApiProvider.fromOpenApi(doc, "Unknown"));
        assertThrows(IllegalArgumentException.class, () -> OpenApiProvider.fromOpenApi("{}", "Root"));
    }
}
