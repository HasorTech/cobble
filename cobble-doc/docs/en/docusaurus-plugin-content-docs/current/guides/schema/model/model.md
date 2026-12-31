---
slug: /guides/schema-model
sidebar_position: 1
title: "Model structure · Schema"
sidebar_label: "Model structure"
description: "Explore how a catalog organizes definitions, how fields refer to nested structures and how functions group parameters and return types."
keywords: ["Cobble", "Java 17", "cobble-schema", "Model structure", "Schema", "Structure", "Member", "Property", "Function", "Type", "StructureType", "FunctionType", "AttributeBag"]
---

A `Schema` organizes definitions. A `Structure` groups the fields and methods of an object. A field’s type describes its value. A method’s type describes its signature.

The tree shows **inheritance** among the core classes. Only two subclasses of `Type` appear here, the object type and the function signature.

```text
AttributeBag           Extension attributes
|-- Schema             Definition catalog
|-- Structure          Object structure
|-- Member             Member base class
|   |-- Property       Field
|   \-- Function       Function or method
\-- Type               Type base class
    |-- StructureType  Object type
    \-- FunctionType   Function signature
```

## Extension attributes · AttributeBag {#metadata}

`AttributeBag` stores extension attributes for an individual declaration. Every class below it in the tree inherits this capability.

The bag holds key-value pairs. For example, a field can store its display label in its own bag. See [Attribute bag](attributes.md).

## Definition catalog · Schema {#api-schema}

A `Schema` groups reusable definitions in one catalog. It can register three kinds of definitions.

- **Object structures** (`Structure`) describe the members of named objects.
- **Named types** (`Type`) associate a catalog name with a type.
- **Global functions** (`Function`) belong directly to the catalog. Several functions can share a name.

The catalog can also designate one **root type** as the default entry point. It can represent an object, an array or a scalar value. A catalog used solely to collect definitions can omit the root type.

## Object structure · Structure {#api-structure}

A `Structure` describes the members of an object. It holds fields and methods in a list of `Member` declarations, preserving their order. Field names are unique within the structure. Methods can share a name.

**Field types** express nesting. When one object contains another, a field in the outer structure refers to the inner structure through a `StructureType`.

## Member {#api-member}

`Member` is the abstract base class for fields and methods. Each member has a name and a type, and can carry its own description, [constraints](constraints.md) and extension attributes.

A member declaration can have only one owner. Multiple members can share a type.

### Field · Property {#api-property}

A `Property` describes one value in an object. It refers to a `Type` and records whether the field is required, whether it has a default and what that default is.

A field has no member list of its own. Two fields referring to the same object structure share its nested members while keeping their own presence requirements and defaults.

### Function {#function}

A `Function` gives a name to a signature. A function owned by a `Structure` is a method. One owned by a `Schema` is a global function.

Each function refers to one `FunctionType`. The declaration holds the name and owner. The signature holds the parameters and return type.

## Type {#type}

`Type` is the abstract base class for all types. Fields, array elements, function parameters and return values can each refer to a type.

- A scalar type describes a single value and has no object members.
- An array has an element type. A map declares a key type and a value type.

### Object type · StructureType {#api-structure-type}

A `StructureType` lets a `Structure` serve as the type of a field, an array element or the model root. It refers to one structure, which retains its own member list.

Several positions can refer to the same structure. A field can also refer back to its enclosing structure through a `StructureType`, forming a recursive definition.

### Function signature · FunctionType {#function-type}

A `FunctionType` describes the parameters a function takes and the type it returns. A signature contains an ordered list of parameters, one return type and a flag for variable arguments.

Each `Parameter` has its own type and direction. It can also carry a name, a default and constraints. A function with no parameters has an empty parameter list. A function that returns no value uses `BasicType.VOID` as its return type.

See the [type system](types.md) for the internal structure of other types.

## Fields and methods in an order {#dispatch}

<details>
<summary>Specify the warehouse for dispatch</summary>

The order field `warehouse` and the first parameter of `dispatch(from, items...)` each have a default warehouse. When the custom rule `explicitWarehouse` is active, the example clears both defaults.

Save as `src/main/java/OrderDispatch.java`.

```java
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Function;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.FunctionType;
import net.hasor.cobble.schema.struct.types.Parameter;

public class OrderDispatch {
    public static void main(String[] args) {
        Schema schema = new Schema("Shop");
        schema.setDescription("Order service");
        Structure order = new Structure("Order");
        order.setDescription("Purchase order");
        schema.addStructure(order);
        Property warehouse = order.addProperty("warehouse", BasicType.STRING);
        warehouse.setDefaultValue("A");

        FunctionType dispatch = new FunctionType(BasicType.VOID);
        Parameter from = new Parameter("from", BasicType.STRING);
        from.setDescription("Source warehouse");
        from.setDefaultValue(warehouse.getDefaultValue());
        from.addConstraint(new Constraint("minLength", 1));
        dispatch.addParameter(from);
        dispatch.addParameter(new Parameter("items", BasicType.STRING));
        dispatch.setVariableArguments(true);
        order.addFunction(new Function("dispatch", dispatch));

        System.out.println(schema.getName() + " / " + schema.getDescription());
        System.out.println(warehouse.getDeclaringStructure().getDescription() + " / " + warehouse.getName());
        System.out.println(order.getFunctions().get(0).getName() + "[" + from.getIndex() + "] "
                + from.getMode() + " " + from.getDescription() + " = " + from.getDefaultValue());

        schema.addConstraint(new Constraint("explicitWarehouse", true));
        if (schema.getConstraints("explicitWarehouse").stream().anyMatch(c -> Boolean.TRUE.equals(c.getValue()))) {
            warehouse.clearDefaultValue();
            from.clearDefaultValue();
        }
        schema.freeze();
        System.out.println("Defaults remaining = " + (warehouse.hasDefaultValue() || from.hasDefaultValue()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=OrderDispatch
```

```text
Shop / Order service
Purchase order / warehouse
dispatch[0] IN Source warehouse = A
Defaults remaining = false
```

The field uses `getDeclaringStructure()` to find the order that owns it. Parameters receive a zero-based index when added to the signature. Since `from` copied the field default, it keeps that value until the code calls `from.clearDefaultValue()`.

</details>

## Method reference {#api}

### Catalogs and object structures {#api-definitions}

<details>
<summary>Schema · 19 signatures</summary>

`net.hasor.cobble.schema.struct.Schema`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Schema.getName()` | `—` | `String` |
| `Schema.getRootType()` | `—` | `Type` |
| `Schema.setRootType(Type)` | `type` | `void` |
| `Schema.setRootType(Structure)` | `structure` | `void` |
| `Schema.addStructure(Structure)` | `structure` | `void` |
| `Schema.findStructure(String)` | `name` | `Structure` |
| `Schema.getStructures()` | `—` | `List<Structure>` |
| `Schema.addType(String, Type)` | `name, type` | `void` |
| `Schema.findType(String)` | `name` | `Type` |
| `Schema.getTypes()` | `—` | `Map<String, Type>` |
| `Schema.addFunction(Function)` | `function` | `void` |
| `Schema.getFunctions()` | `—` | `List<Function>` |
| `Schema.getFunctions(String)` | `name` | `List<Function>` |
| `Schema.getProperty(String)` | `path` | `Property` |
| `Schema.freeze()` | `—` | `Schema` |
| `Schema.getDescription()` | `—` | `String` |
| `Schema.setDescription(String)` | `description` | `void` |
| `Schema.getConstraints()` | `—` | `List<Constraint>` |
| `Schema.addConstraint(Constraint)` | `constraint` | `void` |

</details>

<details>
<summary>Structure · 14 signatures</summary>

`net.hasor.cobble.schema.struct.Structure`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Structure.getName()` | `—` | `String` |
| `Structure.getMembers()` | `—` | `List<Member>` |
| `Structure.getProperties()` | `—` | `List<Property>` |
| `Structure.getProperty(String)` | `name` | `Property` |
| `Structure.addProperty(String, Type)` | `name, type` | `Property` |
| `Structure.addProperty(String, Structure)` | `name, structure` | `Property` |
| `Structure.addProperty(Property)` | `property` | `void` |
| `Structure.addFunction(Function)` | `function` | `void` |
| `Structure.getFunctions()` | `—` | `List<Function>` |
| `Structure.getFunctions(String)` | `name` | `List<Function>` |
| `Structure.getDescription()` | `—` | `String` |
| `Structure.setDescription(String)` | `description` | `void` |
| `Structure.getConstraints()` | `—` | `List<Constraint>` |
| `Structure.addConstraint(Constraint)` | `constraint` | `void` |

</details>

### Field and function declarations {#api-members}

<details>
<summary>Member, Property, Function · 15 signatures</summary>

`net.hasor.cobble.schema.struct.Member`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Member.getName()` | `—` | `String` |
| `Member.getType()` | `—` | `Type` |
| `Member.getDeclaringStructure()` | `—` | `Structure` |
| `Member.getDescription()` | `—` | `String` |
| `Member.setDescription(String)` | `description` | `void` |
| `Member.getConstraints()` | `—` | `List<Constraint>` |
| `Member.addConstraint(Constraint)` | `constraint` | `void` |

`net.hasor.cobble.schema.struct.Property`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Property.getType()` | `—` | `Type` |
| `Property.isRequired()` | `—` | `boolean` |
| `Property.setRequired(boolean)` | `required` | `void` |
| `Property.hasDefaultValue()` | `—` | `boolean` |
| `Property.getDefaultValue()` | `—` | `Object` |
| `Property.setDefaultValue(Object)` | `value` | `void` |
| `Property.clearDefaultValue()` | `—` | `void` |

`net.hasor.cobble.schema.struct.Function`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Function.getType()` | `—` | `FunctionType` |

</details>
