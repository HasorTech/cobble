---
slug: /guides/schema-clean
sidebar_position: 3
title: "组合处理器"
description: "将多个处理器交给同一个遍历器，在一次遍历中裁剪字段、填充默认值并校验处理后的数据。"
keywords: ["Cobble", "Java 17", "cobble-schema", "组合处理器", "VisitResult"]
---

## 输入 {#input}

```json
{"name": "Ada", "debug": true}
```

## 输出 {#result}

```json
{"name": "Ada", "role": "guest"}
```

输出保留了 `name`，移除了 `debug`，并补上了 `role`。

## 处理 {#example}

将三个处理器传给同一次 `visit` 调用。

- `PruneProcessor` 移除模型未声明的 `debug`。
- `DefaultProcessor` 为缺失的 `role` 填入默认值 `guest`。
- `ValidateProcessor` 在字段处理完毕后校验对象。此时 `name` 和 `role` 都有值，必填校验通过。

保存为 `src/main/java/CleanUser.java`。

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.defaults.DefaultProcessor;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class CleanUser {
    public static void main(String[] args) {
        // 输入 · 请求多了 debug，缺少 role
        Map<String, Object> input = Map.of("name", "Ada", "debug", true);

        // 处理 · 声明必填字段，在一次遍历中裁剪、补值并校验
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING).setRequired(true);
        Property role = user.addProperty("role", BasicType.STRING);
        role.setRequired(true);
        role.setDefaultValue("guest");

        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        VisitResult result = reader.visit(input,
                PruneProcessor.prune(), new DefaultProcessor(), ValidateProcessor.validate());

        // 输出 · 分别读取处理后的数据、校验结果和变更记录
        System.out.println("output = " + result.data());
        System.out.println("valid = " + result.isValid());
        for (var finding : result.findings()) {
            System.out.println(finding);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CleanUser
```

```text
output = {name=Ada, role=guest}
valid = true
#/debug [prune.drop] No matching declaration
#/role [default.fill] Default guest applied
```

本例中，`result.data()` 返回只读 `Map`。`result.output()` 将同一份数据交给[自定义输出](/docs/guides/schema-output/)使用。`result.findings()` 包含变更记录和校验信息，`result.isValid()` 表示校验是否通过。

打印补值和裁剪记录时，依次显示字段路径、操作代码和说明。`Finding.text()` 将 `args()` 中的值填入 `message()` 的占位符，返回说明文字。

去掉 `new DefaultProcessor()` 后，输出中只剩 `name`。由于缺少必填的 `role`，`result.isValid()` 返回 `false`。

下一步可以查看[自定义转换](transform.md)。

## 方法参考 {#api}

### VisitResult {#api-visit-result}

`net.hasor.cobble.schema.traverse.VisitResult`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `VisitResult.data()` | `—` | `Object` |
| `VisitResult.output()` | `—` | `DataTree` |
| `VisitResult.findings()` | `—` | `List<Finding>` |
| `VisitResult.truncated()` | `—` | `boolean` |
| `VisitResult.isValid()` | `—` | `boolean` |
| `VisitResult.firstError()` | `—` | `Finding` |
