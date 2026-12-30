---
slug: /guides/schema-json
sidebar_position: 4
title: "遍历数组字段"
description: "用 JsonTraverser 读取 JSON 文本，沿数组下标取得明细数量，区分原始报文和解析后的节点值。"
keywords: ["Cobble", "Java 17", "cobble-schema", "遍历 JSON 数据", "JsonTraverser", "TreeTraverser", "VisitContext"]
---

将订单的 JSON 文本传给 `JsonTraverser`，在回调中读取每条明细的数量。

## 订单数据 {#example}

```json
{
  "items": [
    { "quantity": 2 },
    { "quantity": 3 }
  ]
}
```

## 读取明细 {#result}

把上面的文本赋给 `json`。用 `ctx.property()` 识别数量字段，用 `path` 确定它属于哪条明细。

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

`ctx.rootInput()` 保留整段 JSON 文本。`ctx.source()` 对应解析后的当前节点，例如第一条明细的数量是数字 `2`。

## 已解析的数据 {#parsed}

同一个遍历器也可以接收已经解析好的 `Map` 或 `List`。

```java
reader.visit(Map.of("items", List.of(Map.of("quantity", 5))), quantities);
```

```text
/items/0/quantity = 5
```

## 字符串输入 {#strings}

`JsonTraverser` 把字符串输入解析成 JSON。要原样保留字符串及其中的双引号，使用 [TreeTraverser](inputs.md#scalar)。

```java
String text = "\"pen\"";
System.out.println(JsonTraverser.of(BasicType.STRING).visit(text).data());
System.out.println(TreeTraverser.of(BasicType.STRING).visit(text).data());
```

```text
pen
"pen"
```

## 方法参考 {#api}

### JsonTraverser {#api-json-traverser}

`net.hasor.cobble.schema.traverse.json.JsonTraverser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JsonTraverser.of(Schema)` | `document` | `JsonTraverser` |
| `JsonTraverser.of(Type)` | `type` | `JsonTraverser` |
