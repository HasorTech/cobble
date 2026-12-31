---
slug: /guides/schema-lookup
sidebar_position: 5
title: "Definition lookup · Searchable"
sidebar_label: "Definition lookup"
description: "Use schema.findProperty to find field declarations and paths by name. Look up an exact path, filter required fields, locate shared declarations and limit recursion."
keywords: ["Cobble", "Java 17", "cobble-schema", "Definition lookup", "Searchable", "FindResult", "findProperty", "getProperty", "findPaths", "ModelLinks"]
---

Use `schema.findProperty("city")` to find every field named `city` and its path.

## Example schema {#cities}

In the [order model](../construction/build.md#register), the customer’s address and each item’s delivery address share the same `Address` structure. The `items` field holds an array of order items.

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

## Find by name {#lookup}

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

`getTarget()` returns the field declaration and `getPath()` gives its location in the model. The `[]` segment represents the array element declaration. The path appears once regardless of the number of order items.

## Find by path {#path}

Use the full path to get just the city in an item’s delivery address.

```java
Property city = schema.getProperty("items[].shipTo.city");
```

For a valid path with no matching field, `getProperty()` returns `null`. A name search with no matches returns an empty list.

## Filter by condition {#filter}

Suppose only `orderNo` and `quantity` are required.

```java
for (FindResult<Property> match : schema.findProperty(Property::isRequired)) {
    System.out.println(match.getPath());
}
```

```text
orderNo
items[].quantity
```

A form can group required fields by parent path. The empty path from `getRoot()` represents the order. Use the path from `getParent()` as a map key.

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

## Find all references {#references}

Pass the `city` declaration from the customer’s address to `findPaths()` to find every place that uses it.

```java
Property city = schema.getProperty("customer.address.city");
System.out.println(schema.findPaths(city));
// [customer.address.city, items[].shipTo.city]
```

A different field with the same name is excluded.

## Search a structure {#structure}

If `Address` is registered in the catalog, start the search there to get paths relative to `Address`.

```java
Structure address = schema.findStructure("Address");
for (FindResult<Property> match : address.findProperty("city")) {
    System.out.println(match.getPath());  // city
}
```

## Limit search depth {#depth}

The path `customer.address.city` has three segments. The path `items[].shipTo.city` has four because `items` and `[]` count separately. A depth limit of 3 finds only the customer’s city.

```java
for (FindResult<Property> match : schema.findProperty("city", 3)) {
    System.out.println(match.getPath());  // customer.address.city
}
```

By default, lookup stops expanding a recursive reference when it reaches a declaration already visited on the current path. Set a maximum depth to follow recursive references up to that limit.

## Other declarations {#declarations}

Before freezing the model, set a minimum quantity and register a global `submit` function. For a field constraint, the parent path identifies the field. For a global function, the final segment gives its zero-based position in the list of global functions.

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

Use `schema.find(Property.class, field -> field.getName().startsWith("order"))` to find fields by name prefix.

## Method reference {#api}

### Searchable {#api-searchable}

`net.hasor.cobble.schema.struct.search.Searchable`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FindResult.getTarget()` | `—` | `T` |
| `FindResult.getPath()` | `—` | `SchemaPath` |

### ModelLinks {#api-model-links}

`net.hasor.cobble.schema.struct.search.ModelLinks`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ModelLinks.checkedNodes(Schema)` | `schema` | `Set<AttributeBag>` |
| `ModelLinks.children(AttributeBag, int, BiConsumer<PathSegment, AttributeBag>)` | `node, offset, next` | `void` |
