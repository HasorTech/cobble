/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.traverse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.MapType;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;
import net.hasor.cobble.schema.traverse.yml.YmlTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TextTargetTest {
    private final JsonTraverser reader = JsonTraverser.of(new AnyType());

    @Test
    void textTargetsWriteTheFinalDataAndPreserveFieldOrder() {
        DataTree tree = reader.visit("""
                {"drop":1, "id":7, "roles":["reader","editor"]}
                """, (Transformer) (type, value, path, ctx, edits) -> {
            if ("/drop".equals(path)) {
                edits.drop();
            }
        }).output();
        assertEquals("{\"id\":7,\"roles\":[\"reader\",\"editor\"]}", tree.to(new JsonTarget()));
        assertEquals("<user><id>7</id><roles>reader</roles><roles>editor</roles></user>", tree.to(new XmlTarget("user")));
        assertEquals("""
                "id": 7
                "roles":
                  - "reader"
                  - "editor"
                """, tree.to(new YmlTarget()));
        DataTarget<Integer> count = data -> ((Map<?, ?>) data.root()).size();
        assertEquals(2, tree.to(count));
    }

    @Test
    void xmlAttributesAndTextEscapeAndRoundTrip() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"@id":{"type":"integer"},"tags":{"type":"array","items":{"type":"string"}}}}
                """);
        DataTree tree = JsonTraverser.of(schema).visit("""
                {"tags":["a<i>&"],"@id":7,"price":{"#text":"A & B","@unit":"a\\"b"}}
                """).output();
        String xml = tree.to(new XmlTarget("product"));
        assertTrue(xml.contains("id=\"7\""));
        assertTrue(xml.contains("unit=\"a&quot;b\""));
        assertTrue(xml.contains("A &amp; B"));
        assertEquals(tree.root(), XmlTraverser.of(schema).visit(xml).data());
    }

    @Test
    void declaredXmlTextPreservesItsSpellingWithAndWithoutAttributes() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"@code":{"type":"string"},"#text":{"type":"string"}}}
                """);
        for (String json : List.of("{\"@code\":\"01\",\"#text\":\"007\"}", "{\"#text\":\"009\"}", "{\"@code\":\"3\",\"#text\":\"true\"}")) {
            DataTree data = JsonTraverser.of(schema).visit(json).output();
            assertEquals(data.root(), XmlTraverser.of(schema).visit(data.to(new XmlTarget("ref"))).data());
        }
        String xml = "<ref code=\"01\">007</ref>";
        assertEquals(Map.of("@code", "01", "#text", new BigDecimal("7")), XmlTraverser.of(new AnyType()).visit(xml).data());
        assertEquals(Map.of("@code", "01", "#text", "007"), XmlTraverser.of(new MapType(BasicType.STRING, BasicType.STRING)).visit(xml).data());
    }

    @Test
    void xmlRootAndNestedArraysUseItemWrappers() {
        ArrayType table = new ArrayType(new ArrayType(BasicType.INTEGER));
        for (String json : List.of("[]", "[[]]", "[[1]]", "[[1,2],[3],[]]")) {
            DataTree tree = JsonTraverser.of(table).visit(json).output();
            assertEquals(tree.root(), XmlTraverser.of(table).visit(tree.to(new XmlTarget("rows"))).data(), json);
        }
        MapType map = new MapType(BasicType.STRING, BasicType.INTEGER);
        DataTree tree = JsonTraverser.of(map).visit("{\"a\":1,\"b\":2}").output();
        assertEquals(tree.root(), XmlTraverser.of(map).visit(tree.to(new XmlTarget("totals"))).data());
    }

    @Test
    void xsdListIsOneWhitespaceSeparatedValue() {
        ArrayType list = new ArrayType("LIST", BasicType.INTEGER);
        list.setAttribute("xsd:list", true);
        DataTree tree = JsonTraverser.of(list).visit("[1,2]").output();
        String xml = tree.to(new XmlTarget("numbers"));
        assertEquals("<numbers>1 2</numbers>", xml);
        assertEquals(tree.root(), XmlTraverser.of(list).visit(xml).data());
    }

    @Test
    void xmlRetainsNullElementsWithoutConfusingEmptyStrings() {
        ArrayType list = new ArrayType(BasicType.STRING);
        for (String json : List.of("null", "[null]", "[null, \"\", \"value\"]")) {
            DataTree tree = JsonTraverser.of(list).visit(json).output();
            String xml = tree.to(new XmlTarget("strings"));
            assertTrue(xml.contains("xsi:nil=\"true\""));
            assertEquals(tree.root(), XmlTraverser.of(list).visit(xml).data());
        }
    }

    @Test
    void invalidXmlFailsWithAPathAndLeavesTheTreeIntact() {
        XmlTarget target = new XmlTarget("root");
        for (String input : List.of("{\"a/b~\":1}", "{\"@id\":[]}", "{\"#text\":{}}", "{\"text\":\"\\u0001\"}", "{\"@bad key\":true}")) {
            DataTree tree = reader.visit(input).output();
            DataMappingException error = assertThrows(DataMappingException.class, () -> tree.to(target), input);
            assertTrue(error.path().startsWith("/"));
            assertEquals(input, tree.to(new JsonTarget()));
        }
        assertThrows(DataMappingException.class, () -> reader.visit("1").output().to(new XmlTarget("bad root")));
    }

    @Test
    void yamlUsesExplicitKeysForLongNamesAtAnyDepth() {
        String key = "k".repeat(1023);
        DataTree tree = TreeTraverser.of(new AnyType()).visit(Map.of(key, Map.of(key, List.of(1, 2)))).output();
        String yaml = tree.to(new YmlTarget());
        assertEquals(tree.root(), YmlTraverser.of(tree.type()).visit(yaml).data());
    }

    @Test
    void yamlAndJsonKeepKeysStringsLargeIntegersAndEmptyValues() {
        DataTree data = reader.visit("""
                {"yes":"on","day":"2026-12-30","code":"007","n":900719925474099312345,
                 "a:b\\n":{"-":["",true,false,null,{},[],["x"],{"a":"#text"}]},
                 "quoted":"\\"line\\n\\u0085\\u2028\\u2029🚀"}
                """).output();
        String yaml = data.to(new YmlTarget());
        assertFalse(yaml.contains("!!"));
        assertEquals(data.root(), YmlTraverser.of(data.type()).visit(yaml).data());
        assertEquals(data.root(), reader.visit(data.to(new JsonTarget())).data());
        for (String text : List.of("null", "true", "{}", "[]", "\"\"", "\"null\"", "\"---\"", "23.25")) {
            DataTree tree = reader.visit(text).output();
            assertEquals(tree.root(), YmlTraverser.of(tree.type()).visit(tree.to(new YmlTarget())).data());
        }
        BigDecimal decimal = new BigDecimal("0.12345678901234567890123456789");
        assertEquals(decimal + "\n", reader.visit(decimal).output().to(new YmlTarget()));
    }
}
