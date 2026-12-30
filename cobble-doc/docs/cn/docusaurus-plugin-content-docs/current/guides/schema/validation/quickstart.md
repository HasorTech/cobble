---
slug: /guides/schema-quickstart
sidebar_position: 1
title: "内置校验规则"
description: "订单数量必须大于等于 1。用一份 JSON Schema 校验整个数组，找出第一项错误及触发它的规则。"
keywords: ["Cobble", "Java 17", "cobble-schema", "校验 JSON", "ValidateProcessor", "Violation"]
---

`ValidateProcessor.validate()` 提供内置校验规则。校验时，处理器读取当前位置的类型、属性和约束，将错误写入 `VisitResult`。例如，一批订单中有一个数量小于 1，可以同时定位输入位置和规则所在位置。

## 选择内置规则 {#builtin-rules}

| 校验对象 | 常用规则 | 检查内容 |
| --- | --- | --- |
| 数值 | `minimum`、`maximum`、`multipleOf`、`fractionDigits` | 上下界、倍数和小数位数 |
| 字符串 | `minLength`、`maxLength`、`pattern`、`notBlank` | 长度、格式和空白字符 |
| 数组 | `minItems`、`maxItems`、`uniqueItems` | 元素数量和重复值 |
| 对象 | `required`、`dependentRequired` | 哪些字段必须出现，哪些字段需要同时出现 |
| 取值范围 | `enum`、`const` | 值是否属于指定集合，或是否等于固定值 |

把规则放在要检查的位置。比如 `required` 放在订单对象上，`minimum` 放在数量字段上。下面的数组示例把 `minimum` 放在 `items` 内，所有元素共用同一条规则。

## 运行示例 {#example}

准备 Java 17 和 [Schema 依赖](../index.md#dependency)。新建项目可以从[完整示例工程](../../getting-started/index.md#project)开始。

保存为 `src/main/java/CheckQuantities.java`。

```java
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Violation;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class CheckQuantities {
    public static void main(String[] args) {
        var schema = JsonSchemaProvider.read("""
                {"type":"array","items":{"minimum":1}}
                """);
        var result = JsonTraverser.of(schema)
            .visit("[3,0,2]", ValidateProcessor.validate());
        if (result.firstError() instanceof Violation error) {
            System.out.println(error.path());
            System.out.println(error.keyword());
            System.out.println(error.schemaLocation());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckQuantities
```

## 运行结果 {#result}

```text
/1
minimum
#/items
```

数组下标从 0 开始。`/1` 指向输入中的第二个数 `0`，`#/items` 指向每个数组元素共用的定义。把 `0` 换成 `1` 后，`result.isValid()` 返回 `true`，`firstError()` 返回 `null`。生产代码应先检查是否有错误，再读取路径。

`JsonSchemaProvider.read` 读取规则，`JsonTraverser.of(schema)` 绑定结构，`ValidateProcessor` 执行校验。只调用 `visit(data)` 可以得到遍历结果。需要校验时，记得传入校验器。

`minimum` 只限制数值。当 `Type.isInferred()` 为 `true` 时，校验器会跳过推断类型本身的形态检查，仍会检查声明的约束。要明确限定元素为整数，请在 `items` 中加上 `"type":"integer"`。

需要全部错误时遍历 `result.findings()`，用 `instanceof Violation` 选出校验错误。组合处理时，报告里还可能包含补值或裁剪记录。`truncated()` 表示报告已达到数量上限。

## 为什么发货数量可以为零 {#quantity}

校验器会同时检查[字段和类型上声明的约束](../model/constraints.md)。一笔订单至少要买一件商品。刚下单时还没发货，因此下单数量 `ordered` 至少为 `1`，已发货数量 `shipped` 可以为 `0`。

这里使用内置规则 `minimum`。两个字段共用整数类型 `Quantity`。把**数量不能为负**的规则放在 `Quantity` 上，再给 `ordered` 单独加一条**至少为 1** 的规则。

| 下单数量 `ordered` | 已发货数量 `shipped` | 校验结果 | 原因 |
| --- | --- | --- | --- |
| `1` | `0` | 通过 | 两个数量都非负，下单数量也达到下限 |
| `0` | `0` | `/ordered` 报错 | 违反下单字段自己的下限 |
| `1` | `-1` | `/shipped` 报错 | 违反共享类型的下限 |

如果把下限 `1` 写在共享类型上，第一行也会报错，刚下单的订单就无法通过校验。

保存为 `src/main/java/CheckQuantity.java`。

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CheckQuantity {
    public static void main(String[] args) {
        BasicType quantity = new BasicType("Quantity", BasicType.INTEGER);
        quantity.addConstraint(new Constraint("minimum", "nonNegative", 0));

        Structure order = new Structure("Order");
        Property ordered = order.addProperty("ordered", quantity);
        Property shipped = order.addProperty("shipped", quantity);
        ordered.addConstraint(new Constraint("minimum", "atLeastOne", 1));

        System.out.println("quantity minimum = " + quantity.getConstraints("minimum").get(0).getValue());
        System.out.println("ordered minimum = " + ordered.getConstraints("minimum").get(0).getValue());
        System.out.println("shipped rules = " + shipped.getConstraints("minimum").size());

        TreeTraverser reader = TreeTraverser.of(new StructureType(order));
        ValidateProcessor check = ValidateProcessor.validate();
        System.out.println("valid = " + reader.visit(Map.of("ordered", 1, "shipped", 0), check).isValid());
        System.out.println(reader.visit(Map.of("ordered", 0, "shipped", 0), check).firstError().path());
        System.out.println(reader.visit(Map.of("ordered", 1, "shipped", -1), check).firstError().path());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckQuantity
```

前三行显示各声明上的规则，后三行是表中三笔订单的校验结果。

```text
quantity minimum = 0
ordered minimum = 1
shipped rules = 0
valid = true
/ordered
/shipped
```

下一步可以查看[扩展校验规则](rules.md)。

## 方法参考 {#api}

### ValidateProcessor {#api-validate-processor}

`net.hasor.cobble.schema.processor.validate.ValidateProcessor`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ValidateProcessor.with(String, Validator)` | `kind, validator` | `ValidateProcessor` |
| `ValidateProcessor.validate()` | `—` | `ValidateProcessor` |
| `ValidateProcessor.validate(Map<String, ? extends Validator>)` | `validators` | `ValidateProcessor` |
| `ValidateProcessor.processed(Type, Object, String, VisitContext)` | `at, value, path, ctx` | `void` |

### Violation {#api-violation}

`net.hasor.cobble.schema.processor.validate.Violation`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Violation.kind()` | `—` | `String` |
| `Violation.isError()` | `—` | `boolean` |
| `Violation.path()` | `—` | `String` |
| `Violation.schemaLocation()` | `—` | `String` |
| `Violation.keyword()` | `—` | `String` |
| `Violation.message()` | `—` | `String` |
| `Violation.args()` | `—` | `Object[]` |
| `Violation.equals(Object)` | `other` | `boolean` |
| `Violation.hashCode()` | `—` | `int` |
| `Violation.toString()` | `—` | `String` |
