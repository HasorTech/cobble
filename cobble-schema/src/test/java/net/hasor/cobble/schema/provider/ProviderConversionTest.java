/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Pattern;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.SchemaFactory;
import net.hasor.cobble.schema.InnerJsonUtils;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaAttribute;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.provider.openapi.OpenApiAttribute;
import net.hasor.cobble.schema.provider.openapi.OpenApiProvider;
import net.hasor.cobble.schema.provider.xsd.XsdAttribute;
import net.hasor.cobble.schema.provider.xsd.XsdProvider;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import static org.junit.jupiter.api.Assertions.*;

class ProviderConversionTest {
    private final SchemaProvider json = new JsonSchemaProvider();
    private final SchemaProvider api  = new OpenApiProvider("Order");
    private final SchemaProvider xml  = new XsdProvider("Order");

    private final String order      = """
            {"title":"Order","type":"object","required":["id","rate"],"properties":{
              "id":{"type":"integer","minimum":1},"rate":{"type":"number","format":"double"},
              "note":{"type":"string"},"tags":{"type":"array","items":{"type":"string"},"maxItems":3}}}
            """;
    private final String contract   = """
            {"openapi":"3.1.1","info":{"title":"Shop","version":"2"},"paths":{},"components":{"schemas":{
              "Order":{"type":"object","required":["id","rate"],"properties":{
                "id":{"type":"integer","minimum":1},"rate":{"type":"number","format":"double"},
                "note":{"type":"string"},"tags":{"type":"array","items":{"type":"string"},"maxItems":3}}}}}}
            """;
    private final String definition = """
            <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
              <xs:element name="Order"><xs:complexType><xs:sequence>
                <xs:element name="id"><xs:simpleType><xs:restriction base="xs:integer">
                  <xs:minInclusive value="1"/></xs:restriction></xs:simpleType></xs:element>
                <xs:element name="rate" type="xs:double"/>
                <xs:element name="note" type="xs:string" minOccurs="0"/>
                <xs:element name="tags" type="xs:string" minOccurs="0" maxOccurs="3"/>
              </xs:sequence></xs:complexType></xs:element>
            </xs:schema>
            """;

    @TestFactory
    List<DynamicTest> conversionMatrix() {
        List<DynamicTest> tests = new ArrayList<>();
        Map<SchemaProvider, String> sources = Map.of(json, order, api, contract, xml, definition);
        sources.forEach((source, input) -> {
            for (SchemaProvider target : sources.keySet()) {
                String name = source.getClass().getSimpleName() + " -> " + target.getClass().getSimpleName();
                tests.add(DynamicTest.dynamicTest(name, () -> {
                    String output = target.encode(source.decode(input));
                    if (target == xml) {
                        var checked = compile(output);
                        validate(checked, "<Order><id>1</id><rate>1E3</rate></Order>");
                        assertThrows(org.xml.sax.SAXException.class, () -> validate(checked, "<Order><id>0</id><rate>1</rate></Order>"));
                    }
                    if (target == api) {
                        Type component = OpenApiProvider.fromOpenApi(output, "Order");
                        assertTrue(TreeTraverser.of(component).visit(Map.of("id", 1, "rate", 2.5), ValidateProcessor.validate()).isValid());
                    }
                    Schema result = target.decode(output);
                    assertTrue(result.isFrozen());
                    assertTrue(result.getProperty("id").isRequired());
                    assertFalse(result.getProperty("note").isRequired());
                    assertSame(BasicType.FLOAT, ((BasicType) result.getProperty("rate").getType()).getPrimitive());
                    assertInstanceOf(ArrayType.class, result.getProperty("tags").getType());
                    var traversal = TreeTraverser.of(result);
                    var validate = ValidateProcessor.validate();
                    assertTrue(traversal.visit(Map.of("id", 1, "rate", 2.5, "tags", List.of("x")), validate).isValid());
                    assertFalse(traversal.visit(Map.of("id", 0, "rate", 2.5), validate).isValid());
                    assertFalse(traversal.visit(Map.of("id", 1), validate).isValid());
                    assertFalse(traversal.visit(Map.of("rate", 2.5), validate).isValid());
                    assertFalse(traversal.visit(Map.of("id", 1, "rate", "abc"), validate).isValid());
                    assertFalse(traversal.visit(Map.of("id", 1, "rate", 2.5, "tags", List.of("a", "b", "c", "d")), validate).isValid());
                }));
            }
        });
        return tests;
    }

    @Test
    void namespacesAndOwnersAreIndependent() {
        var title = new XsdAttribute<>("title", String.class);
        var schema = new Schema("Order");
        var target = new Structure("Row");
        var row = new StructureType(target);
        schema.setRootType(row);
        var prop = target.addProperty("id", BasicType.INTEGER);
        title.set(row, "xsd type");
        title.set(prop, "xsd field");
        OpenApiAttribute.TITLE.set(schema, "Orders API");
        JsonSchemaAttribute.TITLE.set(row, "WireName");
        Schema restored = json.decode(json.encode(schema.freeze()));
        assertEquals("xsd type", title.get(restored.getRootType()));
        assertEquals("xsd field", title.get(restored.getProperty("id")));
        assertNull(title.get(restored.getProperty("id").getType()));
        assertEquals("Orders API", OpenApiAttribute.TITLE.get(restored));
        assertEquals("WireName", JsonSchemaAttribute.TITLE.get(restored.getRootType()));
        assertThrows(IllegalStateException.class, () -> title.set(restored, "other"));
    }

    @Test
    void recursiveSharedDefinitionsKeepOneTargetAndDistinctFields() throws Exception {
        String document = """
                {"title":"Order","type":"object","properties":{
                  "from":{"$ref":"#/$defs/Address"},"to":{"$ref":"#/$defs/Address"}},
                 "$defs":{"Address":{"type":"object","required":["city"],"properties":{
                  "city":{"type":"string"},"parent":{"$ref":"#/$defs/Address"}}}}}
                """;
        Schema model = json.decode(document);
        for (SchemaProvider target : List.of(json, api, xml)) {
            String output = target.encode(model);
            if (target == xml) {
                compile(output);
            }
            Schema result = target.decode(output);
            assertNotNull(result.getProperty("from.city"));
            assertSame(result.getProperty("from.city"), result.getProperty("to.parent.city"));
            assertNotSame(result.getProperty("from"), result.getProperty("to"));
            assertFalse(TreeTraverser.of(result).visit(Map.of("from", Map.of()), ValidateProcessor.validate()).isValid());
        }
    }

    @Test
    void xsdAttributesSurviveJsonTransport() throws Exception {
        String doc = definition.replace("xs:double", "xs:float").replace("<xs:schema ", "<xs:schema targetNamespace='urn:order' elementFormDefault='qualified' ");
        Schema imported = xml.decode(doc);
        assertEquals("Order", XsdAttribute.ELEMENT.get(imported));
        assertEquals("float", XsdAttribute.TYPE.get(imported.getProperty("rate").getType()));
        String asJson = json.encode(imported);
        String restored = new XsdProvider().encode(json.decode(asJson));
        assertTrue(restored.contains("xs:float"), restored);
        validate(compile(restored), "<Order xmlns='urn:order'><id>2</id><rate>1E3</rate></Order>");
    }

    @Test
    void openApiRetainsCatalogAndSelectedComponent() {
        String doc = """
                {"openapi":"3.1.1","info":{"title":"Store","version":"2026"},"paths":{},"components":{"schemas":{
                 "Order":{"type":"object","properties":{"sku":{"$ref":"#/components/schemas/Code"}}},
                 "Code":{"type":"string"},"Other":{"type":"integer"}}}}
                """;
        Schema catalog = new OpenApiProvider().decode(doc);
        assertNull(catalog.getRootType());
        assertEquals(Set.of("Order", "Code", "Other"), catalog.getTypes().keySet());
        Schema selected = api.decode(doc);
        assertSame(selected.findType("Code"), selected.getProperty("sku").getType());
        String asJson = json.encode(selected);
        String text = api.encode(json.decode(asJson));
        assertEquals(Map.of("title", "Store", "version", "2026"), InnerJsonUtils.map(InnerJsonUtils.parse(text)).get("info"));
        assertTrue(text.contains("#/components/schemas/Code"));
        assertNotNull(api.decode(text).findType("Other"));
    }

    @Test
    void unrepresentableValuesFailAtTheRelevantPosition() {
        Schema never = json.decode("false");
        assertThrows(IllegalArgumentException.class, () -> xml.encode(never));
        String doc = """
                {"type":"object","properties":{"events":{"type":"object","additionalProperties":{"type":"integer"}}}}
                """;
        Schema model = json.decode(doc);
        var error = assertThrows(IllegalArgumentException.class, () -> xml.encode(model));
        assertTrue(error.getMessage().contains("events"), error.getMessage());
    }

    @Test
    void openApiAnnotationsRoundTripWithoutBecomingValidationRules() throws Exception {
        String input = """
                {"openapi":"3.1.1","info":{"title":"Public","version":"3"},"paths":{},"components":{"schemas":{
                  "Order":{"type":"object","properties":{"id":{"type":"string","x-label":"example",
                    "example":{"$ref":"#/literal","x-id":"unchanged"}}}}}}}
                """;
        Schema model = api.decode(input);
        Type id = model.getProperty("id").getType();
        var label = new OpenApiAttribute<>("x-label", String.class);
        assertEquals("example", label.get(id));
        assertTrue(id.getConstraints().isEmpty());
        assertEquals(Map.of("$ref", "#/literal", "x-id", "unchanged"), OpenApiAttribute.EXAMPLE.get(id));
        String asJson = json.encode(model);
        String document = xml.encode(json.decode(asJson));
        compile(document);
        assertTrue(document.contains("xs:appinfo"));
        String restored = api.encode(xml.decode(document));
        assertEquals("Public", OpenApiAttribute.TITLE.get(api.decode(restored)));
        assertEquals("example", label.get(api.decode(restored).getProperty("id").getType()));
        assertTrue(restored.contains("\"x-label\":\"example\""), restored);
        assertTrue(restored.contains("\"$ref\":\"#/literal\""), restored);
    }

    @Test
    void xsdRoundTripRetainsSelectedElementAndSpecializedType() throws Exception {
        String input = definition.replace("xs:double", "xs:float");
        String asApi = api.encode(xml.decode(input));
        String restored = new XsdProvider().encode(new OpenApiProvider().decode(asApi));
        validate(compile(restored), "<Order><id>1</id><rate>1E3</rate></Order>");
        assertTrue(restored.contains("xs:float"), restored);
    }

    @Test
    void namedEntryAndUnusedComponentsAreIndependent() {
        String doc = """
                {"$defs":{"Part":{"type":"string"}},"type":"object","title":"Order",
                 "properties":{"key":{"$ref":"#/$defs/Part"}}}
                """;
        String asApi = api.encode(json.decode(doc));
        Schema model = new OpenApiProvider().decode(asApi);
        assertNotNull(model.getRootType());
        assertSame(model.findType("Part"), model.getProperty("key").getType());
    }

    @Test
    void nonPortableRulesIdentifyTheirLocation() {
        String tuple = """
                {"type":"object","properties":{"pair":{"type":"array","prefixItems":[{"type":"string"},{"type":"integer"}]}}}
                """;
        Schema model = json.decode(tuple);
        var error = assertThrows(IllegalArgumentException.class, () -> xml.encode(model));
        assertTrue(error.getMessage().contains("pair"), error.getMessage());
        assertTrue(error.getMessage().contains("prefixItems"), error.getMessage());
    }

    @Test
    void xmlSeparatesUseSitesFromSharedStructure() throws Exception {
        Schema model = new Schema("schema");
        Structure order = new Structure("Order");
        Structure address = new Structure("Address");
        address.setAttribute("label", "structure");
        address.addProperty("city", BasicType.STRING);
        Property from = order.addProperty("from", address);
        from.setAttribute("label", "property");
        from.getType().setAttribute("label", "type");
        order.addProperty("to", address);
        model.setRootType(order);
        model.getRootType().setAttribute("label", "rootType");
        model.setAttribute("label", "document");
        String document = xml.encode(model);
        compile(document);
        Schema restored = xml.decode(document);
        assertSame(restored.getProperty("from.city"), restored.getProperty("to.city"));
        assertEquals("structure", restored.findStructure("Address").getAttribute("label"));
        assertEquals("property", restored.getProperty("from").getAttribute("label"));
        assertEquals("type", restored.getProperty("from").getType().getAttribute("label"));
        assertNull(restored.getProperty("to").getType().getAttribute("label"));
        assertEquals("rootType", restored.getRootType().getAttribute("label"));
        assertEquals("document", restored.getAttribute("label"));
    }

    @Test
    void arrayWrapperIsDistinctFromAStructureWithAnItemField() throws Exception {
        Schema model = new Schema("list");
        ArrayType type = new ArrayType("LIST", BasicType.STRING);
        type.addConstraint(new Constraint("minItems", 1));
        model.setRootType(type);
        String document = xml.encode(model);
        validate(compile(document), "<Order><item>a</item></Order>");
        Schema restored = xml.decode(document);
        assertEquals("LIST", assertInstanceOf(ArrayType.class, restored.getRootType()).getCollectionType());
        assertFalse(TreeTraverser.of(restored).visit(List.of(), ValidateProcessor.validate()).isValid());
        var visitor = XmlTraverser.of(restored);
        assertEquals(List.of("a"), visitor.visit("<Order><item>a</item></Order>").data());
        assertEquals(List.of("a", "b"), visitor.visit("<Order><item>a</item><item>b</item></Order>").data());
        assertFalse(visitor.visit("<Order/>", ValidateProcessor.validate()).isValid());
        String next = xml.encode(restored);
        compile(next);
        assertInstanceOf(ArrayType.class, xml.decode(next).getRootType());
        Schema ordinary = xml.decode("""
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"><xs:element name="Order">
                  <xs:complexType><xs:sequence><xs:element name="item" type="xs:string" maxOccurs="unbounded"/></xs:sequence></xs:complexType>
                </xs:element></xs:schema>
                """);
        assertInstanceOf(StructureType.class, ordinary.getRootType());
    }

    @Test
    void defaultBelongsToEachUseOfANamedSimpleType() throws Exception {
        String input = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:simpleType name="Code"><xs:restriction base="xs:string"><xs:minLength value="2"/></xs:restriction></xs:simpleType>
                  <xs:element name="Order"><xs:complexType><xs:sequence>
                    <xs:element name="a" type="Code" default="AB"/>
                    <xs:element name="b" type="Code" default="CD"/>
                    <xs:element name="c"><xs:simpleType><xs:restriction base="Code"><xs:maxLength value="3"/></xs:restriction></xs:simpleType></xs:element>
                  </xs:sequence></xs:complexType></xs:element>
                </xs:schema>
                """;
        String asJson = json.encode(xml.decode(input));
        String asApi = api.encode(json.decode(asJson));
        Schema model = api.decode(asApi);
        assertSame(model.findType("Code"), model.getProperty("a").getType());
        assertSame(model.findType("Code"), model.getProperty("b").getType());
        assertEquals("AB", model.getProperty("a").getDefaultValue());
        assertEquals("CD", model.getProperty("b").getDefaultValue());
        String output = xml.encode(model);
        var schema = compile(output);
        validate(schema, "<Order><a/><b/><c>XY</c></Order>");
        assertThrows(org.xml.sax.SAXException.class, () -> validate(schema, "<Order><a/><b/><c>X</c></Order>"));
        assertThrows(org.xml.sax.SAXException.class, () -> validate(schema, "<Order><a/><b/><c>XYZW</c></Order>"));
    }

    @Test
    void repeatedElementAndArrayAttributesAreIndependent() throws Exception {
        var item = new BasicType("code", BasicType.STRING);
        item.setAttribute("label", "item");
        var array = new ArrayType("LIST", item);
        array.setAttribute("label", "collection");
        array.addConstraint(new Constraint("maxItems", 1));
        var order = new Structure("Order");
        order.addProperty("items", array);
        Schema source = new Schema("catalog");
        source.setRootType(order);
        String result = xml.encode(source);
        compile(result);
        ArrayType restored = assertInstanceOf(ArrayType.class, xml.decode(result).getProperty("items").getType());
        assertEquals("collection", restored.getAttribute("label"));
        assertEquals("LIST", restored.getCollectionType());
        assertEquals("item", restored.getElementType().getAttribute("label"));
    }

    @Test
    void choiceRetainsItsPositionAndRejectsPartialBranches() throws Exception {
        String document = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"><xs:element name="Order"><xs:complexType>
                  <xs:sequence><xs:element name="id" type="xs:integer"/>
                    <xs:choice minOccurs="0">
                      <xs:sequence><xs:element name="card" type="xs:string"/><xs:element name="pin" type="xs:string"/></xs:sequence>
                      <xs:element name="cash" type="xs:integer"/>
                    </xs:choice>
                    <xs:element name="note" type="xs:string"/>
                  </xs:sequence>
                </xs:complexType></xs:element></xs:schema>
                """;
        Schema model = xml.decode(document);
        Schema converted = json.decode(json.encode(model));
        for (Schema schema : List.of(model, converted)) {
            var traversal = TreeTraverser.of(schema);
            assertTrue(traversal.visit(Map.of("id", 1, "note", "x"), ValidateProcessor.validate()).isValid());
            assertTrue(traversal.visit(Map.of("id", 1, "cash", 12, "note", "x"), ValidateProcessor.validate()).isValid());
            assertFalse(traversal.visit(Map.of("id", 1, "card", "a", "note", "x"), ValidateProcessor.validate()).isValid());
            assertFalse(traversal.visit(Map.of("id", 1, "card", "a", "cash", 12, "note", "x"), ValidateProcessor.validate()).isValid());
        }
        var checked = compile(xml.encode(converted));
        validate(checked, "<Order><id>1</id><card>c</card><pin>p</pin><note>x</note></Order>");
        assertThrows(org.xml.sax.SAXException.class, () -> validate(checked, "<Order><cash>2</cash><id>1</id><note>x</note></Order>"));
    }

    static class Amount {
        @Digits(integer = 2, fraction = 2)
        public java.math.BigDecimal price;
        @Pattern(regexp = "[a-z]+")
        public String               code;
    }

    @Test
    void beanDigitsKeepIndependentLimitsInJsonAndExportSupportedXsdFacets() throws Exception {
        Schema model = new Schema("Order");
        model.setRootType(BeanProvider.of(Amount.class));
        var converted = json.decode(json.encode(model));
        var visitor = TreeTraverser.of(converted);
        assertFalse(visitor.visit(Map.of("price", 123), ValidateProcessor.validate()).isValid());
        assertTrue(visitor.visit(Map.of("price", 99), ValidateProcessor.validate()).isValid());
        String text = xml.encode(model);
        assertTrue(text.contains("independent integer limit"));
        var checked = compile(text);
        validate(checked, "<Order><price>12.34</price><code>abc</code></Order>");
        for (String price : List.of("12345", "1.234")) {
            assertThrows(org.xml.sax.SAXException.class, () -> validate(checked, "<Order><price>" + price + "</price></Order>"));
        }
        assertThrows(org.xml.sax.SAXException.class, () -> validate(checked, "<Order><code>abc1</code></Order>"));
    }

    private javax.xml.validation.Schema compile(String xsd) throws Exception {
        return SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(new StreamSource(new StringReader(xsd)));
    }

    private void validate(javax.xml.validation.Schema schema, String document) throws Exception {
        schema.newValidator().validate(new StreamSource(new StringReader(document)));
    }
}
