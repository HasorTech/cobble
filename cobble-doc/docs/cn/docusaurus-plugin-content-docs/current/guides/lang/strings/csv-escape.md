---
slug: /guides/csv-escape
sidebar_position: 25
title: "CSV 字段转义 · StringEscapeUtils"
sidebar_label: "CSV 字段转义"
description: "写入 CSV 时只对单个字段调用 escapeCsv。包含逗号的字段需要引号，字段内部的引号会被重复写入。用 unescapeCsv 可以读回原值。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "CSV 字段转义", "StringEscapeUtils", "escapeCsv", "unescapeCsv"]
---

## 运行示例 {#example}

保存为 `src/main/java/CsvEscapeGuide.java`。

```java
import net.hasor.cobble.text.StringEscapeUtils;

public class CsvEscapeGuide {
    public static void main(String[] args) throws Exception {
        String field = "A,\"B\"";
        String encoded = StringEscapeUtils.escapeCsv(field);
        System.out.println(encoded);
        System.out.println(StringEscapeUtils.unescapeCsv(encoded).equals(field));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CsvEscapeGuide
```

## 运行结果 {#result}

```text
"A,""B"""
true
```

## 方法参考 {#api}

### CSV 单字段 {#api-individual-csv-fields}

先逐个转义再拼接列，读取时应先按 CSV 规则识别字段边界，不能直接对完整行按逗号拆分。

`net.hasor.cobble.text.StringEscapeUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringEscapeUtils.escapeCsv(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeCsv(String)` | `input` | `String` |

## 延伸阅读 {#related}

- [转义特殊字符](text-escape.md)
- [字符串](index.md)
