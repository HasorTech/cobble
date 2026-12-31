---
slug: /guides/schema-branches
sidebar_position: 3
title: "组合约束校验"
description: "用 JSON Schema 为订单编号声明约束，通过 ValidateProcessor 比较 anyOf、oneOf、allOf 的校验结果，区分约束作用于数组还是元素。"
keywords: ["Cobble", "Java 17", "cobble-schema", "检查多个候选结构", "ValidateProcessor", "anyOf", "oneOf", "allOf", "ChildMapping", "ValidationResult", "JsonValidation"]
---

import {TypeSets} from '@site/src/components/SchemaDiagrams';

订单编号 `id` 可以是整数 `42` 或字符串 `"A7"`。在 [JSON Schema](../construction/jsonschema.md#composition) 中用 `anyOf` 列出两种定义。`JsonSchemaProvider` 读取约束，`ValidateProcessor` 在校验时检查输入命中了几项。

## 一个字段接受两种类型 {#example}

[引入 cobble-schema](../index.md#dependency) 后，将下面的代码保存为 `src/main/java/CheckOrderId.java`。各示例均可独立运行。

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class CheckOrderId {
    public static void main(String[] args) {
        Schema order = JsonSchemaProvider.read("""
                {"type":"object","required":["id"],"properties":{
                  "id":{"anyOf":[{"type":"integer"},{"type":"string"}]}
                }}
                """);
        TreeTraverser reader = TreeTraverser.of(order);
        ValidateProcessor check = ValidateProcessor.validate();
        System.out.println(reader.visit(Map.of("id", 42), check).isValid());
        System.out.println(reader.visit(Map.of("id", "A7"), check).isValid());

        VisitResult result = reader.visit(Map.of("id", false), check);
        System.out.println(result.isValid());
        System.out.println(result.firstError().path());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckOrderId
```

```text
true
true
false
/id
```

前两笔订单通过校验。第三笔的 `id` 是布尔值 `false`，两个候选类型都不匹配，错误路径是 `/id`。

保留 `"required":["id"]`，在 `anyOf` 中增加 `{"type":"null"}` 后，`{"id":null}` 可以通过，`{}` 仍然缺少必填字段。

## 选择匹配规则 {#matching}

一个值可能同时匹配多个类型。假设 A 只接受 2 的倍数，B 只接受 3 的倍数。整数 `6` 同时满足两者，应该接受它吗？

| 约束 | 匹配要求 | `6` 的结果 |
| --- | --- | --- |
| `anyOf` | 至少一项 | 通过 |
| `oneOf` | 恰好一项 | 不通过 |
| `allOf` | 全部 | 通过 |

<TypeSets />

## 比较校验结果 {#result}

保存为 `src/main/java/CompareTypes.java`。

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CompareTypes {
    public static void main(String[] args) {
        List<Map<String, Object>> pair = List.of(
                Map.of("type", "integer", "multipleOf", 2),
                Map.of("type", "integer", "multipleOf", 3));
        Schema any = JsonSchemaProvider.read(Map.of("anyOf", pair));
        Schema one = JsonSchemaProvider.read(Map.of("oneOf", pair));
        Schema all = JsonSchemaProvider.read(Map.of("allOf", pair));

        ValidateProcessor check = ValidateProcessor.validate();
        for (int value : new int[]{4, 9, 6, 5}) {
            System.out.printf("%d  any=%b  one=%b  all=%b%n", value,
                    TreeTraverser.of(any).visit(value, check).isValid(),
                    TreeTraverser.of(one).visit(value, check).isValid(),
                    TreeTraverser.of(all).visit(value, check).isValid());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CompareTypes
```

```text
4  any=true  one=true  all=false
9  any=true  one=true  all=false
6  any=true  one=false  all=true
5  any=false  one=false  all=false
```

`4` 和 `9` 各匹配一项。`6` 同时匹配两项，因此 `oneOf` 拒绝它。`5` 一项也不匹配，三条规则都拒绝它。

## 组合的作用范围 {#scope}

一批订单编号能否混用两种格式，取决于 `anyOf` 放在哪里。

- 放在 `items` 内，每个元素可以分别选择格式。
- 放在数组外层，让每个候选定义描述整个数组，整批编号就必须使用同一格式。

保存为 `src/main/java/CheckIdList.java`。

```java
import java.util.List;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CheckIdList {
    public static void main(String[] args) {
        Schema mixed = JsonSchemaProvider.read("""
                {"type":"array","items":{"anyOf":[{"type":"integer"},{"type":"string"}]}}
                """);
        Schema uniform = JsonSchemaProvider.read("""
                {"anyOf":[
                  {"type":"array","items":{"type":"integer"}},
                  {"type":"array","items":{"type":"string"}}
                ]}
                """);

        List<Object> ids = List.of(42, "A7");
        ValidateProcessor check = ValidateProcessor.validate();
        System.out.println(TreeTraverser.of(mixed).visit(ids, check).isValid());
        System.out.println(TreeTraverser.of(uniform).visit(ids, check).isValid());
        System.out.println(TreeTraverser.of(uniform).visit(List.of(42, 43), check).isValid());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckIdList
```

```text
true
false
true
```

前两行校验同一份数据 `[42, "A7"]`。逐个检查时，两个元素都合法。检查整个数组时，它既不全是整数，也不全是字符串。第三行换成 `[42, 43]`，整个数组匹配整数数组分支，校验通过。

## 分支校验 {#evaluation}

遍历器暴露候选声明，校验器解释约束。实现组合规则时，`ValidationContext.evaluate` 可以先试验一个候选，检查返回的 `ValidationResult`，需要合并结果时再调用 `include`。

<details>
<summary>按配送方式选择校验分支</summary>

配送订单要求地址和收件人，自提订单禁止填写地址。指定配送时，`apply` 直接合并地址校验结果。省略配送方式时，`evaluate` 先试验配送分支，只有地址有效且分支已检查该字段时才合并结果。否则，订单必须明确配送方式。

保存为 `src/main/java/CheckShipping.java`。

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class CheckShipping {
    public static void main(String[] args) {
        Structure delivery = new Structure("Delivery");
        delivery.addProperty("address", BasicType.STRING).setRequired(true);
        Structure order = new Structure("Order");
        order.addConstraint(new Constraint("shipping", new StructureType(delivery)));
        var check = ValidateProcessor.validate().with("shipping", (rule, ctx) -> {
            if (!(ctx.value() instanceof Map<?, ?> data)) {
                return;
            }
            StructureType shipping = (StructureType) rule.getValue();
            if ("delivery".equals(data.get("mode"))) {
                ctx.apply(rule, null, shipping);
            } else if ("pickup".equals(data.get("mode"))) {
                ctx.forbid("address");
            } else if (data.containsKey("mode")) {
                ctx.deny();
            } else {
                var trial = ctx.evaluate(rule, null, shipping);
                if (trial.isValid() && trial.covered().contains("address")) {
                    ctx.include(trial);
                } else {
                    ctx.require("mode");
                }
            }
            if (ctx.covered("address")) {
                ctx.require("recipient");
            }
        });
        var reader = TreeTraverser.of(new StructureType(order));
        for (var data : List.of(
                Map.of("mode", "delivery"),
                Map.of("mode", "pickup", "address", "A"),
                Map.of("mode", "other"),
                Map.of("address", "A"),
                Map.of("address", "A", "recipient", "Ada"))) {
            var result = reader.visit(data, check);
            System.out.println(result.isValid() ? "ok" : result.firstError());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckShipping
```

```text
#/address [required] Missing property
#/address [false] Value not allowed
# [false] Value not allowed
#/recipient [required] Missing property
ok
```

前三行依次对应配送缺少地址、自提填写了地址、配送方式不受支持。后两笔订单省略了配送方式，地址通过校验后，`ctx.covered("address")` 为真，校验器继续检查收件人。

</details>

下一步可以查看[对象注解校验](jsr380.md)。

## 方法参考 {#api}

### ChildMapping {#api-child-mapping}

`net.hasor.cobble.schema.struct.ChildMapping`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ChildMapping.match(Object, BiConsumer<PathSegment, Type>)` | `key, target` | `void` |
| `ChildMapping.fallback()` | `—` | `boolean` |

### ValidationResult {#api-validation-result}

`net.hasor.cobble.schema.processor.validate.ValidationResult`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ValidationResult.isValid()` | `—` | `boolean` |
| `ValidationResult.violations()` | `—` | `List<Violation>` |
| `ValidationResult.covered()` | `—` | `Set<Object>` |

### JsonValidation {#api-json-validation}

`net.hasor.cobble.schema.processor.validate.jsonschema.JsonValidation`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JsonValidation.overriddenMapping(Declaration, Set<String>)` | `at, overrides` | `boolean` |
| `JsonValidation.check(ValidationContext, List<Constraint>)` | `ctx, rules` | `void` |
