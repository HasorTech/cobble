---
slug: /guides/schema-yaml
sidebar_position: 6
title: "映射与序列"
description: "用 YmlTraverser 遍历 YAML 映射和序列，读取带前导零的编号和列表元素的数据路径。"
keywords: ["Cobble", "Java 17", "cobble-schema", "遍历 YAML 数据", "YmlTraverser", "SnakeYAML"]
---

`YmlTraverser` 把 YAML 映射作为对象访问，把序列作为数组访问。读取 YAML 文本需要 [SnakeYAML](../index.md#yaml)。

## 订单数据 {#example}

```yaml
code: "007"
items:
  - pen
  - book
```

## 读取映射 {#result}

把上面的文本赋给 `yaml`。编号 `"007"` 使用引号，解析后仍保留前导零。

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

## 访问序列 {#items}

每个序列元素触发一次 `item`。两个元素都指向 `items[]`，下标记录在各自的数据路径中。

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

应用已将 YAML 解析成 `Map` 和 `List` 时，可以直接用 [TreeTraverser](inputs.md) 遍历。

## 方法参考 {#api}

### YmlTraverser {#api-yml-traverser}

`net.hasor.cobble.schema.traverse.yml.YmlTraverser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `YmlTraverser.of(Schema)` | `document` | `YmlTraverser` |
| `YmlTraverser.of(Type)` | `type` | `YmlTraverser` |
