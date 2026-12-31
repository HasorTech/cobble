---
slug: /guides/schema-model
sidebar_position: 1
title: "定义与成员"
description: "从定义目录到对象成员，了解字段如何引用嵌套结构、函数如何组织参数和返回类型，以及哪些定义可以共享。"
keywords: ["Cobble", "Java 17", "cobble-schema", "模型结构", "Schema", "Structure", "Member", "Property", "Function", "Type", "StructureType", "FunctionType", "AttributeBag"]
---

`Schema` 组织定义，`Structure` 组织对象的成员。成员分为字段和方法。字段的类型描述它保存的值，方法的类型描述它的签名。

下图展示核心类的**继承关系**。其中 `Type` 只列出结构类型和函数签名两个子类。

```text
AttributeBag           属性袋
|-- Schema             定义目录
|-- Structure          对象结构
|-- Member             成员基类
|   |-- Property       字段
|   \-- Function       成员方法或全局函数
\-- Type               类型基类
    |-- StructureType  结构类型
    \-- FunctionType   函数签名
```

## 属性袋 · AttributeBag {#metadata}

`AttributeBag` 是这些声明的共同基类，为每个声明单独保存扩展属性。

属性以键值对的形式存放。例如，字段的显示名称可以保存在字段自己的属性袋中。详见[属性袋](attributes.md)。

## 定义目录 · Schema {#api-schema}

`Schema` 把一组可复用的定义组织在同一个目录中。目录可以登记三类定义。

- **对象结构** `Structure`，按结构名称登记，每个结构拥有自己的成员列表。
- **具名类型** `Type`，为一个类型指定在目录中使用的名称。
- **全局函数** `Function`，直接归属于目录，可以有多个同名声明。

目录还可以指定一个**根类型**作为模型的默认入口。它可以描述一个对象、一个数组或一个基本值。只用于共享定义的目录可以没有根类型。

## 对象结构 · Structure {#api-structure}

`Structure` 描述一个对象有哪些成员。它按声明顺序保存一组 `Member`，其中可以有字段，也可以有方法。同一结构内的字段名唯一，方法可以同名。

对象的嵌套由**字段的类型**表达。一个对象包含另一个对象时，外层结构声明一个字段，该字段通过 `StructureType` 引用内层结构。

## 成员 · Member {#api-member}

`Member` 是字段和方法共有的抽象基类。每个成员都有名称和类型，可以单独保存说明、[约束](constraints.md)和扩展属性。

一个成员声明只能归属一处。多个成员可以共用同一个类型。

### 字段 · Property {#api-property}

`Property` 描述对象中的一个值。它引用一个 `Type`，并记录字段是否必填、是否有默认值以及默认值的内容。

字段本身没有成员列表。两个字段引用同一个对象结构时，它们共享内层的成员定义，仍可分别声明必填性和默认值。

### 函数 · Function {#function}

`Function` 为一个函数签名赋予名称。它归属于 `Structure` 时是成员方法，归属于 `Schema` 时是全局函数。

每个函数引用一个 `FunctionType`。函数声明保存名称和归属，签名保存参数和返回类型。

## 类型 · Type {#type}

`Type` 是所有类型的抽象基类。字段、数组元素、函数参数和返回值都能引用类型。

- 基本类型描述单个值，没有对象成员。
- 数组类型包含一个元素类型，映射类型分别声明键类型和值类型。

### 结构类型 · StructureType {#api-structure-type}

`StructureType` 让一个 `Structure` 可以用在需要类型的位置，例如字段、数组元素或根类型。它只引用一个结构，成员列表保留在被引用的结构上。

多个位置可以引用同一份结构。结构中的字段也能通过 `StructureType` 引用所属结构，从而表达递归关系。

### 函数签名 · FunctionType {#function-type}

`FunctionType` 描述调用一个函数需要哪些参数、返回什么类型。签名包含按顺序排列的参数列表、一个返回类型和一个可变参数标记。

每个 `Parameter` 都有自己的类型和输入输出方向，还可以带有名称、默认值和约束。无参函数的参数列表为空，没有返回值的函数用 `BasicType.VOID` 表示返回类型。

其他类型的内部结构见[类型体系](types.md)。

## 字段与方法示例 {#dispatch}

<details>
<summary>订单发货时指定仓库</summary>

订单的 `warehouse` 字段和 `dispatch(from, items...)` 方法的首个参数各有一份默认仓库。启用自定义规则 `explicitWarehouse` 后，示例分别清除这两处默认值。

保存为 `src/main/java/OrderDispatch.java`。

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

字段通过 `getDeclaringStructure()` 找到所属订单。参数加入签名时获得从 0 开始的序号。`from` 复制了字段的默认值，清除字段的默认值后，参数仍保留原值，直到调用 `from.clearDefaultValue()`。

</details>

## 方法参考 {#api}

### 定义目录与对象结构 {#api-definitions}

<details>
<summary>Schema 的 19 个方法签名</summary>

`net.hasor.cobble.schema.struct.Schema`

| 方法签名 | 参数名 | 返回类型 |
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
<summary>Structure 的 14 个方法签名</summary>

`net.hasor.cobble.schema.struct.Structure`

| 方法签名 | 参数名 | 返回类型 |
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

### 字段与函数声明 {#api-members}

<details>
<summary>Member、Property、Function 的 15 个方法签名</summary>

`net.hasor.cobble.schema.struct.Member`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Member.getName()` | `—` | `String` |
| `Member.getType()` | `—` | `Type` |
| `Member.getDeclaringStructure()` | `—` | `Structure` |
| `Member.getDescription()` | `—` | `String` |
| `Member.setDescription(String)` | `description` | `void` |
| `Member.getConstraints()` | `—` | `List<Constraint>` |
| `Member.addConstraint(Constraint)` | `constraint` | `void` |

`net.hasor.cobble.schema.struct.Property`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Property.getType()` | `—` | `Type` |
| `Property.isRequired()` | `—` | `boolean` |
| `Property.setRequired(boolean)` | `required` | `void` |
| `Property.hasDefaultValue()` | `—` | `boolean` |
| `Property.getDefaultValue()` | `—` | `Object` |
| `Property.setDefaultValue(Object)` | `value` | `void` |
| `Property.clearDefaultValue()` | `—` | `void` |

`net.hasor.cobble.schema.struct.Function`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Function.getType()` | `—` | `FunctionType` |

</details>
