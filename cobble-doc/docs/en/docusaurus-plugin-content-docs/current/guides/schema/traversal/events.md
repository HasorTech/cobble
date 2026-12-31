---
slug: /guides/schema-events
sidebar_position: 1
title: "API usage"
description: "All input formats share the Traverser API. Choose a starting point with visit or visitAt, register Processor callbacks and read the result from VisitResult."
keywords: ["Cobble", "Java 17", "cobble-schema", "Data traversal", "API usage", "AbstractTraverser", "visit", "visitAt", "Traverser", "Processor", "VisitContext", "Declaration", "TraversalMode", "DataKind", "Finding"]
---

## Bind the model {#example}

Choose a traverser for the input format and bind the model with `of`. This example uses `JsonTraverser` to read an order. The same traversal methods apply to the other input formats.

The order contains an `items` array. Each item declares a `quantity` field with a default of `1`. The input also includes an undeclared field, `debug`.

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

## Visit nodes {#result}

Pass the input and the processor to `visit`. In `enter`, `path` identifies the node in the input and `ctx.location()` identifies its declaration in the model. This processor prints only scalar values.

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

Array indexes start at zero. Both quantity paths point to one field declaration. For the undeclared `debug` field, `ctx.type()` and `ctx.location()` both return `null`.

## Selecting an entry {#entry}

`visit` starts at the supplied `Type` or the root type of the `Schema`. This schema contains a named structure and has no root type. Use `visitAt` to start at `Order`.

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

`visitAt` looks for a named type first, then a named structure. Input paths start at the root of the selected definition.

## Traversal scope {#mode}

The default `FULL` mode sends events for every input node. Use `SCHEMA_ONLY` to receive events only at declared positions.

```java
VisitResult result = reader.visit(input, TraversalMode.SCHEMA_ONLY, trace);
System.out.println(((Map<?, ?>) result.data()).containsKey("debug"));
```

```text
/items/0/quantity = 2 -> items[].quantity
/items/1/quantity = 3 -> items[].quantity
true
```

Only the two quantities trigger scalar callbacks. The result still contains `debug`. To remove undeclared fields, see [pruning](../processing/prune.md). A field declared in the model but missing from the input does not trigger a callback on its own.

## Event order {#lifecycle}

The traverser enters a parent before visiting its children in order. The following events lead from the root to the first quantity. The root path is the empty string.

```text
enter("")          -> object
  property("items")  -> enter("/items") -> array
    item(0)            -> enter("/items/0") -> object
      property("quantity") -> enter("/items/0/quantity")
                             -> leave -> processed
```

Each child finishes before the next one begins. Once all children finish, the parent receives `leave` and then `processed`. At the end of traversal, `visit` returns a `VisitResult`. Read the output through `data()`.

With a [Transformer](../processing/transform.md), `transform` follows that processor’s `enter`. Replacing a node skips child callbacks and `leave`. The replacement goes to `processed`. Dropped nodes receive no `processed` callback.

Use a [ResultProcessor](../processing/transform.md#api-result-processor) to handle the result once. It receives `finish` after the root node is processed. Read findings reported through `ctx.report` with `findings()` on the [VisitResult](../processing/clean.md#api-visit-result).

## Node context {#context}

| Information | `VisitContext` |
| --- | --- |
| Parent, field name or array index | `parent()`, `key()` |
| Actual shape | `dataKind()` distinguishes objects, arrays, scalars and nulls |
| Declared type, property and constraints | `type()`, `property()`, `constraints()` |
| Path relative to the model entry | `location()` |
| All declarations at this position | `declarations()` |

An array element can have a type without a named field, so `property()` may be null. Each processor receives one `enter` per position even when several declarations apply. Use `declarations()` to examine them all.

A field can match both a name and a regular expression. `Declaration.property()` returns the named field. `origin()` identifies the constraint that contributed another declaration.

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

## Original and processed values {#source}

In `processed`, the `value` parameter holds the result for the current node. `ctx.source()` returns the original value, and `ctx.hasSource()` indicates whether the input supplied the field.

The same order model now receives three items. The first supplies `1`, the second supplies an explicit `null`, and the third omits `quantity`. The [defaults processor](../processing/defaults.md) supplies `1` only for the third item.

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

The first and third items both yield `1`. Only the first supplied that value. For the second and third items, `source()` returns `null` in both cases, but `hasSource()` is `false` only for the third. An added object and all its descendants have no source.

`ctx.rootInput()` returns the complete input passed to `visit` or `visitAt`, here the JSON string `quantities`. Treat the original data as read-only.

## Method reference {#api}

### Traverser {#api-traverser}

`net.hasor.cobble.schema.traverse.Traverser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Traverser.visit(Object, Processor...)` | `data, processors` | `VisitResult` |
| `Traverser.visit(Object, TraversalMode, Processor...)` | `data, mode, processors` | `VisitResult` |
| `Traverser.visitAt(String, Object, Processor...)` | `reference, data, processors` | `VisitResult` |
| `Traverser.visitAt(String, Object, TraversalMode, Processor...)` | `reference, data, mode, processors` | `VisitResult` |

### AbstractTraverser {#api-abstract-traverser}

`net.hasor.cobble.schema.traverse.AbstractTraverser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractTraverser.visit(Object, TraversalMode, Processor...)` | `data, mode, processors` | `VisitResult` |
| `AbstractTraverser.visitAt(String, Object, TraversalMode, Processor...)` | `reference, data, mode, processors` | `VisitResult` |

### Processor {#api-processor}

`net.hasor.cobble.schema.traverse.Processor`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Finding.isError()` | `—` | `boolean` |
| `Finding.kind()` | `—` | `String` |
| `Finding.path()` | `—` | `String` |
| `Finding.message()` | `—` | `String` |
| `Finding.args()` | `—` | `Object[]` |
| `Finding.text()` | `—` | `String` |
