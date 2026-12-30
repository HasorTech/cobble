---
slug: /guides/schema-xml
sidebar_position: 5
title: "遍历文档元素"
description: "用 XmlTraverser 读取 XML 属性和子元素，按数组声明统一访问单个元素和重复元素。"
keywords: ["Cobble", "Java 17", "cobble-schema", "遍历 XML 数据", "XmlTraverser", "ArrayType"]
---

`XmlTraverser` 从根元素的内容开始访问。XML 属性名加 `@` 前缀，子元素使用元素名。

## 订单数据 {#example}

```xml
<Order code="A">
  <item>pen</item>
  <item>book</item>
</Order>
```

## 读取属性 {#result}

把上面的文本赋给 `xml`。模型中的 `@code` 对应订单编号，`item` 对应商品列表。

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

## 重复元素 {#items}

同名的子元素按列表访问。遍历从根元素的内容开始，数据路径中省略 `Order`。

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

## 单个元素 {#single}

`item` 声明为 `ArrayType`，因此只出现一次也有下标。已有 [XSD 模型](../construction/xsd.md)时，可以直接用 `XmlTraverser.of(schema)`。

```java
reader.visit("<Order code='A'><item>pen</item></Order>", items);
```

```text
/item/0 = pen
```

## 方法参考 {#api}

### XmlTraverser {#api-xml-traverser}

`net.hasor.cobble.schema.traverse.xml.XmlTraverser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlTraverser.of(Schema)` | `document` | `XmlTraverser` |
| `XmlTraverser.of(Type)` | `type` | `XmlTraverser` |
