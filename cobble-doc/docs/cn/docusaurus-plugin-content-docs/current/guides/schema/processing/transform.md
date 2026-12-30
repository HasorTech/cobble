---
slug: /guides/schema-transform
sidebar_position: 4
title: "自定义转换"
description: "自定义 Transformer 可以按字段属性转换数据。这里仅去除姓名首尾的空格。"
keywords: ["Cobble", "Java 17", "cobble-schema", "自定义转换", "Transformer", "Transformer.Edits", "ResultProcessor"]
---

## 输入 {#input}

```json
{"name": " Ada ", "memo": " keep "}
```

## 输出 {#result}

```json
{"name": "Ada", "memo": " keep "}
```

`name` 两端的空格已去除。`memo` 保留原文，包括两端的空格。

## 处理 {#example}

在模型中给 `name` 设置 `trim` 属性。遍历时，`ctx.property()` 返回当前字段的声明。只有当 `trim` 为 `true` 且值为字符串时，处理器才调用 `edits.replace(text.strip())` 替换当前值。

保存为 `src/main/java/TrimNames.java`。

```java
import java.util.Map;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.Transformer;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class TrimNames {
    public static void main(String[] args) {
        // 输入 · 姓名和备注两端都有空格
        Map<String, Object> input = Map.of("name", " Ada ", "memo", " keep ");

        // 处理 · 只对标有 trim 的字符串去除首尾空白
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING).setAttribute("trim", true);
        user.addProperty("memo", BasicType.STRING);

        Transformer trim = (at, value, path, ctx, edits) -> {
            Property field = ctx.property();
            if (field != null && Boolean.TRUE.equals(field.getAttribute("trim"))
                    && value instanceof String text) {
                edits.replace(text.strip());
            }
        };
        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        VisitResult result = reader.visit(input, trim);

        // 输出 · 用方括号标出每个值的边界
        Map<?, ?> output = (Map<?, ?>) result.data();
        System.out.println("name = [" + output.get("name") + "]");
        System.out.println("memo = [" + output.get("memo") + "]");
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TrimNames
```

```text
name = [Ada]
memo = [ keep ]
```

`edits.drop()` 删除当前字段或数组元素，`edits.addProperty()` 补入缺失字段。删除或替换整个容器后，遍历器跳过原有子节点，也不会展开替换值。

`processed` 接收每个保留节点的最终值。需要在遍历结束时一次性处理完整结果，可以使用 `ResultProcessor.finish`。有状态的处理器可通过 `forVisit()` 为每次遍历创建独立实例。

下一步可以查看[对象映射](/docs/guides/schema-bean-output/)。

## 方法参考 {#api}

### Transformer {#api-transformer}

`net.hasor.cobble.schema.traverse.Transformer`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Transformer.transform(Type, Object, String, VisitContext, Edits)` | `at, value, path, ctx, edits` | `void` |

### Transformer.Edits {#api-transformer-edits}

`net.hasor.cobble.schema.traverse.Transformer.Edits`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Transformer.Edits.replace(Object)` | `value` | `void` |
| `Transformer.Edits.drop()` | `—` | `void` |
| `Transformer.Edits.addProperty(String, Object)` | `name, value` | `void` |
| `Transformer.Edits.reportIfAbsent(String, Finding)` | `name, finding` | `void` |

### ResultProcessor {#api-result-processor}

`net.hasor.cobble.schema.traverse.ResultProcessor`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ResultProcessor.finish(Type, Object, String, VisitContext)` | `root, value, reference, ctx` | `void` |
