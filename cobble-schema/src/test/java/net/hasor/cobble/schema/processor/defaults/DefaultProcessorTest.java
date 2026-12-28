/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.processor.defaults;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.IntersectionType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultProcessorTest {
    @Test
    void nativeIntersectionFillsBothRequiredFieldsInEitherOrder() {
        Structure a = new Structure("A");
        Structure b = new Structure("B");
        var first = a.addProperty("a", BasicType.STRING);
        first.setRequired(true);
        first.setDefaultValue("A");
        var second = b.addProperty("b", BasicType.STRING);
        second.setRequired(true);
        second.setDefaultValue("B");
        var left = new StructureType(a);
        var right = new StructureType(b);
        for (var model : List.of(new IntersectionType(left, right), new IntersectionType(right, left))) {
            var result = TreeTraverser.of(model).visit(Map.of(), new DefaultProcessor());
            assertEquals(Map.of("a", "A", "b", "B"), result.data());
            assertTrue(result.isValid());
            assertEquals(2, result.findings().size());
        }
    }

    @Test
    void anExplicitlyChosenTypeCanSupplyItsOwnDefaults() {
        Schema schema = JsonSchemaProvider.read("""
                {"$defs":{"delivery":{"properties":{"city":{"default":"Hangzhou"}}}},
                 "if":{"required":["address"]},"then":{"$ref":"#/$defs/delivery"}}
                """);
        var defaults = new DefaultProcessor();
        var input = Map.of("address", "123");
        assertEquals(input, TreeTraverser.of(schema).visit(input, defaults).data());
        var concrete = TreeTraverser.of(schema.findType("delivery"));
        assertEquals(Map.of("address", "123", "city", "Hangzhou"), concrete.visit(input, defaults).data());
    }

    @Test
    void standaloneDefaultsPreserveExtraFieldsAndExplicitNullWithoutValidating() {
        var schema = JsonSchemaProvider.read("""
                {"properties":{"currency":{"type":"string","default":"CNY"},"explicit":{"default":"no"},
                 "nested":{"type":"object","default":{},"properties":{"child":{"default":"yes"}}}},
                 "required":["missing"],"additionalProperties":false}
                """);
        var input = new LinkedHashMap<String, Object>();
        input.put("extra", true);
        input.put("explicit", null);
        var expected = new LinkedHashMap<>(input);
        expected.put("currency", "CNY");
        expected.put("nested", Map.of("child", "yes"));
        var result = TreeTraverser.of(schema).visit(input, new DefaultProcessor());
        assertTrue(result.isValid());
        assertEquals(expected, result.data());
        assertEquals(3, result.findings().size());
        assertTrue(result.findings().stream().allMatch(f -> Defaulted.FILLED.equals(f.kind())));
        assertEquals(2, input.size());
    }

    @Test
    void alternativeDefaultsAreSkippedWithoutTestingTheInput() {
        var schema = JsonSchemaProvider.read("""
                {"oneOf":[{"properties":{"a":{"default":"A"}}},{"properties":{"b":{"default":"B"}}}]}
                """);
        var result = TreeTraverser.of(schema).visit(Map.of(), new DefaultProcessor());
        assertEquals(Map.of(), result.data());
        assertTrue(result.findings().isEmpty());
    }
}
