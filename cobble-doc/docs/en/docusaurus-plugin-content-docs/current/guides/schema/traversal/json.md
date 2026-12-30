---
slug: /guides/schema-json
sidebar_position: 4
title: "Traverse JSON data"
description: "Read JSON text with JsonTraverser, follow array indexes to line item quantities and distinguish the original text from parsed values."
keywords: ["Cobble", "Java 17", "cobble-schema", "Traverse JSON data", "JsonTraverser", "TreeTraverser", "VisitContext"]
---

Pass the JSON order to `JsonTraverser` and read each line item’s quantity in a callback.

## Order data {#example}

```json
{
  "items": [
    { "quantity": 2 },
    { "quantity": 3 }
  ]
}
```

## Reading line items {#result}

Assign the text above to `json`. Use `ctx.property()` to identify quantity fields and `path` to locate the corresponding line item.

```java
Structure item = new Structure("OrderItem");
Property quantity = item.addProperty("quantity", BasicType.INTEGER);
Structure order = new Structure("Order");
order.addProperty("items", new ArrayType(new StructureType(item)));

JsonTraverser reader = JsonTraverser.of(new StructureType(order));
Processor quantities = new Processor() {
    @Override
    public void enter(Type at, Object value, String path, VisitContext ctx) {
        if (ctx.property() == quantity) {
            System.out.println(path + " = " + value);
        }
    }
};
reader.visit(json, quantities);
```

```text
/items/0/quantity = 2
/items/1/quantity = 3
```

`ctx.rootInput()` retains the entire JSON string. `ctx.source()` is the parsed value at the current node, such as the number `2` for the first quantity.

## Parsed data {#parsed}

The same traverser can also read an already parsed `Map` or `List`.

```java
reader.visit(Map.of("items", List.of(Map.of("quantity", 5))), quantities);
```

```text
/items/0/quantity = 5
```

## String input {#strings}

`JsonTraverser` parses string input as JSON. Use [TreeTraverser](inputs.md#scalar) to preserve the literal string, including its quotes.

```java
String text = "\"pen\"";
System.out.println(JsonTraverser.of(BasicType.STRING).visit(text).data());
System.out.println(TreeTraverser.of(BasicType.STRING).visit(text).data());
```

```text
pen
"pen"
```

## Method reference {#api}

### JsonTraverser {#api-json-traverser}

`net.hasor.cobble.schema.traverse.json.JsonTraverser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JsonTraverser.of(Schema)` | `document` | `JsonTraverser` |
| `JsonTraverser.of(Type)` | `type` | `JsonTraverser` |
