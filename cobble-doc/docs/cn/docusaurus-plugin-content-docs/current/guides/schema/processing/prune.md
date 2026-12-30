---
slug: /guides/schema-prune
sidebar_position: 2
title: "裁剪字段"
description: "PruneProcessor 根据模型裁剪字段，保留已声明的字段，并记录被移除字段的路径。"
keywords: ["Cobble", "Java 17", "cobble-schema", "裁剪字段", "PruneProcessor", "Pruned"]
---

## 输入 {#input}

```json
{"name": "Ada", "debug": true}
```

## 输出 {#result}

```json
{"name": "Ada"}
```

模型只声明了 `name`，因此输出中只保留姓名。原始输入仍包含 `debug`。

## 处理 {#example}

将 `PruneProcessor.prune()` 传给 `visit`。遍历到 `debug` 时，处理器找不到该字段的声明，就将它从结果中移除。`findings()` 中的 `prune.drop` 记录了删除位置。

保存为 `src/main/java/PruneRequest.java`。

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.prune.Pruned;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class PruneRequest {
    public static void main(String[] args) {
        // 输入 · 请求中带有调试字段
        Map<String, Object> input = Map.of("name", "Ada", "debug", true);

        // 处理 · 只声明需要保留的 name
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING);
        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        VisitResult result = reader.visit(input, PruneProcessor.prune());

        // 输出 · 读取裁剪后的数据和删除记录
        System.out.println("output = " + result.data());
        for (var finding : result.findings()) {
            if (finding instanceof Pruned change) {
                System.out.println(change.kind() + " " + change.path());
            }
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PruneRequest
```

```text
output = {name=Ada}
prune.drop /debug
```

裁剪只检查字段声明。只要有一个候选结构声明了 `name`，即使它的值是数字也会保留。检查字段类型需要再传入 [ValidateProcessor](../validation/quickstart.md)。

裁剪使用默认的 `FULL` 遍历模式。`SCHEMA_ONLY` 跳过未声明的字段，处理器无法移除它们。

下一步可以查看[组合处理器](clean.md)。

## 方法参考 {#api}

### PruneProcessor {#api-prune-processor}

`net.hasor.cobble.schema.processor.prune.PruneProcessor`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `PruneProcessor.prune()` | `—` | `PruneProcessor` |
| `PruneProcessor.transform(Type, Object, String, VisitContext, Edits)` | `type, value, path, ctx, edits` | `void` |

### Pruned {#api-pruned}

`net.hasor.cobble.schema.processor.prune.Pruned`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Pruned.kind()` | `—` | `String` |
| `Pruned.path()` | `—` | `String` |
| `Pruned.message()` | `—` | `String` |
| `Pruned.args()` | `—` | `Object[]` |
| `Pruned.toString()` | `—` | `String` |
