---
slug: /guides/schema-bean
sidebar_position: 2
title: "反射建模"
description: "使用 BeanProvider 从 Java 反射类型、字段或参数提取模型类型，控制成员访问策略、数值范围和校验注解映射。"
keywords: ["Cobble", "Java 17", "cobble-schema", "Java 类型建模", "BeanProvider", "BeanSemantics.Options"]
---

已有订单类时，把 `Order.class` 传给 `BeanProvider.of` 就能得到订单类型，无需创建订单实例。

## 订单类 {#example}

```java
public static class Order {
    public String orderNo;
    public List<OrderItem> items;
}

public static class OrderItem {
    public int quantity;
}
```

`List<OrderItem>` 提供了元素类型，因而可以沿 `items[]` 访问明细字段。

```text
Order
|-- orderNo       STRING
\-- items[]       OrderItem
    \-- quantity  INTEGER
```

## 提取类型 {#result-type}

```java
Type order = BeanProvider.of(Order.class);
Schema schema = new Schema("Shop");
schema.setRootType(order);
System.out.println(schema.getProperty("items[].quantity").getName());
```

```text
quantity
```

这里的 `Type` 是 `net.hasor.cobble.schema.struct.Type`。也可以用 `schema.addType("Order", order)` 按名称登记。

## 复用类型 {#reuse}

`BeanProvider` 返回的类型已冻结。要在发货单中引用订单，并要求每张发货单都带有订单，只需在新字段上声明必填。

```java
Structure shipment = new Structure("Shipment");
Property linkedOrder = shipment.addProperty("order", order);
linkedOrder.setRequired(true);
System.out.println(order.isFrozen());
System.out.println(linkedOrder.isRequired());
```

```text
true
true
```

## 反射入口 {#inputs}

只需要明细列表时，传入 `items` 的反射字段。直接传 `List.class` 会丢失 `OrderItem` 这个类型实参。

```java
Type items = BeanProvider.of(Order.class.getDeclaredField("items"));
System.out.println(items instanceof ArrayType);
```

```text
true
```

从方法参数建模时，把反射取得的 `java.lang.reflect.Parameter` 传给 `BeanProvider.of`。字段和参数上的约束注解也可以随类型一起读入。

| 输入 | 建模方法 | 读取的信息 |
| --- | --- | --- |
| `java.lang.reflect.Type` | `BeanProvider.of(type)` | 类、泛型实参、继承关系、数组、嵌套对象和递归引用 |
| `java.lang.reflect.Field` | `BeanProvider.of(field)` | 字段的泛型类型及字段上的约束注解 |
| `java.lang.reflect.Parameter` | `BeanProvider.of(parameter)` | 参数化类型及参数上的约束注解 |

## 建模选项 {#options}

每种输入都有接收 `BeanSemantics.Options` 的重载。`Options.defaults()` 默认优先使用 getter，关闭数值范围推导，开启校验注解映射。

| 选项 | 作用 |
| --- | --- |
| `AccessorPolicy.GETTER_FIRST` | 优先按 getter 确定可读属性 |
| `AccessorPolicy.FIELDS_ONLY` | 按字段确定成员 |
| `deriveRanges` | 是否为支持的 Java 数值类型推导范围约束 |
| `mapValidationAnnotations` | 是否把支持的校验注解映射为模型约束 |

`withoutValidationAnnotations()` 返回关闭注解映射的新选项。`fieldsOnly()` 返回当前选项是否只访问字段。后续使用 `BeanTraverser` 时，应保持建模和读取的访问策略一致。

```java
BeanSemantics.Options options = new BeanSemantics.Options(
        BeanSemantics.AccessorPolicy.FIELDS_ONLY, false);
Type fields = BeanProvider.of(Order.class, options);
```

## 方法参考 {#api}

### BeanProvider {#api-bean-provider}

`net.hasor.cobble.schema.provider.bean.BeanProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanProvider.of(Type)` | `type` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Type, BeanSemantics.Options)` | `type, options` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Parameter)` | `parameter` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Parameter, BeanSemantics.Options)` | `parameter, options` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Field)` | `field` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Field, BeanSemantics.Options)` | `field, options` | `net.hasor.cobble.schema.struct.Type` |

### BeanSemantics.Options {#api-bean-semantics-options}

`net.hasor.cobble.schema.provider.bean.BeanSemantics.Options`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanSemantics.Options.withoutValidationAnnotations()` | `—` | `Options` |
| `BeanSemantics.Options.fieldsOnly()` | `—` | `boolean` |
| `BeanSemantics.Options.defaults()` | `—` | `Options` |
