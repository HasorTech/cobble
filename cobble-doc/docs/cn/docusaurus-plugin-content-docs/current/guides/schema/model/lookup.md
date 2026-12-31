---
slug: /guides/schema-lookup
sidebar_position: 5
title: "查找定义"
description: "用 schema.findProperty 按名称查找字段定义和路径。已知路径时直接取字段，也可以筛选必填字段、查找共享定义的引用位置或限制递归深度。"
keywords: ["Cobble", "Java 17", "cobble-schema", "定义查找", "Searchable", "FindResult", "findProperty", "getProperty", "findPaths", "ModelLinks"]
---

用 `schema.findProperty("city")` 查找所有名为 `city` 的字段定义及其路径。

## 示例 Schema {#cities}

[订单模型](../construction/build.md#register)中的客户地址和每条明细的收货地址都引用 `Address`。`items` 是明细数组。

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

## 按名称查找 {#lookup}

```java
for (FindResult<Property> match : schema.findProperty("city")) {
    Property field = match.getTarget();
    System.out.println(field.getName() + " -> " + match.getPath());
}
```

```text
city -> customer.address.city
city -> items[].shipTo.city
```

`getTarget()` 返回字段定义，`getPath()` 返回它在模型中的位置。`[]` 表示数组元素的定义，无论订单有多少条明细，这条路径只出现一次。

## 按路径查找 {#path}

只取明细收货地址中的 `city`，直接指定路径。

```java
Property city = schema.getProperty("items[].shipTo.city");
```

路径有效但字段不存在时，`getProperty()` 返回 `null`。按名称查找没有匹配项时，`findProperty()` 返回空列表。

## 按条件筛选 {#filter}

假设只有 `orderNo` 和 `quantity` 是必填字段。

```java
for (FindResult<Property> match : schema.findProperty(Property::isRequired)) {
    System.out.println(match.getPath());
}
```

```text
orderNo
items[].quantity
```

表单可按父路径给必填字段分组。`getRoot()` 返回空路径，代表订单本身。`getParent()` 返回字段的父路径，可以直接用作 `Map` 的键。

```java
SchemaPath items = new SchemaPath("items[]");
Map<SchemaPath, String> groups = new HashMap<>();
groups.put(items.getRoot(), "Order");
groups.put(items, "Item");
for (FindResult<Property> match : schema.findProperty(Property::isRequired)) {
    SchemaPath path = match.getPath();
    System.out.println(groups.get(path.getParent()) + " / " + path.getLast().getName());
}
```

```text
Order / orderNo
Item / quantity
```

## 查找引用位置 {#references}

已知客户地址中的 `city` 定义，用 `findPaths()` 找出复用这份定义的所有位置。

```java
Property city = schema.getProperty("customer.address.city");
System.out.println(schema.findPaths(city));
// [customer.address.city, items[].shipTo.city]
```

其他结构中独立声明的同名字段不会出现在结果中。

## 在结构中查找 {#structure}

如果 `Address` 已登记在目录中，可以直接从它开始查找。返回的路径相对于 `Address`。

```java
Structure address = schema.findStructure("Address");
for (FindResult<Property> match : address.findProperty("city")) {
    System.out.println(match.getPath());  // city
}
```

## 限制深度 {#depth}

`customer.address.city` 有 3 段。`items[].shipTo.city` 有 4 段，因为 `items` 和 `[]` 各占一段。将最大深度设为 3，只会找到客户地址中的 `city`。

```java
for (FindResult<Property> match : schema.findProperty("city", 3)) {
    System.out.println(match.getPath());  // customer.address.city
}
```

默认查找在同一路径上再次遇到同一声明时停止展开。指定最大深度后，可以沿递归引用继续查找到指定层级。

## 其他定义 {#declarations}

冻结模型前，给明细数量设置下限并登记全局函数 `submit`。按约束种类查找时，父路径指向受约束的字段。按函数名查找时，末段的索引表示函数在全局函数列表中的位置，从 0 开始。

```java
schema.getProperty("items[].quantity").addConstraint(new Constraint("minimum", 1));
schema.addFunction(new Function("submit", new FunctionType(BasicType.VOID)));

for (FindResult<Constraint> rule : schema.findConstraint("minimum")) {
    System.out.println(rule.getPath().getParent() + " >= " + rule.getTarget().getValue());
}
for (FindResult<Function> fn : schema.findFunction("submit")) {
    System.out.println(fn.getTarget().getName() + " #" + fn.getPath().getLast().getIndex());
}
```

```text
items[].quantity >= 1
submit #0
```

按名称前缀筛选字段可用 `schema.find(Property.class, field -> field.getName().startsWith("order"))`。

## 方法参考 {#api}

### Searchable {#api-searchable}

`net.hasor.cobble.schema.struct.search.Searchable`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Searchable.getProperty(SchemaPath)` | `path` | `Property` |
| `Searchable.findProperty(String)` | `name` | `List<FindResult<Property>>` |
| `Searchable.findProperty(String, int)` | `name, maxDepth` | `List<FindResult<Property>>` |
| `Searchable.findProperty(Predicate<? super Property>)` | `condition` | `List<FindResult<Property>>` |
| `Searchable.findFunction(String)` | `name` | `List<FindResult<Function>>` |
| `Searchable.findConstraint(String)` | `kind` | `List<FindResult<Constraint>>` |
| `Searchable.find(Class<T>, Predicate<? super T>)` | `type, condition` | `List<FindResult<T>>` |
| `Searchable.find(Class<T>, Predicate<? super T>, int)` | `type, condition, maxDepth` | `List<FindResult<T>>` |
| `Searchable.findPaths(AttributeBag)` | `target` | `List<SchemaPath>` |
| `Searchable.findPaths(AttributeBag, int)` | `target, maxDepth` | `List<SchemaPath>` |

### FindResult {#api-find-result}

`net.hasor.cobble.schema.struct.search.FindResult`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FindResult.getTarget()` | `—` | `T` |
| `FindResult.getPath()` | `—` | `SchemaPath` |

### ModelLinks {#api-model-links}

`net.hasor.cobble.schema.struct.search.ModelLinks`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ModelLinks.checkedNodes(Schema)` | `schema` | `Set<AttributeBag>` |
| `ModelLinks.children(AttributeBag, int, BiConsumer<PathSegment, AttributeBag>)` | `node, offset, next` | `void` |
