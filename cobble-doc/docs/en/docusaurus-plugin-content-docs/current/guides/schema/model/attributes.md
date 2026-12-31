---
slug: /guides/schema-attributes
sidebar_position: 4
title: "Attribute bag · AttributeBag"
sidebar_label: "Attribute bag"
description: "Learn which model declarations own an AttributeBag, how to read and write extension attributes, and what happens when you merge, remove or freeze them."
keywords: ["Cobble", "Java 17", "cobble-schema", "Attribute bag", "AttributeBag", "Extension attributes"]
---

## What is an attribute? {#attributes}

An attribute adds information to a model declaration. For example, the `orderId` field holds an integer. When showing orders in a table, you want a column labeled “Order ID” with a width of 120 pixels.

The label and width are **extension attributes** in the field’s attribute bag. They describe how to display the field across all orders. Each order supplies its own ID as data.

## Which objects can store attributes? {#ownership}

Seven kinds of declarations extend `AttributeBag` directly. Each instance owns a separate bag.

| Model object | Example attributes |
| --- | --- |
| `Schema` | Document title and version |
| `Structure` | Database table name |
| `Member` | Column name for a `Property` or external name for a `Function` |
| `Type` | External name of a type shared by multiple fields |
| `Parameter` | Parameter name in a stored procedure |
| `EnumElement` | Display label for an enumeration item |
| `Constraint` | Location of a rule in the source document |

An attribute belongs to the object that receives it. Two fields referring to the same `Type` see the same attributes when they read that type. Store a column name specific to one field on its `Property`. Fields do not automatically inherit attributes from their structure.

Built-in constants such as `BasicType.INTEGER` are frozen. To attach attributes to a type, first create a derived type such as `new BasicType("OrderId", BasicType.INTEGER)`.

## How attributes are stored {#keys}

Each bag holds key-value pairs in a `Map<String, Object>`. Keys must be non-null strings. Values can be strings, numbers, booleans, collections or an explicit `null`.

```text
Property orderId
|-- name = "orderId"
|-- type = INTEGER
\-- attributes
    |-- "label" -> "Order ID"
    \-- "width" -> 120
```

The field declaration defines `name` and `type`. The view returned by `getAttributes()` contains only the entries under `attributes`. The underlying `LinkedHashMap` preserves insertion order.

## Reading and writing attributes {#titles}

Use `setAttribute()` to set the column label and width, then change the width from 120 to 160. Writing to an existing key updates its value.

Save as `src/main/java/OrderAttributes.java`.

```java
import java.util.Map;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;

public class OrderAttributes {
    public static void main(String[] args) {
        Structure order = new Structure("Order");
        Property id = order.addProperty("orderId", BasicType.INTEGER);
        id.setAttribute("label", "Order ID");
        id.setAttribute("width", 120);

        Map<String, Object> attributes = id.getAttributes();
        System.out.println(attributes);

        id.setAttribute("width", 160);
        System.out.println(id.getAttribute("width"));
        System.out.println(attributes);

        Property exported = new Structure("OrderExport").addProperty("orderId", BasicType.INTEGER);
        exported.mergeAttributes(id);
        exported.removeAttribute("width");
        System.out.println(exported.getAttributes());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=OrderAttributes
```

```text
{label=Order ID, width=120}
160
{label=Order ID, width=160}
{label=Order ID}
```

The same read-only `attributes` view reflects changes to the column width.

For an order export, `mergeAttributes(id)` copies the label and width. Calling `removeAttribute("width")` on the export field restores the default width for the export. The original field keeps its 160-pixel width.

## Managing attributes {#operations}

| Operation | Effect |
| --- | --- |
| `target.mergeAttributes(source)` | Copies extension attributes to the target. Source values replace target values with the same key. The field name and type stay unchanged. |
| `id.setAttribute("width", null)` | Keeps the key. `hasAttribute("width")` returns `true`. |
| `id.removeAttribute("width")` | Removes the key. `hasAttribute("width")` returns `false`. |

After either of the last two operations, `getAttribute("width")` returns `null`. Use `hasAttribute()` to distinguish an explicit null from a missing key. Once frozen, a declaration still allows reads but rejects writes, merges and removals.

See [Definition lookup](lookup.md) to find the positions that refer to a shared declaration.

## Method reference {#api}

### AttributeBag {#api-attribute-bag}

`net.hasor.cobble.schema.struct.AttributeBag`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AttributeBag.getAttributes()` | `—` | `Map<String, Object>` |
| `AttributeBag.hasAttribute(String)` | `key` | `boolean` |
| `AttributeBag.getAttribute(String)` | `key` | `Object` |
| `AttributeBag.setAttribute(String, Object)` | `key, value` | `void` |
| `AttributeBag.removeAttribute(String)` | `key` | `boolean` |
| `AttributeBag.mergeAttributes(AttributeBag)` | `source` | `void` |
| `AttributeBag.isFrozen()` | `—` | `boolean` |
