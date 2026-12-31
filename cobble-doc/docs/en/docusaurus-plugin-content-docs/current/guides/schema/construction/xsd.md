---
slug: /guides/schema-xsd
sidebar_position: 5
title: "Modeling from XSD · XsdProvider"
sidebar_label: "Modeling from XSD"
description: "Select the root of an XSD document, inspect elements, XML attributes, occurrence bounds, nullability and fixed values, then write and read back the schema."
keywords: ["Cobble", "Java 17", "cobble-schema", "Modeling from XSD", "XsdProvider", "Schema", "XsdAttribute", "Property", "ArrayType"]
---

`XsdProvider` reads types and global elements from XML Schema text. Named types can be reused. The selected global element determines the starting type for data access.

## Order element {#example}

```xml
<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
  <xs:element name="Order">
    <xs:complexType>
      <xs:sequence>
        <xs:element name="id" type="xs:integer"/>
        <xs:element name="item" type="xs:string" minOccurs="0" maxOccurs="unbounded"/>
      </xs:sequence>
      <xs:attribute name="currency" type="xs:string" use="required"/>
    </xs:complexType>
  </xs:element>
</xs:schema>
```

## Importing a document {#occurrences}

In the preceding `xs:sequence`, `id` omits both bounds and defaults to exactly one occurrence. For `item`, `minOccurs="0"` allows omission and `maxOccurs="unbounded"` permits repetition.

Assign the XSD text above to `definition`. The model prefixes the XML attribute `currency` with `@`. Use `["@currency"]` to pass the entire [field name](build.md#paths) in the path.

```java
XsdProvider provider = new XsdProvider("Order");
Schema order = provider.decode(definition);
System.out.println(order.getProperty("id").isRequired());
System.out.println(order.getProperty("item").isRequired());
System.out.println(order.getProperty("item").getType() instanceof ArrayType);
System.out.println(order.getProperty("[\"@currency\"]").isRequired());
```

```text
true
false
true
true
```

## Selecting the root {#element}

For one global element, call `XsdProvider.read(xsd)`. For multiple elements, select the entry point through `XsdProvider.read(xsd, elementName)`. To use the common provider interface, supply the element name to `XsdProvider(elementName)` and call `decode(document)`. An ambiguous selection or a missing element raises `IllegalArgumentException`.

`getRootType()` returns the type of the selected element. Use `findType(name)` for named types and the types of global elements. Access object members through `StructureType.getStructure()`.

## Member mapping {#members}

| XSD declaration | Imported model |
| --- | --- |
| Child element | A `Property` with the element name |
| XML attribute | A field with an `@` prefix and the `XsdAttribute.ATTRIBUTE` marker |
| `minOccurs`, `use` | Determine `isRequired()` together with the optionality of the enclosing group |
| Repeated element | An `ArrayType` with occurrence bounds expressed through applicable `minItems` and `maxItems` constraints |
| `nillable` | A nullable child uses `AnyType` with an `anyOf` constraint allowing the declared type or `BasicType.NULL` |
| `xs:union` | An `anyOf` constraint on `AnyType` lists the allowed simple types |
| `xs:extension` | The derived structure holds the new members and refers to the base type through an `allOf` constraint |
| `default` | A default on the property |
| `fixed` | A `const` constraint on the property |

Presence determines whether the element can be omitted. The type determines whether a present element can be null. For a repeated nullable element, inspect the array’s element type.

## Document attributes {#metadata}

Read the root element name and target namespace on the catalog through `XsdAttribute.ELEMENT` and `XsdAttribute.NAMESPACE`. Use `XsdAttribute.FORM`, `ATTRIBUTE` and `NILLABLE` for XML details stored on fields.

```java
System.out.println(XsdAttribute.ELEMENT.get(order));
```

```text
Order
```

## Exporting a document {#result}

Pass the order model to `encode`. The provider uses the name `Order` supplied to its constructor for the global element and returns the complete XSD document.

```java
String xsd = provider.encode(order);
System.out.println(provider.decode(xsd).getProperty("item") != null);
```

```text
true
```

`XsdProvider` needs a type for the root element. If the catalog has no root, supply a registered type or structure name to `new XsdProvider(name)`. Global functions and methods cannot be written to XSD and cause `IllegalArgumentException`.

`xs:union` accepts a value matching any member type. It also allows multiple matches, so it cannot enforce exactly one match.

`XsdProvider.write` reuses the global element name stored in the model.

```java
String exported = XsdProvider.write(order);
System.out.println(XsdAttribute.ELEMENT.get(XsdProvider.read(exported)));
```

```text
Order
```

## Method reference {#api}

### XsdProvider {#api-xsd-provider}

`net.hasor.cobble.schema.provider.xsd.XsdProvider`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XsdProvider.decode(String)` | `document` | `Schema` |
| `XsdProvider.encode(Schema)` | `schema` | `String` |
| `XsdProvider.read(String)` | `xsd` | `Schema` |
| `XsdProvider.read(String, String)` | `xsd, elementName` | `Schema` |
| `XsdProvider.write(Schema)` | `schema` | `String` |
