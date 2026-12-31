---
slug: /guides/schema-types
sidebar_position: 2
title: "类型体系"
description: "从 Type 的八个直接子类了解类型体系，区分基本值、枚举、结构、容器、引用和函数签名各自包含的声明。"
keywords: ["Cobble", "Java 17", "cobble-schema", "类型体系", "Type", "BasicType", "AnyType", "EnumType", "StructureType", "ArrayType", "MapType", "ReferenceType", "FunctionType", "EnumElement", "Parameter", "ParameterMode"]
---

`Type` 是所有类型的抽象基类。字段、数组元素、映射的键和值、函数参数和返回值都可以引用一个 `Type`。

下图按继承关系列出 `Type` 的全部直接子类。

```text
Type                  类型基类
|-- BasicType         基本值
|-- AnyType           任意值
|-- EnumType          具名枚举项
|-- StructureType     具名成员组成的对象
|-- ArrayType         按位置排列的元素
|-- MapType           键值对
|-- ReferenceType     引用目标类型
\-- FunctionType      函数签名
```

同一个类型可以被多处引用。每个类型可以有自己的说明、[约束](constraints.md)和[扩展属性](attributes.md)。还可以用推断标记区分显式声明和推断得到的类型。

## 基本类型 · BasicType {#basic}

`BasicType` 描述单个值的种类。它没有字段或元素列表。内置的基本类型按用途分为以下几组。

| 取值语义 | `BasicType` 常量 |
| --- | --- |
| 字符串、单个字符 | `STRING`、`CHAR` |
| 布尔值 | `BOOLEAN` |
| 通用数值、整数 | `NUMBER`、`INTEGER` |
| 浮点数、高精度十进制数 | `FLOAT`、`DECIMAL` |
| 日期、时间、日期时间、时长 | `DATE`、`TIME`、`DATETIME`、`DURATION` |
| 二进制数据 | `BINARY` |
| 显式空值 | `NULL` |
| 函数没有返回值 | `VOID` |

内置类型只读。派生类型保留对基础类型的引用，可以有自己的名称、约束和扩展属性。例如，数量和编号都可以从 `INTEGER` 派生，各自保留独立的定义。

## 任意类型 · AnyType {#any}

`AnyType` 表示一个位置可以是任意值，包括空值。它本身没有成员或元素类型，可以像其他类型一样附加约束。

`BasicType.NULL` 专门表示空值，`BasicType.VOID` 表示函数没有返回值。

## 枚举类型 · EnumType {#enum}

`EnumType` 用一个底层类型和一组具名枚举项描述有限的取值范围。底层类型说明枚举值如何表示，枚举项列出具体的值。

每个 `EnumElement` 都有名称和实际值，还可以有说明和扩展属性。例如，订单状态以整数表示时，枚举项 `PAID` 的值可以是 `1`。同一枚举内的名称必须唯一。

## 结构类型 · StructureType {#structure}

`StructureType` 描述具有具名成员的对象。它引用一个 [Structure](model.md#api-structure)，字段和方法保存在这个结构中。

例如，收货地址和账单地址是两个不同的字段，都可以引用同一个地址结构。地址中的城市、街道等字段只需声明一次。

## 数组类型 · ArrayType {#array}

`ArrayType` 描述按位置排列的一组元素。它记录集合种类和元素类型。元素类型可以继续是 `ArrayType`，每嵌套一层，数组就增加一个维度。

省略元素类型时，数组以 `AnyType` 表示元素，同时保留“未声明”的状态。显式指定 `AnyType` 时，数组会记录这份元素声明。

## 映射类型 · MapType {#map}

`MapType` 描述按键组织的条目，包含一个键类型和一个值类型。所有条目共用这两份类型声明。

例如，按商品编号记录库存时，商品编号是键，库存数量是值。新增商品时无需在结构中增加字段。

## 引用类型 · ReferenceType {#reference}

`ReferenceType` 保存引用地址和确定目标类型的规则。目标可以随当前作用域而变化。

目标结构已经确定时，多个字段可以直接共用一个 `StructureType`。递归结构也可以用 `ReferenceType` 表达指向自身的引用。

## 函数类型 · FunctionType {#function}

`FunctionType` 描述函数签名，包含有序参数列表、返回类型和可变参数标记。[Function](model.md#function) 保存函数名称和归属。成员方法、全局函数、存储函数和存储过程都可以用这种签名描述。

每个 `Parameter` 有自己的类型和方向，还可以声明名称、默认值、说明、约束和扩展属性。具名参数在同一签名中不能重名。

| 参数方向 | 含义 |
| --- | --- |
| `IN` | 接收输入值，默认方向 |
| `OUT` | 传出结果 |
| `INOUT` | 接收输入值并传出更新后的值 |

输出参数和函数返回值可以同时存在。无返回值时，返回类型为 `BasicType.VOID`。可变参数签名的最后一个参数必须是输入参数。

## 容器与引用示例 {#history}

<details>
<summary>按订单编号记录状态变化</summary>

映射的键是订单编号，值是按时间排列的状态数组。示例用 `setInferred(true)` 标记从数据推断出的映射结构。数组先引用 `Status`，再向目录登记枚举定义。

保存为 `src/main/java/StatusHistory.java`。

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

`getReference()` 读取引用名称。`resolve()` 调用示例中的解析规则，按名称在目录中查找目标类型。这里的 `Status[]` 是一维数组，每个状态以整数表示。

</details>

## 方法参考 {#api}

### 类型基类与基本类型 {#api-type}

<details>
<summary>Type、BasicType 的 11 个方法签名</summary>

`net.hasor.cobble.schema.struct.Type`

| 方法签名 | 参数名 | 返回类型 |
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

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicType.getName()` | `—` | `String` |
| `BasicType.getBaseType()` | `—` | `BasicType` |
| `BasicType.getPrimitive()` | `—` | `BasicType` |

</details>

### 枚举与枚举项 {#api-enum}

<details>
<summary>EnumType、EnumElement 的 8 个方法签名</summary>

`net.hasor.cobble.schema.struct.types.EnumType`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EnumType.getUnderlyingType()` | `—` | `Type` |
| `EnumType.addElement(EnumElement)` | `element` | `void` |
| `EnumType.getElements()` | `—` | `List<EnumElement>` |
| `EnumType.getElement(String)` | `name` | `EnumElement` |

`net.hasor.cobble.schema.struct.types.EnumElement`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EnumElement.getName()` | `—` | `String` |
| `EnumElement.getValue()` | `—` | `Object` |
| `EnumElement.getDescription()` | `—` | `String` |
| `EnumElement.setDescription(String)` | `description` | `void` |

</details>

### 结构与容器 {#api-structure-and-containers}

<details>
<summary>StructureType、ArrayType、MapType 的 7 个方法签名</summary>

`net.hasor.cobble.schema.struct.types.StructureType`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StructureType.getStructure()` | `—` | `Structure` |

`net.hasor.cobble.schema.struct.types.ArrayType`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ArrayType.hasElementType()` | `—` | `boolean` |
| `ArrayType.getElementType()` | `—` | `Type` |
| `ArrayType.getCollectionType()` | `—` | `String` |
| `ArrayType.getDimensions()` | `—` | `int` |

`net.hasor.cobble.schema.struct.types.MapType`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `MapType.getKeyType()` | `—` | `Type` |
| `MapType.getValueType()` | `—` | `Type` |

</details>

### 函数签名与参数 {#api-function-type}

<details>
<summary>FunctionType、Parameter 的 17 个方法签名</summary>

`net.hasor.cobble.schema.struct.types.FunctionType`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FunctionType.getReturnType()` | `—` | `Type` |
| `FunctionType.addParameter(Parameter)` | `parameter` | `void` |
| `FunctionType.getParameters()` | `—` | `List<Parameter>` |
| `FunctionType.isVariableArguments()` | `—` | `boolean` |
| `FunctionType.setVariableArguments(boolean)` | `variableArguments` | `void` |

`net.hasor.cobble.schema.struct.types.Parameter`

| 方法签名 | 参数名 | 返回类型 |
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
