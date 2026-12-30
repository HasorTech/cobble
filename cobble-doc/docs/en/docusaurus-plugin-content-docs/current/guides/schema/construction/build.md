---
slug: /guides/schema-build
sidebar_position: 1
title: "Modeling in code · Schema"
sidebar_label: "Modeling in code"
description: "Declare nested fields and an array of order items, reuse one address structure, set the schema root and freeze the model."
keywords: ["Cobble", "Java 17", "cobble-schema", "Building a model by hand", "Schema", "Structure", "Property", "StructureType", "Function", "freeze"]
---

Use `Structure` to declare the parts of the `Order` model used in [definition lookup](../model/lookup.md).

## Order structure {#create}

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

The customer address and the shipping address of each item share one `Address` definition. Declare it once and pass it to both `address` and `shipTo`.

## Declaring fields {#fields}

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

`addProperty` accepts a nested structure directly. For an array, wrap the item in `StructureType` to describe one element and pass that type to `ArrayType`.

```java
Structure order = new Structure("Order");
order.addProperty("orderNo", BasicType.STRING).setRequired(true);
order.addProperty("customer", customer);
order.addProperty("items", new ArrayType(new StructureType(item)));
```

Field names must be unique within a structure. Create a separate field for each use of a shared type. For circular references, create all structures before adding fields that refer to each other.

## Setting the root {#register}

```java
Schema schema = new Schema("Shop");
schema.setRootType(order);
schema.addStructure(address);
```

`setRootType(order)` sets the starting point for paths. Registering `address` with `addStructure` makes `Address` available by name. Both paths work even if you skip registration.

Use `addType(name, type)` to register a named type. Structures and types have separate indexes. Registering the same instance under the same name twice has no effect. A different instance under that name raises `IllegalArgumentException`.

## Checking field paths {#paths}

`items[]` selects the array element declaration. Read `city` through both paths to confirm that the customer and shipping addresses share the same field definition.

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

A `SchemaPath` consists of `PathSegment` objects. Use `getSegments()` to read them and `PathKind` to identify fields or array elements. For a field name containing a dot or starting with `@`, use `["address.city"]` or `["@currency"]`. See [definition lookup](../model/lookup.md).

## Field constraints {#scope}

Every item requires `quantity`. To declare a minimum of one, attach a [constraint](../model/constraints.md) to that field.

```java
quantity.addConstraint(new Constraint("minimum", 1));
```

`setRequired(true)` controls presence. The field type determines whether `null` is allowed. Set a default with `setDefaultValue(value)`. An explicit `null` still counts as a default. Remove it with `clearDefaultValue()`.

## Attributes {#attributes}

Store a display label in the field’s [attribute bag](../model/attributes.md). It applies only to the quantity field.

```java
quantity.setAttribute("label", "Quantity");
```

## Declaring a function {#attach}

To look up orders by number, describe the return type and parameters with `FunctionType` and register the function in the catalog.

```java
FunctionType lookup = new FunctionType(new StructureType(order));
lookup.addParameter(new Parameter("orderNo", BasicType.STRING));
schema.addFunction(new Function("findOrder", lookup));
```

Use `Structure.addFunction` for a method on an object.

## Freezing the model {#freeze}

```java
schema.freeze();
```

`freeze()` checks the declarations and makes the root, the registered definitions and the declarations they reference read-only. This includes the shared `Address`. Further changes to it raise `IllegalStateException`.

## Method reference {#api}

### SchemaPath {#api-schema-path}

`net.hasor.cobble.schema.struct.search.SchemaPath`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `PathSegment.getKind()` | `—` | `PathKind` |
| `PathSegment.getName()` | `—` | `String` |
| `PathSegment.getIndex()` | `—` | `int` |
| `PathSegment.equals(Object)` | `obj` | `boolean` |
| `PathSegment.hashCode()` | `—` | `int` |
| `PathSegment.toString()` | `—` | `String` |
