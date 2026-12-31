---
slug: /guides/schema-defaults
sidebar_position: 1
title: "填充默认值"
description: "DefaultProcessor 为缺失的字段填入模型中声明的默认值，保留已有的字段值，并记录补值位置。"
keywords: ["Cobble", "Java 17", "cobble-schema", "填充默认值", "DefaultProcessor", "Defaulted"]
---

## 输入 {#input}

```json
{"name": "Ada"}
```

## 输出 {#result}

```json
{"name": "Ada", "role": "guest"}
```

输入缺少 `role`，输出补上了 `guest`。如果输入已包含 `role`，处理器会保留原值，即使它是 `null`。

## 处理 {#example}

用 `setDefaultValue("guest")` 声明默认值，再将 `DefaultProcessor` 传给 `visit`。处理器会补全缺失的字段，选填字段也可以有默认值。

保存为 `src/main/java/ApplyDefaults.java`。

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.defaults.DefaultProcessor;
import net.hasor.cobble.schema.processor.defaults.Defaulted;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class ApplyDefaults {
    public static void main(String[] args) {
        // 输入 · 用户只提供了姓名
        Map<String, Object> input = Map.of("name", "Ada");

        // 处理 · 为缺失的角色填入 guest
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING);
        user.addProperty("role", BasicType.STRING).setDefaultValue("guest");
        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        VisitResult result = reader.visit(input, new DefaultProcessor());

        // 输出 · 读取完整数据和补值记录
        System.out.println("output = " + result.data());
        for (var finding : result.findings()) {
            if (Defaulted.FILLED.equals(finding.kind()) && finding instanceof Defaulted change) {
                System.out.println(change.kind() + " " + change.path() + " = " + change.applied());
            }
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ApplyDefaults
```

```text
output = {name=Ada, role=guest}
default.fill /role = guest
```

`result.data()` 返回处理后的 `Map`，原始 `input` 保持不变。`findings()` 中的 `default.fill` 记录了补值的位置和内容。

处理器跳过依赖分支选择的默认值。同一缺失字段有多个不同的无条件默认值时，字段仍然缺失，`findings()` 会记录 `default.conflict`。

下一步可以查看[裁剪字段](prune.md)。

## 方法参考 {#api}

### DefaultProcessor {#api-default-processor}

`net.hasor.cobble.schema.processor.defaults.DefaultProcessor`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DefaultProcessor.transform(Type, Object, String, VisitContext, Edits)` | `type, value, path, ctx, edits` | `void` |

### Defaulted {#api-defaulted}

`net.hasor.cobble.schema.processor.defaults.Defaulted`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Defaulted.kind()` | `—` | `String` |
| `Defaulted.path()` | `—` | `String` |
| `Defaulted.message()` | `—` | `String` |
| `Defaulted.args()` | `—` | `Object[]` |
| `Defaulted.applied()` | `—` | `Object` |
| `Defaulted.toString()` | `—` | `String` |
