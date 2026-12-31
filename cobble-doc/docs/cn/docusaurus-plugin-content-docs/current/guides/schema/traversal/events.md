---
slug: /guides/schema-events
sidebar_position: 1
title: "遍历器用法"
description: "各类遍历器都实现 Traverser 接口。用 visit 或 visitAt 选择遍历入口，通过 Processor 接收节点回调，从 VisitResult 读取处理结果。"
keywords: ["Cobble", "Java 17", "cobble-schema", "数据遍历", "API 用法", "AbstractTraverser", "visit", "visitAt", "Traverser", "Processor", "VisitContext", "Declaration", "TraversalMode", "DataKind", "Finding"]
---

## 绑定模型 {#example}

根据输入格式选择遍历器，用 `of` 绑定模型。这里用 `JsonTraverser` 读取订单，其他输入格式使用同一套遍历方法。

订单的 `items` 是明细数组。每条明细的 `quantity` 默认值为 `1`。输入还包含模型未声明的 `debug` 字段。

```java
Structure item = new Structure("OrderItem");
item.addProperty("quantity", BasicType.INTEGER).setDefaultValue(1);
Structure order = new Structure("Order");
order.addProperty("items", new ArrayType(new StructureType(item)));
Traverser reader = JsonTraverser.of(new StructureType(order));

String input = """
        {"items":[{"quantity":2},{"quantity":3}],"debug":true}
        """;
```

## 访问节点 {#result}

把输入数据和处理器传给 `visit`。在 `enter` 中读取数据路径 `path` 和模型路径 `ctx.location()`。下例只打印标量。

```java
Processor trace = new Processor() {
    @Override
    public void enter(Type at, Object value, String path, VisitContext ctx) {
        if (ctx.dataKind() == DataKind.SCALAR) {
            System.out.println(path + " = " + value + " -> " + ctx.location());
        }
    }
};

reader.visit(input, trace);
```

```text
/items/0/quantity = 2 -> items[].quantity
/items/1/quantity = 3 -> items[].quantity
/debug = true -> null
```

数组下标从 0 开始。两条数据路径指向同一个字段定义。`debug` 在模型中没有声明，`ctx.type()` 和 `ctx.location()` 都返回 `null`。

## 指定入口 {#entry}

`visit` 从传给 `of` 的 `Type` 或 `Schema` 的根类型开始。下面的 `Schema` 只登记了具名结构，用 `visitAt` 选择 `Order` 作为入口。

```java
Schema shop = new Schema("Shop");
shop.addStructure(order);
Traverser catalog = JsonTraverser.of(shop);
VisitResult selected = catalog.visitAt("Order", input);
System.out.println(((Map<?, ?>) selected.data()).get("items"));
```

```text
[{quantity=2}, {quantity=3}]
```

`visitAt` 先查找同名类型，再查找同名结构。输入路径从所选定义的根开始。

## 遍历范围 {#mode}

默认的 `FULL` 会派发所有输入节点的事件。只关心模型已声明的位置时，传入 `SCHEMA_ONLY`。

```java
VisitResult result = reader.visit(input, TraversalMode.SCHEMA_ONLY, trace);
System.out.println(((Map<?, ?>) result.data()).containsKey("debug"));
```

```text
/items/0/quantity = 2 -> items[].quantity
/items/1/quantity = 3 -> items[].quantity
true
```

处理器只收到两个数量值的标量回调。结果中仍保留 `debug`。要移除未声明字段，见[数据裁剪](../processing/prune.md)。模型中声明但输入中缺失的字段不会自动触发回调。

## 事件顺序 {#lifecycle}

遍历器先访问父节点，再依次访问子节点。下面展示从根对象进入第一条明细的过程。根路径是空字符串。

```text
enter("")          -> object
  property("items")  -> enter("/items") -> array
    item(0)            -> enter("/items/0") -> object
      property("quantity") -> enter("/items/0/quantity")
                             -> leave -> processed
```

一个子节点的回调结束后才访问下一个。所有子节点结束后，父节点依次触发 `leave` 和 `processed`。整次遍历结束时，`visit` 返回 `VisitResult`，用 `data()` 取得结果。

使用 [Transformer](../processing/transform.md) 时，`transform` 紧跟该处理器的 `enter`。替换节点会跳过子节点回调和 `leave`，`processed` 收到替换值。删除的节点不会触发 `processed`。

整次遍历只需处理一次结果时，可以使用 [ResultProcessor](../processing/transform.md#api-result-processor)。它在根节点处理完毕后收到 `finish` 回调。处理器通过 `ctx.report` 提交的记录可从 [VisitResult](../processing/clean.md#api-visit-result) 的 `findings()` 中读取。

## 节点上下文 {#context}

| 要查看的内容 | `VisitContext` |
| --- | --- |
| 父节点、字段名或数组下标 | `parent()`、`key()` |
| 实际数据形态 | `dataKind()`，区分对象、数组、标量和空值 |
| 对应的类型、字段和约束 | `type()`、`property()`、`constraints()` |
| 相对于模型入口的路径 | `location()` |
| 当前位置的全部声明 | `declarations()` |

数组元素可以有类型但没有具名字段，因此 `property()` 可能为空。同一位置有多条候选声明时，每个节点处理器只收到一次 `enter`，可通过 `declarations()` 逐条读取。

同一个字段可以同时匹配名称和正则表达式。`Declaration.property()` 返回具名字段，`origin()` 标识引入其他声明的约束。

```java
Schema prices = JsonSchemaProvider.read("""
        {"type":"object","properties":{"cost":{"type":"number"}},
         "patternProperties":{"^co":{"minimum":0}}}
        """);
JsonTraverser.of(prices).visit("{\"cost\":5}", new Processor() {
    @Override
    public void enter(Type at, Object value, String path, VisitContext ctx) {
        if ("cost".equals(ctx.key())) {
            for (Declaration d : ctx.declarations()) {
                System.out.println(d.property() != null ? d.property().getName() : d.origin().getKind());
            }
        }
    }
});
```

```text
cost
patternProperties
```

## 原始值与处理结果 {#source}

`processed` 的参数 `value` 是当前节点的处理结果。`ctx.source()` 返回处理前的原始值，`ctx.hasSource()` 表示输入中是否有这个字段。

沿用上面的订单模型。第一条明细的 `quantity` 为 `1`，第二条显式传入 `null`，第三条省略该字段。[默认值处理器](../processing/defaults.md) 只为缺少 `quantity` 的第三条明细补入 `1`。

```java
String quantities = """
        {"items":[{"quantity":1},{"quantity":null},{}]}
        """;

Processor sources = new Processor() {
    @Override
    public void processed(Type at, Object value, String path, VisitContext ctx) {
        if ("quantity".equals(ctx.key())) {
            System.out.println(path + "  hasSource=" + ctx.hasSource()
                    + "  source=" + ctx.source() + "  value=" + value);
        }
    }
};
reader.visit(quantities, new DefaultProcessor(), sources);
```

```text
/items/0/quantity  hasSource=true  source=1  value=1
/items/1/quantity  hasSource=true  source=null  value=null
/items/2/quantity  hasSource=false  source=null  value=1
```

第一条和第三条明细的结果都是 `1`，只有第一条在输入中提供了这个值。第二条和第三条的 `source()` 都返回 `null`，只有第三条的 `hasSource()` 为 `false`。补入的对象及其子节点都没有原始值。

`ctx.rootInput()` 返回传给 `visit` 或 `visitAt` 的完整输入，本例中是 JSON 字符串 `quantities`。原始数据应当只读。

## 方法参考 {#api}

### Traverser {#api-traverser}

`net.hasor.cobble.schema.traverse.Traverser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Traverser.visit(Object, Processor...)` | `data, processors` | `VisitResult` |
| `Traverser.visit(Object, TraversalMode, Processor...)` | `data, mode, processors` | `VisitResult` |
| `Traverser.visitAt(String, Object, Processor...)` | `reference, data, processors` | `VisitResult` |
| `Traverser.visitAt(String, Object, TraversalMode, Processor...)` | `reference, data, mode, processors` | `VisitResult` |

### AbstractTraverser {#api-abstract-traverser}

`net.hasor.cobble.schema.traverse.AbstractTraverser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractTraverser.visit(Object, TraversalMode, Processor...)` | `data, mode, processors` | `VisitResult` |
| `AbstractTraverser.visitAt(String, Object, TraversalMode, Processor...)` | `reference, data, mode, processors` | `VisitResult` |

### Processor {#api-processor}

`net.hasor.cobble.schema.traverse.Processor`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Processor.forVisit()` | `—` | `Processor` |
| `Processor.enter(Type, Object, String, VisitContext)` | `at, value, path, ctx` | `void` |
| `Processor.object(Structure, Object, String, VisitContext)` | `at, value, path, ctx` | `void` |
| `Processor.property(String, Structure, Property, String, VisitContext)` | `name, owner, declared, path, ctx` | `void` |
| `Processor.array(ArrayType, String, VisitContext)` | `at, path, ctx` | `void` |
| `Processor.item(int, Type, String, VisitContext)` | `index, declared, path, ctx` | `void` |
| `Processor.leave(Type, Object, String, VisitContext)` | `at, value, path, ctx` | `void` |
| `Processor.processed(Type, Object, String, VisitContext)` | `at, value, path, ctx` | `void` |

### VisitContext {#api-visit-context}

`net.hasor.cobble.schema.traverse.VisitContext`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `VisitContext.rootInput()` | `—` | `Object` |
| `VisitContext.source()` | `—` | `Object` |
| `VisitContext.hasSource()` | `—` | `boolean` |
| `VisitContext.dataKind()` | `—` | `DataKind` |
| `VisitContext.type()` | `—` | `Type` |
| `VisitContext.property()` | `—` | `Property` |
| `VisitContext.parent()` | `—` | `VisitContext` |
| `VisitContext.key()` | `—` | `Object` |
| `VisitContext.constraints()` | `—` | `List<Constraint>` |
| `VisitContext.declarations()` | `—` | `List<Declaration>` |
| `VisitContext.report(Finding)` | `finding` | `void` |
| `VisitContext.replaced()` | `—` | `boolean` |
| `VisitContext.location()` | `—` | `SchemaPath` |

### Declaration {#api-declaration}

`net.hasor.cobble.schema.traverse.Declaration`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Declaration.type()` | `—` | `Type` |
| `Declaration.property()` | `—` | `Property` |
| `Declaration.location()` | `—` | `SchemaPath` |
| `Declaration.structure()` | `—` | `Structure` |
| `Declaration.constraints()` | `—` | `List<Constraint>` |
| `Declaration.origin()` | `—` | `Constraint` |
| `Declaration.parent()` | `—` | `Declaration` |
| `Declaration.scope()` | `—` | `List<Type>` |

### Finding {#api-finding}

`net.hasor.cobble.schema.traverse.Finding`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Finding.isError()` | `—` | `boolean` |
| `Finding.kind()` | `—` | `String` |
| `Finding.path()` | `—` | `String` |
| `Finding.message()` | `—` | `String` |
| `Finding.args()` | `—` | `Object[]` |
| `Finding.text()` | `—` | `String` |
