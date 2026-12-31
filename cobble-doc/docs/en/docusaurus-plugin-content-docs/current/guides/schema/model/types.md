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

## Containers and references {#history}

<details>
<summary>Track status changes by order ID</summary>

The map uses order IDs as keys and chronological arrays of statuses as values. The example marks the map shape as inferred with `setInferred(true)`. The array references `Status` before the catalog registers its enum definition.

Save as `src/main/java/StatusHistory.java`.

```java
import java.util.List;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.TypeResolver;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.EnumElement;
import net.hasor.cobble.schema.struct.types.EnumType;
import net.hasor.cobble.schema.struct.types.MapType;
import net.hasor.cobble.schema.struct.types.ReferenceType;

public class StatusHistory {
    public static void main(String[] args) {
        Schema schema = new Schema("Shop");
        TypeResolver catalog = schema::findType;
        String name = "Status";
        ReferenceType state = new ReferenceType(name, scope -> catalog.resolve(name));
        ArrayType history = new ArrayType(state);
        MapType byOrder = new MapType(BasicType.STRING, history);
        byOrder.setInferred(true);
        schema.setRootType(byOrder);

        EnumType status = new EnumType(BasicType.INTEGER);
        status.addElement(new EnumElement("NEW", 0));
        status.addElement(new EnumElement("PAID", 1));
        status.getElement("NEW").setDescription("Created");
        status.getElement("PAID").setDescription("Payment received");
        schema.addType(name, status);

        EnumType target = (EnumType) state.resolve(List.of(byOrder, history));
        System.out.println("Order ID = " + ((BasicType) byOrder.getKeyType()).getName());
        System.out.println(state.getReference() + "[]".repeat(history.getDimensions())
                + " / " + ((BasicType) target.getUnderlyingType()).getName());
        for (EnumElement item : target.getElements()) {
            System.out.println(item.getValue() + " " + item.getName() + " / " + item.getDescription());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StatusHistory
```

```text
Order ID = STRING
Status[] / INTEGER
0 NEW / Created
1 PAID / Payment received
```

`getReference()` reads the reference name. Calling `resolve()` runs the lookup rule defined on the reference, which finds the named type in the catalog. Here `Status[]` is a one-dimensional array with integer status values.

</details>

## Method reference {#api}

### Type base class and scalar types {#api-type}

<details>
<summary>Type, BasicType · 11 signatures</summary>

`net.hasor.cobble.schema.struct.Type`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Type.getResolver()` | `—` | `TypeResolver` |
| `Type.setResolver(TypeResolver)` | `resolver` | `void` |
| `Type.isInferred()` | `—` | `boolean` |
| `Type.setInferred(boolean)` | `inferred` | `void` |
| `Type.getDescription()` | `—` | `String` |
| `Type.setDescription(String)` | `description` | `void` |
| `Type.getConstraints()` | `—` | `List<Constraint>` |
| `Type.addConstraint(Constraint)` | `constraint` | `void` |

`net.hasor.cobble.schema.struct.types.BasicType`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicType.getName()` | `—` | `String` |
| `BasicType.getBaseType()` | `—` | `BasicType` |
| `BasicType.getPrimitive()` | `—` | `BasicType` |

</details>

### Enumerations and elements {#api-enum}

<details>
<summary>EnumType, EnumElement · 8 signatures</summary>

`net.hasor.cobble.schema.struct.types.EnumType`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EnumType.getUnderlyingType()` | `—` | `Type` |
| `EnumType.addElement(EnumElement)` | `element` | `void` |
| `EnumType.getElements()` | `—` | `List<EnumElement>` |
| `EnumType.getElement(String)` | `name` | `EnumElement` |

`net.hasor.cobble.schema.struct.types.EnumElement`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EnumElement.getName()` | `—` | `String` |
| `EnumElement.getValue()` | `—` | `Object` |
| `EnumElement.getDescription()` | `—` | `String` |
| `EnumElement.setDescription(String)` | `description` | `void` |

</details>

### Object and container types {#api-structure-and-containers}

<details>
<summary>StructureType, ArrayType, MapType · 7 signatures</summary>

`net.hasor.cobble.schema.struct.types.StructureType`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StructureType.getStructure()` | `—` | `Structure` |

`net.hasor.cobble.schema.struct.types.ArrayType`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ArrayType.hasElementType()` | `—` | `boolean` |
| `ArrayType.getElementType()` | `—` | `Type` |
| `ArrayType.getCollectionType()` | `—` | `String` |
| `ArrayType.getDimensions()` | `—` | `int` |

`net.hasor.cobble.schema.struct.types.MapType`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MapType.getKeyType()` | `—` | `Type` |
| `MapType.getValueType()` | `—` | `Type` |

</details>

### Function signatures and parameters {#api-function-type}

<details>
<summary>FunctionType, Parameter · 17 signatures</summary>

`net.hasor.cobble.schema.struct.types.FunctionType`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FunctionType.getReturnType()` | `—` | `Type` |
| `FunctionType.addParameter(Parameter)` | `parameter` | `void` |
| `FunctionType.getParameters()` | `—` | `List<Parameter>` |
| `FunctionType.isVariableArguments()` | `—` | `boolean` |
| `FunctionType.setVariableArguments(boolean)` | `variableArguments` | `void` |

`net.hasor.cobble.schema.struct.types.Parameter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Parameter.getIndex()` | `—` | `int` |
| `Parameter.getName()` | `—` | `String` |
| `Parameter.getType()` | `—` | `Type` |
| `Parameter.getMode()` | `—` | `ParameterMode` |
| `Parameter.getDescription()` | `—` | `String` |
| `Parameter.setDescription(String)` | `description` | `void` |
| `Parameter.hasDefaultValue()` | `—` | `boolean` |
| `Parameter.getDefaultValue()` | `—` | `Object` |
| `Parameter.setDefaultValue(Object)` | `value` | `void` |
| `Parameter.clearDefaultValue()` | `—` | `void` |
| `Parameter.getConstraints()` | `—` | `List<Constraint>` |
| `Parameter.addConstraint(Constraint)` | `constraint` | `void` |

</details>
