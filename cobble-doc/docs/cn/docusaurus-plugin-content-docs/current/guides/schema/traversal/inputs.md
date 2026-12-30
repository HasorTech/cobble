---
slug: /guides/schema-inputs
sidebar_position: 2
title: "遍历键值对"
description: "用 TreeTraverser 直接遍历 Map 和 List。通过 property 读取键名，通过 item 取得列表下标和元素值。"
keywords: ["Cobble", "Java 17", "cobble-schema", "遍历 Map", "TreeTraverser", "Map", "List"]
---

数据已经是 `Map` 或 `List` 时，可以直接传给 `TreeTraverser`。对象的键必须是字符串，列表元素按下标访问。

## 对象和列表 {#example}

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

## 键名和下标 {#result}

每个键触发一次 `property`，参数 `name` 是键名。列表中的每个元素触发一次 `item`，`index` 是下标，`ctx.source()` 是原始元素。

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

## 标量 {#scalar}

单个字符串、数字、布尔值或 `null` 都可以作为根输入。树形数据中的字符串保留原文，需要解析 JSON 文本时使用 [JsonTraverser](json.md)。

```java
System.out.println(TreeTraverser.of(BasicType.STRING).visit("pen").data());
```

```text
pen
```

## 方法参考 {#api}

### TreeTraverser {#api-tree-traverser}

`net.hasor.cobble.schema.traverse.TreeTraverser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TreeTraverser.of(Schema)` | `document` | `TreeTraverser` |
| `TreeTraverser.of(Type)` | `type` | `TreeTraverser` |
