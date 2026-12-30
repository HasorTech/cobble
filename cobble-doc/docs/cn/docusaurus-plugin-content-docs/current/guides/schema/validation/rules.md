---
slug: /guides/schema-rules
sidebar_position: 2
title: "扩展校验规则"
description: "让读取和写入共用同一个用户结构。用自定义校验规则在写入时拒绝客户端提交的只读编号，并定位出错的字段。"
keywords: ["Cobble", "Java 17", "cobble-schema", "扩展校验规则", "Validator", "ValidationContext"]
---

## 运行示例 {#example}

保存为 `src/main/java/ReadOnlyId.java`。

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.processor.validate.Validator;
import net.hasor.cobble.schema.struct.Constraint;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;

public class ReadOnlyId {
    public static void main(String[] args) {
        Structure user = new Structure("User");
        user.addProperty("id", BasicType.INTEGER).addConstraint(new Constraint("readOnly", true));
        user.addProperty("name", BasicType.STRING);
        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        Validator denyWrites = (rule, ctx) -> {
            if (Boolean.TRUE.equals(rule.getValue())) {
                ctx.reject(rule.getKind(), "Server-managed field");
            }
        };
        ValidateProcessor read = ValidateProcessor.validate();
        ValidateProcessor write = read.with("readOnly", denyWrites);
        Map<String, Object> data = Map.of("id", 7, "name", "Ada");
        System.out.println(reader.visit(data, read).isValid());
        System.out.println(reader.visit(data, write).firstError().path());
        System.out.println(reader.visit(Map.of("name", "Ada"), write).isValid());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReadOnlyId
```

## 运行结果 {#result}

```text
true
/id
true
```

`with` 返回新的校验器，原来的读取规则保持不变。`rule.getValue()` 是声明的参数，`ctx.value()` 是当前数据。`ctx.reject` 将错误关联到当前路径。缺失字段没有对应的数据节点，检查字段是否存在应在对象上声明必填规则。

在对象上编写规则时，可以用 `ctx.require("name")` 检查必填字段，用 `ctx.forbid("id")` 拒绝指定字段。两者都把错误定位到子字段。诊断时，`ctx.path()` 给出数据路径，`ctx.location()` 给出模型中的位置，`ctx.sourceLocation()` 给出规则在源文档中的位置。

用 `result.findings()` 读取去重后的报告，最多保留 100 条。`truncated()` 表示有报告被截断。`firstError()` 仍能返回第一个错误。

下一步可以查看[组合约束校验](branches.md)。

## 方法参考 {#api}

### Validator {#api-validator}

`net.hasor.cobble.schema.processor.validate.Validator`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Validator.validate(Constraint, ValidationContext)` | `constraint, context` | `void` |

### ValidationContext {#api-validation-context}

`net.hasor.cobble.schema.processor.validate.ValidationContext`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ValidationContext.declaration()` | `—` | `Declaration` |
| `ValidationContext.type()` | `—` | `Type` |
| `ValidationContext.property()` | `—` | `Property` |
| `ValidationContext.rootInput()` | `—` | `Object` |
| `ValidationContext.source()` | `—` | `Object` |
| `ValidationContext.hasSource()` | `—` | `boolean` |
| `ValidationContext.value()` | `—` | `Object` |
| `ValidationContext.path()` | `—` | `String` |
| `ValidationContext.location()` | `—` | `SchemaPath` |
| `ValidationContext.sourceLocation()` | `—` | `String` |
| `ValidationContext.constraints()` | `—` | `List<Constraint>` |
| `ValidationContext.scope()` | `—` | `List<Type>` |
| `ValidationContext.report(Violation)` | `violation` | `void` |
| `ValidationContext.override(String, Object)` | `kind, argument` | `boolean` |
| `ValidationContext.deny()` | `—` | `void` |
| `ValidationContext.reject(String, String, Object...)` | `kind, message, args` | `void` |
| `ValidationContext.require(String)` | `name` | `void` |
| `ValidationContext.forbid(String)` | `name` | `void` |
| `ValidationContext.forbid(String, String)` | `name, address` | `void` |
| `ValidationContext.cover(Object)` | `key` | `void` |
| `ValidationContext.directlyCovered(Object)` | `key` | `boolean` |
| `ValidationContext.covered(Object)` | `key` | `boolean` |
| `ValidationContext.childPath(Object)` | `key` | `String` |
| `ValidationContext.evaluate(Type, Object)` | `candidate, data` | `ValidationResult` |
| `ValidationContext.evaluate(Constraint, Object, Type)` | `origin, key, candidate` | `ValidationResult` |
| `ValidationContext.evaluate(String, Object, Type)` | `kind, key, candidate` | `ValidationResult` |
| `ValidationContext.include(ValidationResult)` | `branch` | `void` |
| `ValidationContext.apply(Constraint, Object, Type)` | `origin, key, candidate` | `void` |
| `ValidationContext.evaluateChild(Object, Type, Object, String)` | `key, candidate, data, address` | `ValidationResult` |
| `ValidationContext.checkChild(Object, Type, Object, String)` | `key, candidate, data, address` | `void` |
| `ValidationContext.local()` | `—` | `boolean` |
