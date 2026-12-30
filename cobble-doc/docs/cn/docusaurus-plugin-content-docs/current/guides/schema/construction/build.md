---
slug: /guides/schema-build
sidebar_position: 1
title: "代码建模"
description: "用 Structure 声明订单的嵌套字段和明细数组，复用地址结构，设置 Schema 的根类型并冻结模型。"
keywords: ["Cobble", "Java 17", "cobble-schema", "代码建模", "Schema", "Structure", "Property", "StructureType", "Function", "freeze"]
---

用 `Structure` 声明订单的各个部分，再把它们组装成[查找定义](../model/lookup.md)中的 `Order`。

## 订单结构 {#create}

```text
Order
|-- orderNo       STRING
|-- customer      Customer
|   |-- name      STRING
|   \-- address   Address
|       \-- city  STRING
\-- items[]       OrderItem
    |-- quantity  INTEGER
    \-- shipTo    Address
        \-- city  STRING
```

客户地址和明细的收货地址都引用 `Address`。先声明一次地址，再分别把它传给 `address` 和 `shipTo`。

## 声明字段 {#fields}

```java
Structure address = new Structure("Address");
address.addProperty("city", BasicType.STRING);

Structure customer = new Structure("Customer");
customer.addProperty("name", BasicType.STRING);
customer.addProperty("address", address);

Structure item = new Structure("OrderItem");
Property quantity = item.addProperty("quantity", BasicType.INTEGER);
quantity.setRequired(true);
item.addProperty("shipTo", address);
```

`addProperty` 可以直接接收嵌套的结构。声明数组时，先用 `StructureType` 表示一个明细的类型，再用 `ArrayType` 表示明细数组。

```java
Structure order = new Structure("Order");
order.addProperty("orderNo", BasicType.STRING).setRequired(true);
order.addProperty("customer", customer);
order.addProperty("items", new ArrayType(new StructureType(item)));
```

同一结构中的字段名必须唯一。每个字段单独创建，多个字段可以共用类型。遇到循环引用时，先创建涉及的全部结构，再添加相互引用的字段。

## 设置根类型 {#register}

```java
Schema schema = new Schema("Shop");
schema.setRootType(order);
schema.addStructure(address);
```

`setRootType(order)` 决定路径的起点。`addStructure(address)` 让目录可以按名称找到 `Address`。即使省略注册，仍能从订单沿字段路径访问地址。

需要按名称复用类型时，用 `addType(name, type)` 登记。结构和类型各有独立的名称索引。在同一索引中，重复登记同名的同一实例不会增加条目，换成另一实例会抛出 `IllegalArgumentException`。

## 检查字段路径 {#paths}

`items[]` 指向数组的元素定义。沿两条路径读取 `city`，可以确认客户地址和收货地址共用同一个字段定义。

```java
SchemaPath path = new SchemaPath("items[].shipTo.city");
Property city = schema.getProperty(path);
System.out.println(city == schema.getProperty("customer.address.city"));
System.out.println(schema.findStructure("Address") == address);
```

```text
true
true
```

`SchemaPath` 由一组 `PathSegment` 组成。用 `getSegments()` 读取各段，用 `PathKind` 区分字段和数组元素等路径段。字段名含点号或以 `@` 开头时，用 `["address.city"]` 或 `["@currency"]` 指定完整字段名。更多用法见[查找定义](../model/lookup.md)。

## 字段约束 {#scope}

明细中的 `quantity` 必须出现。若还要求数量至少为 1，可以把[约束](../model/constraints.md)加在这个字段上。

```java
quantity.addConstraint(new Constraint("minimum", 1));
```

`setRequired(true)` 决定字段能否缺失，字段类型决定是否允许 `null`。用 `setDefaultValue(value)` 声明默认值。显式指定 `null` 也算有默认值，调用 `clearDefaultValue()` 才会撤销默认值。

## 扩展属性 {#attributes}

用字段的[属性袋](../model/attributes.md)记录显示名称。这里的名称只属于明细数量。

```java
quantity.setAttribute("label", "Quantity");
```

## 声明函数 {#attach}

如果目录还需要提供按订单号查询订单的函数，用 `FunctionType` 声明返回类型和参数，再将函数登记到目录。

```java
FunctionType lookup = new FunctionType(new StructureType(order));
lookup.addParameter(new Parameter("orderNo", BasicType.STRING));
schema.addFunction(new Function("findOrder", lookup));
```

结构的成员方法由 `Structure.addFunction` 登记。

## 冻结模型 {#freeze}

```java
schema.freeze();
```

`freeze()` 检查声明关系，将根类型、目录中的定义及其引用的声明一起设为只读。共享的 `Address` 也随之冻结。此后再修改它会抛出 `IllegalStateException`。

## 方法参考 {#api}

### SchemaPath {#api-schema-path}

`net.hasor.cobble.schema.struct.search.SchemaPath`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SchemaPath.append(PathSegment)` | `segment` | `SchemaPath` |
| `SchemaPath.getRoot()` | `—` | `SchemaPath` |
| `SchemaPath.getParent()` | `—` | `SchemaPath` |
| `SchemaPath.getSegments()` | `—` | `List<PathSegment>` |
| `SchemaPath.getLast()` | `—` | `PathSegment` |
| `SchemaPath.getDepth()` | `—` | `int` |
| `SchemaPath.equals(Object)` | `obj` | `boolean` |
| `SchemaPath.hashCode()` | `—` | `int` |
| `SchemaPath.toString()` | `—` | `String` |

### PathSegment {#api-path-segment}

`net.hasor.cobble.schema.struct.search.PathSegment`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `PathSegment.getKind()` | `—` | `PathKind` |
| `PathSegment.getName()` | `—` | `String` |
| `PathSegment.getIndex()` | `—` | `int` |
| `PathSegment.equals(Object)` | `obj` | `boolean` |
| `PathSegment.hashCode()` | `—` | `int` |
| `PathSegment.toString()` | `—` | `String` |
