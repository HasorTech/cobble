---
slug: /guides/schema-bean
sidebar_position: 2
title: "Modeling from Java types · BeanProvider"
sidebar_label: "Modeling from Java types"
description: "Use BeanProvider to derive model types from Java reflection types, fields or parameters. Control member access, numeric ranges and annotation mapping."
keywords: ["Cobble", "Java 17", "cobble-schema", "Modeling from Java types", "BeanProvider", "BeanSemantics.Options"]
---

Pass `Order.class` to `BeanProvider.of` to derive the order type without constructing an order.

## Order classes {#example}

```java
public static class Order {
    public String orderNo;
    public List<OrderItem> items;
}

public static class OrderItem {
    public int quantity;
}
```

`List<OrderItem>` supplies the element type, so you can follow `items[]` to the item fields.

```text
Order
|-- orderNo       STRING
\-- items[]       OrderItem
    \-- quantity  INTEGER
```

## Deriving a type {#result-type}

```java
Type order = BeanProvider.of(Order.class);
Schema schema = new Schema("Shop");
schema.setRootType(order);
System.out.println(schema.getProperty("items[].quantity").getName());
```

```text
quantity
```

The result is a `net.hasor.cobble.schema.struct.Type`. You can also register it by name with `schema.addType("Order", order)`.

## Reusing a type {#reuse}

`BeanProvider` returns a frozen type. To require an order on each shipment, reuse the order type and mark the new field as required.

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

## Reflection inputs {#inputs}

To derive just the list, pass the reflected `items` field. Passing `List.class` alone loses the `OrderItem` type argument.

```java
Type items = BeanProvider.of(Order.class.getDeclaredField("items"));
System.out.println(items instanceof ArrayType);
```

```text
true
```

For a method parameter, pass its `java.lang.reflect.Parameter` to `BeanProvider.of`. The provider can read constraint annotations from the field or parameter along with its type.

| Input | Method | Information read |
| --- | --- | --- |
| `java.lang.reflect.Type` | `BeanProvider.of(type)` | Class, type arguments, inheritance, arrays, nested objects and recursive references |
| `java.lang.reflect.Field` | `BeanProvider.of(field)` | Generic field type and constraint annotations on the field |
| `java.lang.reflect.Parameter` | `BeanProvider.of(parameter)` | Parameterized type and constraint annotations on the parameter |

## Modeling options {#options}

Each input has an overload accepting `BeanSemantics.Options`. `Options.defaults()` prefers getters, disables numeric range inference and enables validation annotation mapping.

| Option | Effect |
| --- | --- |
| `AccessorPolicy.GETTER_FIRST` | Give getters priority when discovering readable properties |
| `AccessorPolicy.FIELDS_ONLY` | Determine members from fields |
| `deriveRanges` | Infer range constraints for supported Java numeric types |
| `mapValidationAnnotations` | Map supported validation annotations to model constraints |

`withoutValidationAnnotations()` returns new options with annotation mapping disabled. `fieldsOnly()` reports whether access is restricted to fields. Use the same policy for modeling and reading objects with `BeanTraverser`.

```java
BeanSemantics.Options options = new BeanSemantics.Options(
        BeanSemantics.AccessorPolicy.FIELDS_ONLY, false);
Type fields = BeanProvider.of(Order.class, options);
```

## Method reference {#api}

### BeanProvider {#api-bean-provider}

`net.hasor.cobble.schema.provider.bean.BeanProvider`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanProvider.of(Type)` | `type` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Type, BeanSemantics.Options)` | `type, options` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Parameter)` | `parameter` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Parameter, BeanSemantics.Options)` | `parameter, options` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Field)` | `field` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Field, BeanSemantics.Options)` | `field, options` | `net.hasor.cobble.schema.struct.Type` |

### BeanSemantics.Options {#api-bean-semantics-options}

`net.hasor.cobble.schema.provider.bean.BeanSemantics.Options`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanSemantics.Options.withoutValidationAnnotations()` | `—` | `Options` |
| `BeanSemantics.Options.fieldsOnly()` | `—` | `boolean` |
| `BeanSemantics.Options.defaults()` | `—` | `Options` |
