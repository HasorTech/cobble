---
slug: /guides/schema-xsd
sidebar_position: 5
title: "元素建模"
description: "从 XSD 全局元素选择根类型，读取子元素和 XML 属性，检查出现次数、可空性和固定值，导出并回读 XSD 文档。"
keywords: ["Cobble", "Java 17", "cobble-schema", "XSD 建模", "XsdProvider", "Schema", "XsdAttribute", "Property", "ArrayType"]
---

`XsdProvider` 从 XML Schema 文本读取类型和全局元素。文档中的具名类型可以复用，全局元素决定从哪种类型开始访问数据。

## 订单元素 {#example}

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

## 导入文档 {#occurrences}

在上面的 `xs:sequence` 中，`id` 省略了出现次数，默认恰好出现一次。`item` 的 `minOccurs="0"` 允许省略，`maxOccurs="unbounded"` 允许重复。

将上面的 XSD 文本赋给 `definition`。XML 属性 `currency` 在模型中的字段名带 `@` 前缀。查询时用 `["@currency"]` 把它作为完整的[字段名](build.md#paths)传入。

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

## 选择根元素 {#element}

文档只有一个全局元素时，使用 `XsdProvider.read(xsd)` 即可。多个全局元素需要通过 `XsdProvider.read(xsd, elementName)` 指定入口。使用统一的 Provider 接口时，将元素名传入 `XsdProvider(elementName)`，再调用 `decode(document)`。入口不明确或找不到指定元素时，读取会抛出 `IllegalArgumentException`。

`getRootType()` 返回所选元素的类型。具名类型和全局元素对应的类型可以通过 `findType(name)` 查找。访问对象成员时，从 `StructureType.getStructure()` 取得结构。

## 成员映射 {#members}

| XSD 声明 | 导入后的模型 |
| --- | --- |
| 子元素 | 按元素名声明 `Property` |
| XML 属性 | 字段名带 `@` 前缀，`XsdAttribute.ATTRIBUTE` 标识属性来源 |
| `minOccurs`、`use` | 结合外层分组的可选性决定 `isRequired()` |
| 重复元素 | 使用 `ArrayType`，出现次数的上下界可以形成 `minItems` 和 `maxItems` 约束 |
| `nillable` | 可空子元素使用 `AnyType`，其 `anyOf` 约束允许原类型或 `BasicType.NULL` |
| `xs:union` | `AnyType` 的 `anyOf` 约束列出可选的简单类型 |
| `xs:extension` | 派生结构保存新增的成员，通过 `allOf` 约束引用基础结构 |
| `default` | 在字段上保存默认值 |
| `fixed` | 在字段上声明 `const` 约束 |

元素能否省略与元素出现后能否取空值分别由必填性和类型决定。重复元素允许空值时，检查数组的元素类型。

## 文档属性 {#metadata}

`XsdAttribute.ELEMENT` 和 `XsdAttribute.NAMESPACE` 分别读取目录上保存的根元素名和目标命名空间。`XsdAttribute.FORM`、`ATTRIBUTE` 和 `NILLABLE` 用于读取字段的 XML 声明信息。

```java
System.out.println(XsdAttribute.ELEMENT.get(order));
```

```text
Order
```

## 导出文档 {#result}

将订单模型传给 `encode`，用构造时指定的 `Order` 作为全局元素名。返回的字符串是完整的 XSD 文档。

```java
String xsd = provider.encode(order);
System.out.println(provider.decode(xsd).getProperty("item") != null);
```

```text
true
```

`XsdProvider` 需要确定根元素的类型。目录没有根类型时，可在 `new XsdProvider(name)` 中指定已登记的类型或结构名。全局函数和结构方法无法写入 XSD，导出时会抛出 `IllegalArgumentException`。

`xs:union` 允许值匹配任一成员类型。多个成员类型同时匹配也能通过，因此它无法表达“恰好匹配一个”的约束。

模型已记录全局元素名时，`XsdProvider.write` 可直接沿用该名称。

```java
String exported = XsdProvider.write(order);
System.out.println(XsdAttribute.ELEMENT.get(XsdProvider.read(exported)));
```

```text
Order
```

## 方法参考 {#api}

### XsdProvider {#api-xsd-provider}

`net.hasor.cobble.schema.provider.xsd.XsdProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XsdProvider.decode(String)` | `document` | `Schema` |
| `XsdProvider.encode(Schema)` | `schema` | `String` |
| `XsdProvider.read(String)` | `xsd` | `Schema` |
| `XsdProvider.read(String, String)` | `xsd, elementName` | `Schema` |
| `XsdProvider.write(Schema)` | `schema` | `String` |
