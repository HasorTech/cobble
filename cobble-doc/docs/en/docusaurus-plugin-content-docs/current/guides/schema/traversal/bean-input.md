---
slug: /guides/schema-bean-input
sidebar_position: 3
title: "Traverse a Java Bean"
description: "Visit a Java object with BeanTraverser, compare getter and field values and access the original object during a callback."
keywords: ["Cobble", "Java 17", "cobble-schema", "Traverse a Java Bean", "BeanTraverser", "BeanProvider", "BeanSemantics"]
---

`BeanTraverser` reads Java objects one level at a time. Use [BeanProvider](../construction/bean.md) to derive the type from a class, then pass an instance to `visit`.

## Order object {#example}

The order stores a count of boxes, each containing 10 units. The `qty` field holds the box count and `getQty()` returns the unit count.

When using a [metadata resolver](../construction/bean.md#annotations), pass the same `BeanSemantics.Options` to modeling and traversal. The traverser emits external names and skips properties marked `IGNORE` or `WRITE_ONLY`.

```java
public static class Order {
    public int qty = 3;

    public int getQty() {
        return qty * 10;
    }
}
```

## Reading the getter {#result}

```java
Order order = new Order();
Type type = BeanProvider.of(Order.class);
BeanTraverser reader = BeanTraverser.of(type);
System.out.println(reader.visit(order).data());
```

```text
{qty=30}
```

## Reading fields directly {#fields}

To read the number of boxes, select field access for both modeling and traversal.

```java
BeanSemantics.Options options = new BeanSemantics.Options(
        BeanSemantics.AccessorPolicy.FIELDS_ONLY, false);
Type stored = BeanProvider.of(Order.class, options);
BeanTraverser fields = BeanTraverser.of(stored, options);
System.out.println(fields.visit(order).data());
```

```text
{qty=3}
```

## Original object {#source}

With the default policy, `rootInput()` is the order instance and the source of `qty` is the value returned by the getter.

```java
reader.visit(order, new Processor() {
    @Override
    public void enter(Type at, Object value, String path, VisitContext ctx) {
        if ("/qty".equals(path)) {
            System.out.println(ctx.rootInput() == order);
            System.out.println(ctx.source());
        }
    }
});
```

```text
true
30
```

A bean property that reads as `null` is treated as absent and skipped. An explicit `null` in a `Map` still triggers a [node callback](events.md#source).

## Method reference {#api}

### BeanTraverser {#api-bean-traverser}

`net.hasor.cobble.schema.traverse.bean.BeanTraverser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanTraverser.of(Schema)` | `document` | `BeanTraverser` |
| `BeanTraverser.of(Schema, boolean)` | `document, fieldsOnly` | `BeanTraverser` |
| `BeanTraverser.of(Schema, BeanSemantics.Options)` | `document, options` | `BeanTraverser` |
| `BeanTraverser.of(Type)` | `type` | `BeanTraverser` |
| `BeanTraverser.of(Type, boolean)` | `type, fieldsOnly` | `BeanTraverser` |
| `BeanTraverser.of(Type, BeanSemantics.Options)` | `type, options` | `BeanTraverser` |
