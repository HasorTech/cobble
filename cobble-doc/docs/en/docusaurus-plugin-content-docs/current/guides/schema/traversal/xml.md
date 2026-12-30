---
slug: /guides/schema-xml
sidebar_position: 5
title: "Traverse XML data"
description: "Read XML attributes and child elements with XmlTraverser. Use an array declaration to visit single and repeated elements consistently."
keywords: ["Cobble", "Java 17", "cobble-schema", "Traverse XML data", "XmlTraverser", "ArrayType"]
---

`XmlTraverser` starts at the contents of the root element. Attribute names use an `@` prefix and child elements use their element names.

## Order data {#example}

```xml
<Order code="A">
  <item>pen</item>
  <item>book</item>
</Order>
```

## Reading attributes {#result}

Assign the text above to `xml`. The model declares `@code` for the order ID and `item` for the list of products.

```java
Structure order = new Structure("Order");
order.addProperty("@code", BasicType.STRING);
order.addProperty("item", new ArrayType(BasicType.STRING));

XmlTraverser reader = XmlTraverser.of(new StructureType(order));
Map<?, ?> fields = (Map<?, ?>) reader.visit(xml).data();
System.out.println(fields.get("@code"));
System.out.println(fields.get("item"));
```

```text
A
[pen, book]
```

## Repeated elements {#items}

Repeated children with the same name form a list. Paths start inside the root element, so they omit `Order`.

```java
Processor items = new Processor() {
    @Override
    public void item(int index, Type declared, String path, VisitContext ctx) {
        System.out.println(path + " = " + ctx.source());
    }
};
reader.visit(xml, items);
```

```text
/item/0 = pen
/item/1 = book
```

## Single element {#single}

Because `item` is an `ArrayType`, even a single occurrence has an index. If you already have a [model from XSD](../construction/xsd.md), use `XmlTraverser.of(schema)`.

```java
reader.visit("<Order code='A'><item>pen</item></Order>", items);
```

```text
/item/0 = pen
```

## Method reference {#api}

### XmlTraverser {#api-xml-traverser}

`net.hasor.cobble.schema.traverse.xml.XmlTraverser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlTraverser.of(Schema)` | `document` | `XmlTraverser` |
| `XmlTraverser.of(Type)` | `type` | `XmlTraverser` |
