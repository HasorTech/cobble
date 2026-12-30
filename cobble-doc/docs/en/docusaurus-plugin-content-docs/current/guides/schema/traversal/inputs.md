---
slug: /guides/schema-inputs
sidebar_position: 2
title: "Traverse a Map"
description: "Visit maps and lists directly with TreeTraverser. Read keys in property callbacks and list indexes and values in item callbacks."
keywords: ["Cobble", "Java 17", "cobble-schema", "Traverse a Map", "TreeTraverser", "Map", "List"]
---

Pass a `Map` or `List` directly to `TreeTraverser`. Object keys must be strings. List elements are visited by index.

## Maps and lists {#example}

```java
Structure order = new Structure("Order");
order.addProperty("items", new ArrayType(BasicType.STRING));
Map<String, List<String>> input = Map.of("items", List.of("pen", "book"));

TreeTraverser reader = TreeTraverser.of(new StructureType(order));
VisitResult result = reader.visit(input);
System.out.println(result.data());
```

```text
{items=[pen, book]}
```

## Keys and indexes {#result}

Each map key triggers `property` with the key in `name`. Each list element triggers `item` with its position in `index` and its original value in `ctx.source()`.

```java
reader.visit(input, new Processor() {
    @Override
    public void property(String name, Structure owner, Property declared, String path, VisitContext ctx) {
        System.out.println(name + " -> " + path);
    }

    @Override
    public void item(int index, Type declared, String path, VisitContext ctx) {
        System.out.println(path + " = " + ctx.source() + " -> " + ctx.location());
    }
});
```

```text
items -> /items
/items/0 = pen -> items[]
/items/1 = book -> items[]
```

## Scalars {#scalar}

A string, number, boolean or `null` can be the entire input. Strings are taken literally. Use [JsonTraverser](json.md) to parse JSON text.

```java
System.out.println(TreeTraverser.of(BasicType.STRING).visit("pen").data());
```

```text
pen
```

## Method reference {#api}

### TreeTraverser {#api-tree-traverser}

`net.hasor.cobble.schema.traverse.TreeTraverser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TreeTraverser.of(Schema)` | `document` | `TreeTraverser` |
| `TreeTraverser.of(Type)` | `type` | `TreeTraverser` |
