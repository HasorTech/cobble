---
slug: /guides/schema-bean-input
sidebar_position: 3
title: "遍历对象属性"
description: "用 BeanTraverser 遍历 Java 对象，比较 getter 和字段的读取结果，在回调中取得原始对象。"
keywords: ["Cobble", "Java 17", "cobble-schema", "遍历 Bean", "BeanTraverser", "BeanProvider", "BeanSemantics"]
---

`BeanTraverser` 逐层读取 Java 对象。用 [BeanProvider](../construction/bean.md) 从类中提取类型，再把要读取的实例传给 `visit`。

## 订单对象 {#example}

订单按箱记录数量，每箱 10 件。字段 `qty` 保存箱数，`getQty()` 返回件数。

使用[元数据解析器](../construction/bean.md#annotations)时，建模和遍历共用同一份 `BeanSemantics.Options`。遍历器按外部名称输出属性，跳过 `IGNORE` 和 `WRITE_ONLY` 属性。

```java
public static class Order {
    public int qty = 3;

    public int getQty() {
        return qty * 10;
    }
}
```

## 优先读取 getter {#result}

```java
Order order = new Order();
Type type = BeanProvider.of(Order.class);
BeanTraverser reader = BeanTraverser.of(type);
System.out.println(reader.visit(order).data());
```

```text
{qty=30}
```

## 直接读取字段 {#fields}

要读取箱数，建模和遍历时都选择只访问字段。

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

## 原始对象 {#source}

沿用默认策略。`rootInput()` 是传入的订单实例，`qty` 的 `source()` 是 getter 的返回值。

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

Bean 属性读出 `null` 时，遍历器按缺失字段处理，跳过这个属性。`Map` 中显式写入的 `null` 仍会触发[节点回调](events.md#source)。

## 方法参考 {#api}

### BeanTraverser {#api-bean-traverser}

`net.hasor.cobble.schema.traverse.bean.BeanTraverser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanTraverser.of(Schema)` | `document` | `BeanTraverser` |
| `BeanTraverser.of(Schema, boolean)` | `document, fieldsOnly` | `BeanTraverser` |
| `BeanTraverser.of(Schema, BeanSemantics.Options)` | `document, options` | `BeanTraverser` |
| `BeanTraverser.of(Type)` | `type` | `BeanTraverser` |
| `BeanTraverser.of(Type, boolean)` | `type, fieldsOnly` | `BeanTraverser` |
| `BeanTraverser.of(Type, BeanSemantics.Options)` | `type, options` | `BeanTraverser` |
