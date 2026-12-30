---
slug: /guides/schema-types
sidebar_position: 2
title: "Type system · Type"
sidebar_label: "Type system"
description: "Explore the eight direct subclasses of Type, what each represents and which members, elements, parameters or other types it refers to."
keywords: ["Cobble", "Java 17", "cobble-schema", "Type system", "Type", "BasicType", "AnyType", "EnumType", "StructureType", "ArrayType", "MapType", "ReferenceType", "FunctionType", "EnumElement", "Parameter", "ParameterMode"]
---

`Type` is the abstract base class for all types. Fields, array elements, map keys and values, function parameters and return values can all refer to a `Type`.

The inheritance tree lists every direct subclass of `Type`.

```text
Type                  Base type
|-- BasicType         Scalar value
|-- AnyType           Any value
|-- EnumType          Named values
|-- StructureType     Named members
|-- ArrayType         Indexed elements
|-- MapType           Key-value pairs
|-- ReferenceType     Type reference
\-- FunctionType      Function signature
```

Multiple declarations can share a type. Each type can carry its own description, [constraints](constraints.md) and [extension attributes](attributes.md). A flag records whether the type was inferred.

## Basic type · BasicType {#basic}

`BasicType` describes the kind of a single value. It has no fields or element list. The built-in types cover the following groups.

| Value semantics | `BasicType` constants |
| --- | --- |
| String or single character | `STRING`, `CHAR` |
| Boolean | `BOOLEAN` |
| General number or integer | `NUMBER`, `INTEGER` |
| Floating-point or high-precision decimal | `FLOAT`, `DECIMAL` |
| Date, time, date and time, duration | `DATE`, `TIME`, `DATETIME`, `DURATION` |
| Binary data | `BINARY` |
| Explicit null | `NULL` |
| No function return value | `VOID` |

Built-in types are read-only. A derived type refers to its base type and can have its own name, constraints and extension attributes. For example, a quantity and an identifier can both derive from `INTEGER` and keep separate definitions.

## Any type · AnyType {#any}

`AnyType` represents any value, including null. It has no members or element type. Like any other type, it can carry constraints.

Use `AnyType` for an unrestricted type, `BasicType.NULL` specifically for a null value, and `BasicType.VOID` for a function with no return value.

## Enumeration · EnumType {#enum}

`EnumType` describes a finite set of values through an underlying type and a collection of named elements. The underlying type determines how values are represented. The elements list the individual values.

Each `EnumElement` has a name and a value, with an optional description and extension attributes. For an integer order status, the element named `PAID` could have the value `1`. Element names must be unique within an enumeration.

## Object type · StructureType {#structure}

`StructureType` describes an object with named members. It refers to a [Structure](model.md#api-structure) that holds the fields and methods.

For example, the shipping and billing address fields can refer to the same address structure. The city and street fields only need to be declared once.

## Array type · ArrayType {#array}

`ArrayType` describes elements arranged by position. It records the collection kind and element type. The element type can itself be an `ArrayType`. Each additional level adds one dimension.

An array distinguishes an omitted element type from an explicit declaration of `AnyType`. Both represent elements with `AnyType`, but only the latter records an explicit element declaration.

## Map type · MapType {#map}

`MapType` describes entries organized by key. All entries share one key type and one value type.

For example, an inventory map can use product IDs as keys and stock quantities as values. Each product ID is a key, so the structure needs no separate field for each product.

## Reference type · ReferenceType {#reference}

`ReferenceType` holds a reference address and a rule for resolving the target type. The target can depend on the scope in which the reference occurs.

Fields can share a `StructureType` directly when the target structure is known. Use `ReferenceType` when the scope determines the target. A recursive definition can also refer back to itself.

## Function type · FunctionType {#function}

`FunctionType` describes a signature with an ordered parameter list, a return type and a variable-argument flag. The [Function](model.md#function) declaration holds the name and owner. The signature can describe a method, global function, stored function or stored procedure.

Each `Parameter` has a type and direction. It may also have a name, default, description, constraints and extension attributes. Named parameters must have distinct names within a signature.

| Direction | Meaning |
| --- | --- |
| `IN` | Receives an input value. This is the default. |
| `OUT` | Supplies an output value. |
| `INOUT` | Receives input and supplies an updated value. |

A function can have both output parameters and a return value. A function with no return value uses `BasicType.VOID`. A variable-argument signature must end with an input parameter.
