---
slug: /guides/schema-mapping-errors
sidebar_position: 7
title: "映射错误"
description: "使用 DataMappingException 定位 Java 映射错误。整数超出 int 范围后，改用 long 从同一棵树读取。"
keywords: ["Cobble", "Java 17", "cobble-schema", "映射错误", "DataTree", "DataMappingException"]
---

## 输入 {#input}

```json
[7, 2147483648]
```

## 输出 {#result}

```text
#/1 -> int
2147483648
```

两个数都符合整数声明。第二个数超出 `int` 范围，`#/1` 指向下标为 1 的元素。

## 处理 {#example}

`result.isValid()` 反映处理器报告的错误。`DataMappingException` 在写入 Java 目标时抛出。换成 `long[]` 后可以直接使用原来的数据树。

保存为 `src/main/java/ReadIds.java`。

```java
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class ReadIds {
    public static void main(String[] args) {
        // 输入
        String input = "[7, 2147483648]";

        // 处理
        ArrayType ids = new ArrayType(BasicType.INTEGER);
        VisitResult result = JsonTraverser.of(ids).visit(input, ValidateProcessor.validate());
        if (!result.isValid()) {
            throw new IllegalArgumentException(result.firstError().text());
        }

        // 输出
        DataTree tree = result.output();
        try {
            tree.to(new JavaTarget<>(int[].class));
        } catch (DataMappingException error) {
            System.out.println("#" + error.path() + " -> " + error.targetType().getTypeName());
        }
        long[] values = tree.to(new JavaTarget<>(long[].class));
        System.out.println(values[1]);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReadIds
```

`path()` 返回处理后数据中的 JSON Pointer，根路径是空字符串。目标属性不可写、多个字段写入同一属性、数据类型不兼容也会引发映射错误。

下一步可以查看[文本序列化](/docs/guides/schema-text-output/)。

## 方法参考 {#api}

### DataMappingException {#api-data-mapping-exception}

`net.hasor.cobble.schema.traverse.DataMappingException`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DataMappingException.path()` | `—` | `String` |
| `DataMappingException.targetType()` | `—` | `Class<?>` |
