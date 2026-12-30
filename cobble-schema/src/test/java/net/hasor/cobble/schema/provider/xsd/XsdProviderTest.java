/*
 * Copyright 2015-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0.
 */
package net.hasor.cobble.schema.provider.xsd;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.*;
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class XsdProviderTest {
    static final String ORDER_XSD = """
            <?xml version="1.0"?>
            <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
              <xs:element name="order">
                <xs:complexType>
                  <xs:sequence>
                    <xs:element name="id" type="xs:integer"/>
                    <xs:element name="customer" type="xs:string"/>
                    <xs:element name="amount" minOccurs="0">
                      <xs:simpleType>
                        <xs:restriction base="xs:decimal">
                          <xs:minInclusive value="0"/>
                          <xs:fractionDigits value="2"/>
                        </xs:restriction>
                      </xs:simpleType>
                    </xs:element>
                    <xs:element name="tags" minOccurs="0" maxOccurs="unbounded" type="xs:string"/>
                    <xs:element name="channel" minOccurs="0">
                      <xs:simpleType>
                        <xs:restriction base="xs:string">
                          <xs:enumeration value="web"/>
                          <xs:enumeration value="app"/>
                        </xs:restriction>
                      </xs:simpleType>
                    </xs:element>
                  </xs:sequence>
                  <xs:attribute name="source" type="xs:string" default="unknown"/>
                  <xs:attribute name="region" use="required">
                    <xs:simpleType>
                      <xs:restriction base="xs:string">
                        <xs:enumeration value="cn"/>
                        <xs:enumeration value="global"/>
                      </xs:restriction>
                    </xs:simpleType>
                  </xs:attribute>
                </xs:complexType>
              </xs:element>
            </xs:schema>
            """;

    static VisitResult validate(Schema schema, Object data) {
        return TreeTraverser.of(schema).visit(data, ValidateProcessor.validate());
    }

    @Test
    void xsdRestoresToASchemaThatValidatesXml() {
        Schema schema = XsdProvider.read(ORDER_XSD);
        String xml = """
                <order region="cn">
                    <id>42</id>
                    <customer>li</customer>
                    <amount>99.55</amount>
                    <tags>a</tags>
                    <tags>b</tags>
                    <channel>web</channel>
                </order>
                """;
        assertTrue(XmlTraverser.of(schema).visit(xml, ValidateProcessor.validate()).isValid());
        Map<?, ?> normalized = (Map<?, ?>) XmlTraverser.of(schema).visit(xml).data();
        assertEquals(new java.math.BigDecimal(42), normalized.get("id"));
        assertEquals("cn", normalized.get("@region"));
        assertEquals(List.of("a", "b"), normalized.get("tags"));
        // 违规样例：金额越界、region 取值非法、缺 id
        assertFalse(XmlTraverser.of(schema).visit("""
                <order region="eu"><id>1</id><customer>x</customer><amount>-5</amount></order>
                """, ValidateProcessor.validate()).isValid());
        assertFalse(XmlTraverser.of(schema).visit("""
                <order region="cn"><customer>x</customer></order>
                """, ValidateProcessor.validate()).isValid());
    }

    @Test
    void choiceBecomesAnyOfAndListBecomesArray() {
        String xsd = """
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:element name="pay">
                    <xs:complexType>
                      <xs:choice>
                        <xs:element name="card" type="xs:string"/>
                        <xs:element name="cash" type="xs:integer"/>
                      </xs:choice>
                    </xs:complexType>
                  </xs:element>
                </xs:schema>
                """;
        Schema schema = XsdProvider.read(xsd);
        assertTrue(XmlTraverser.of(schema).visit("<pay><card>x</card></pay>", ValidateProcessor.validate()).isValid());
        assertTrue(XmlTraverser.of(schema).visit("<pay><cash>7</cash></pay>", ValidateProcessor.validate()).isValid());
        assertFalse(XmlTraverser.of(schema).visit("<pay><card>x</card><cash>7</cash></pay>", ValidateProcessor.validate()).isValid());
    }

    @Test
    void explicitElementNameAndMissingElementFailures() {
        assertThrows(IllegalArgumentException.class, () -> XsdProvider.read(ORDER_XSD, "nope"));
        String twoGlobals = ORDER_XSD.replace("</xs:schema>", "<xs:element name=\"second\" type=\"xs:string\"/></xs:schema>");
        assertThrows(IllegalArgumentException.class, () -> XsdProvider.read(twoGlobals));
        Schema schema = XsdProvider.read(ORDER_XSD, "order");
        assertTrue(XmlTraverser.of(schema).visit("<order region=\"cn\"><id>1</id><customer>x</customer></order>", ValidateProcessor.validate()).isValid());
    }

    @Test
    void writeEmitsXsdThatReadsBackAndValidates() {
        Structure person = new Structure("person");
        person.addProperty("name", BasicType.STRING).setRequired(true);
        person.getProperty("name").addConstraint(new Constraint("minLength", 2));
        Property age = person.addProperty("age", BasicType.INTEGER);
        age.addConstraint(new Constraint("minimum", 0));
        age.addConstraint(new Constraint("maximum", 150));
        person.addProperty("tags", new ArrayType(BasicType.STRING)).addConstraint(new Constraint("minItems", 1));
        Schema manual = new Schema("test");
        manual.setRootType(person);
        String xsd = XsdProvider.write(manual);
        assertTrue(xsd.contains("xs:schema"));
        Schema restored = XsdProvider.read(xsd, "person");
        assertTrue(XmlTraverser.of(restored).visit("<person><name>li</name><age>9</age><tags>a</tags></person>", ValidateProcessor.validate()).isValid());
        assertFalse(XmlTraverser.of(restored).visit("<person><age>9</age></person>", ValidateProcessor.validate()).isValid());
        // JSON 数据同样可以用还原出的结构校验
        assertTrue(validate(restored, Map.of("name", "li", "age", 9, "tags", List.of("a"))).isValid());
        assertFalse(validate(restored, Map.of("age", 9, "tags", List.of("a"))).isValid());
    }

    @Test
    void jsonschemaRoundTripKeepsExtensionKeywords() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","properties":{"email":{"type":"string","email":true,"format":"email","notBlank":true}},
                 "required":["email"]}
                """);
        assertTrue(validate(schema, Map.of("email", "a@b.cc")).isValid());
        assertFalse(validate(schema, Map.of("email", "not-an-email")).isValid());
        assertFalse(validate(schema, Map.of("email", "  ")).isValid());
        assertEquals(JsonSchemaProvider.write(schema), JsonSchemaProvider.write(JsonSchemaProvider.read(JsonSchemaProvider.write(schema))));
    }

    @Test
    void namedTypesKeepTheirFacetsAndDefaults() {
        Schema schema = XsdProvider.read("""
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:simpleType name="Code">
                    <xs:restriction base="xs:string"><xs:minLength value="2"/></xs:restriction>
                  </xs:simpleType>
                  <xs:element name="entry">
                    <xs:complexType>
                      <xs:sequence>
                        <xs:element name="code" type="Code" default="AB"/>
                        <xs:element name="pin" minOccurs="0">
                          <xs:simpleType><xs:restriction base="Code"><xs:pattern value="[A-Z]{2}"/></xs:restriction></xs:simpleType>
                        </xs:element>
                        <xs:element name="active" type="xs:boolean" default="true" fixed="true"/>
                      </xs:sequence>
                      <xs:attribute name="region" type="Code" use="required"/>
                    </xs:complexType>
                  </xs:element>
                </xs:schema>
                """);
        var definitions = (Map<?, ?>) JsonSchemaProvider.toMap(schema).get("$defs");
        var properties = (Map<?, ?>) ((Map<?, ?>) definitions.get("entry")).get("properties");
        // A named type is composed with the declarations of the element, so both apply.
        assertEquals(List.of(Map.of("$ref", "#/$defs/Code")), ((Map<?, ?>) properties.get("code")).get("allOf"));
        assertEquals("AB", ((Map<?, ?>) properties.get("code")).get("default"));
        var pin = (Map<?, ?>) properties.get("pin");
        assertEquals("(?:(?:[A-Z]{2}))", pin.get("pattern"));
        assertEquals(List.of(Map.of("$ref", "#/$defs/Code")), pin.get("allOf"));
        var region = (Map<?, ?>) properties.get("@region");
        assertEquals("#/$defs/Code", region.get("$ref"));
        assertEquals(Map.of(XsdAttribute.ATTRIBUTE.getCodeKey(), true), region.get("$member"));
        assertSame(schema.findType("Code"), schema.getProperty("[\"@region\"]").getType());
        assertNull(XsdAttribute.ATTRIBUTE.get(schema.findType("Code")));
        assertEquals(Boolean.TRUE, ((Map<?, ?>) properties.get("active")).get("default"));
        assertEquals(Boolean.TRUE, ((Map<?, ?>) properties.get("active")).get("const"));
        String good = "<entry region=\"CN\"><code>AB</code><pin>XY</pin><active>true</active></entry>";
        assertTrue(xml(schema, good));
        assertFalse(xml(schema, "<entry region=\"CN\"><code>AB</code><pin>xy</pin></entry>"));
        assertFalse(xml(schema, "<entry region=\"CN\"><code>AB</code><pin>X</pin></entry>"));
        assertFalse(xml(schema, "<entry region=\"C\"><code>AB</code></entry>"));
        assertFalse(xml(schema, "<entry region=\"CN\"><code>AB</code><active>false</active></entry>"));
    }

    @Test
    void writtenXsdKeepsDefinitionsReferencesAndUnions() throws Exception {
        Schema schema = JsonSchemaProvider.read("""
                {"title":"order","type":"object","required":["id","items","status"],
                 "properties":{
                   "id":{"$ref":"#/$defs/Id"},
                   "items":{"type":"array","items":{"$ref":"#/$defs/Item"},"minItems":1},
                   "status":{"enum":["new","paid"]},
                   "contact":{"anyOf":[{"type":"string"},{"type":"integer"}]},
                   "note":{"type":["string","null"]},
                   "extra":{"$ref":"#/$defs/Extra"},
                   "meta":{"type":"object","dependentRequired":{"a":["b"]}}},
                 "$defs":{
                   "Id":{"type":"string","pattern":"[A-Z]+"},
                   "Item":{"type":"object","required":["sku"],"properties":{"sku":{"type":"string"},"qty":{"type":"integer","minimum":1}}},
                   "Extra":{"allOf":[{"$ref":"#/$defs/Item"}],"properties":{"gift":{"type":"boolean"}}}}}
                """);
        String xsd = XsdProvider.write(schema);
        javax.xml.validation.SchemaFactory.newInstance(javax.xml.XMLConstants.W3C_XML_SCHEMA_NS_URI).newSchema(new javax.xml.transform.stream.StreamSource(new java.io.StringReader(xsd)));
        assertTrue(xsd.contains("base=\"Item\""), xsd);
        assertTrue(xsd.contains("memberTypes=\"xs:string xs:integer\""), xsd);
        assertTrue(xsd.contains("nillable=\"true\""), xsd);
        assertTrue(xsd.contains("type=\"Id\""), xsd);
        assertFalse(xsd.contains("xs:Id"), xsd);
        assertTrue(xsd.contains("Not expressed in XSD: dependentRequired"), xsd);
        Schema restored = XsdProvider.read(xsd, "order");
        String good = """
                <order><id>A1</id><items><sku>x</sku><qty>2</qty></items><status>new</status><contact>5</contact><note>x</note>
                  <extra><sku>z</sku><qty>1</qty><gift>false</gift></extra></order>
                """;
        assertTrue(xml(restored, good), () -> XsdProvider.write(restored));
        assertFalse(xml(restored, good.replace("qty>2", "qty>0")));
        assertFalse(xml(restored, good.replace(">new<", ">bad<")));
        assertFalse(xml(restored, good.replace("<id>A1</id>", "<id>1</id>")));
        assertFalse(xml(restored, good.replace("<id>A1</id>", "")));
    }

    @Test
    void xsdAlternativesKeepTheirOwnDeclarationsAcrossFormats() {
        Schema original = XsdProvider.read("""
                <xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
                  <xs:element name="entry"><xs:complexType><xs:sequence>
                    <xs:element name="id"><xs:simpleType><xs:union memberTypes="xs:integer xs:string"/></xs:simpleType></xs:element>
                    <xs:element name="count" type="xs:integer" nillable="true"/>
                  </xs:sequence></xs:complexType></xs:element>
                </xs:schema>
                """);
        Type id = assertInstanceOf(AnyType.class, original.getProperty("id").getType());
        assertInstanceOf(XsdComposition.class, id.getConstraints("anyOf").get(0));
        assertTrue(xml(original, "<entry><id>ABC</id><count>7</count></entry>"));
        Map<String, Object> input = new java.util.LinkedHashMap<>();
        input.put("id", "ABC");
        input.put("count", null);
        for (Schema schema : List.of(original, JsonSchemaProvider.read(JsonSchemaProvider.write(original)), XsdProvider.read(XsdProvider.write(original)))) {
            assertTrue(validate(schema, input).isValid());
            assertTrue(validate(schema, Map.of("id", 1, "count", 7)).isValid());
            assertFalse(validate(schema, Map.of("id", true, "count", 7)).isValid());
            assertFalse(validate(schema, Map.of("id", 1, "count", false)).isValid());
        }
    }

    @Test
    void unsupportedAllOfCannotBecomeAnUnconstrainedXsdElement() {
        Schema schema = JsonSchemaProvider.read("""
                {"allOf":[{"type":"integer"},{"minimum":0},{"maximum":10}]}
                """);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> XsdProvider.write(schema));
        assertTrue(error.getMessage().contains("allOf"));
    }

    @Test
    void recursiveDefinitionsSurviveTheRoundTrip() {
        Type node = BeanProvider.of(Node.class);
        Schema schema = new Schema("node");
        schema.setRootType(node);
        Schema restored = XsdProvider.read(XsdProvider.write(schema));
        assertTrue(TreeTraverser.of(restored).visit(Map.of("name", "a", "children", List.of(Map.of("name", "b"))), ValidateProcessor.validate()).isValid());
        assertFalse(TreeTraverser.of(restored).visit(Map.of("name", "a", "children", List.of(Map.of())), ValidateProcessor.validate()).isValid());
    }

    @Test
    void oneOfAlternativesAreWrittenNotDropped() {
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","required":["pay"],"properties":{"pay":{"oneOf":[
                   {"type":"object","properties":{"card":{"type":"string"}},"required":["card"]},
                   {"type":"object","properties":{"cash":{"type":"integer"}},"required":["cash"]}]}}}
                """);
        String xsd = XsdProvider.write(schema);
        assertTrue(xsd.contains("xs:choice"), xsd);
        Schema restored = XsdProvider.read(xsd, "root");
        // Before the alternatives were written they were dropped, and any value passed as "pay".
        assertFalse(validate(restored, Map.of("pay", Map.of("other", 1))).isValid());
        assertFalse(validate(restored, Map.of()).isValid());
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

    static boolean xml(Schema schema, String document) {
        return XmlTraverser.of(schema).visit(document, ValidateProcessor.validate()).isValid();
    }

    @Test
    void jdkAcceptsRepeatedItemsInsideGlobalWrapper() throws Exception {
        Schema schema = new Schema("names");
        schema.setRootType(new ArrayType(BasicType.STRING));
        String xml = XsdProvider.write(schema);
        var factory = javax.xml.validation.SchemaFactory.newInstance(javax.xml.XMLConstants.W3C_XML_SCHEMA_NS_URI);
        var xsd = factory.newSchema(new javax.xml.transform.stream.StreamSource(new java.io.StringReader(xml)));
        xsd.newValidator().validate(new javax.xml.transform.stream.StreamSource(new java.io.StringReader("<root><item>0012</item><item>foo</item></root>")));
    }
}
