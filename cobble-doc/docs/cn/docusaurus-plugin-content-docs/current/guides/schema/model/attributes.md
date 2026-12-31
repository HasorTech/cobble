---
slug: /guides/schema-attributes
sidebar_position: 4
title: "属性袋"
description: "了解模型中哪些声明拥有属性袋，如何用 AttributeBag 保存和读取扩展属性，以及合并、删除和冻结对属性的影响。"
keywords: ["Cobble", "Java 17", "cobble-schema", "属性袋", "AttributeBag", "扩展属性"]
---

## 什么是属性 {#attributes}

属性是附加在模型声明上的描述信息。例如，订单编号字段 `orderId` 的类型是整数。用表格展示订单时，还希望这一列的标题是“Order ID”，列宽为 120 像素。

列标题和列宽都可以作为**扩展属性**保存在 `orderId` 的属性袋中。它们描述这个字段，所有订单共用这份描述。每笔订单的编号仍由订单数据提供。

## 哪些对象可以保存属性 {#ownership}

以下七类声明直接继承 `AttributeBag`。每个实例都有自己的属性袋。

| 模型对象 | 可以保存的信息举例 |
| --- | --- |
| `Schema` | 文档标题、版本 |
| `Structure` | 对应的数据库表名 |
| `Member` | 字段 `Property` 的列名、函数 `Function` 的外部名称 |
| `Type` | 多个字段共用的类型在外部系统中的名称 |
| `Parameter` | 函数参数在存储过程中的名称 |
| `EnumElement` | 某个枚举项的显示文本 |
| `Constraint` | 某条约束在源文档中的位置 |

属性保存在写入的对象上。两个字段引用同一个 `Type` 时，通过该类型读到的属性相同。只对某个字段生效的列名应写在对应的 `Property` 上。结构上的属性也不会自动复制给字段。

`BasicType.INTEGER` 等内置类型常量已冻结。需要为一种类型补充属性时，可以先创建派生类型，例如 `new BasicType("OrderId", BasicType.INTEGER)`。

## 属性如何存储 {#keys}

每个属性袋用一张 `Map<String, Object>` 保存键值对。键是字符串，不能为 `null`。值可以是字符串、数字、布尔值、集合等，也可以是 `null`。

```text
Property orderId
|-- name = "orderId"
|-- type = INTEGER
\-- attributes
    |-- "label" -> "Order ID"
    \-- "width" -> 120
```

`name` 和 `type` 属于字段定义。`getAttributes()` 只返回 `attributes` 下的键值对。底层使用 `LinkedHashMap`，按插入顺序保留各项。

## 读写属性 {#titles}

用 `setAttribute()` 写入列标题和列宽，再把列宽从 120 改为 160。重复写入同一个键会更新它的值。

保存为 `src/main/java/OrderAttributes.java`。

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

两次打印的是同一个 `attributes` 视图。这个视图只读，修改属性要通过字段自身的方法。修改后，已有视图也会显示新的列宽。

导出订单时，`mergeAttributes(id)` 复制列标题和列宽。`removeAttribute("width")` 让导出文件沿用默认列宽，原字段仍保留 160 像素的设置。

## 管理属性 {#operations}

| 操作 | 行为 |
| --- | --- |
| `target.mergeAttributes(source)` | 将来源的扩展属性复制到目标。键相同时，来源值覆盖目标值。字段自身的名称和类型保持不变 |
| `id.setAttribute("width", null)` | 保留键，`hasAttribute("width")` 返回 `true` |
| `id.removeAttribute("width")` | 删除键，`hasAttribute("width")` 返回 `false` |

后两种操作之后，`getAttribute("width")` 都返回 `null`。需要区分“值为空”和“没有声明”时，使用 `hasAttribute()`。模型冻结后，已有属性仍可读取，不能再写入、合并或删除。

要查找共享声明被引用的位置，参见[查找定义](lookup.md)。

## 方法参考 {#api}

### AttributeBag {#api-attribute-bag}

`net.hasor.cobble.schema.struct.AttributeBag`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AttributeBag.getAttributes()` | `—` | `Map<String, Object>` |
| `AttributeBag.hasAttribute(String)` | `key` | `boolean` |
| `AttributeBag.getAttribute(String)` | `key` | `Object` |
| `AttributeBag.setAttribute(String, Object)` | `key, value` | `void` |
| `AttributeBag.removeAttribute(String)` | `key` | `boolean` |
| `AttributeBag.mergeAttributes(AttributeBag)` | `source` | `void` |
| `AttributeBag.isFrozen()` | `—` | `boolean` |
