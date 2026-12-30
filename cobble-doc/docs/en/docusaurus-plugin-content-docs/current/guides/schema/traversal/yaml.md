---
slug: /guides/schema-yaml
sidebar_position: 6
title: "Traverse YAML data"
description: "Visit YAML mappings and sequences with YmlTraverser. Preserve leading zeros in an order ID and inspect item paths."
keywords: ["Cobble", "Java 17", "cobble-schema", "Traverse YAML data", "YmlTraverser", "SnakeYAML"]
---

`YmlTraverser` visits YAML mappings as objects and sequences as arrays. Reading YAML text requires [SnakeYAML](../index.md#yaml).

## Order data {#example}

```yaml
code: "007"
items:
  - pen
  - book
```

## Reading a mapping {#result}

Assign the text above to `yaml`. Quoting `"007"` preserves the leading zeros during parsing.

```java
Structure order = new Structure("Order");
order.addProperty("code", BasicType.STRING);
order.addProperty("items", new ArrayType(BasicType.STRING));

YmlTraverser reader = YmlTraverser.of(new StructureType(order));
Map<?, ?> fields = (Map<?, ?>) reader.visit(yaml).data();
System.out.println(fields.get("code"));
System.out.println(fields.get("items"));
```

```text
007
[pen, book]
```

## Visiting a sequence {#items}

Each sequence element triggers one `item` callback. Both elements share the `items[]` declaration and have separate indexes in their data paths.

```java
reader.visit(yaml, new Processor() {
    @Override
    public void item(int index, Type declared, String path, VisitContext ctx) {
        System.out.println(path + " = " + ctx.source() + " -> " + ctx.location());
    }
});
```

```text
/items/0 = pen -> items[]
/items/1 = book -> items[]
```

Use [TreeTraverser](inputs.md) for YAML already parsed into maps and lists.

## Method reference {#api}

### YmlTraverser {#api-yml-traverser}

`net.hasor.cobble.schema.traverse.yml.YmlTraverser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `YmlTraverser.of(Schema)` | `document` | `YmlTraverser` |
| `YmlTraverser.of(Type)` | `type` | `YmlTraverser` |
