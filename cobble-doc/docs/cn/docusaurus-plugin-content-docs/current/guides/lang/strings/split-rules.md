---
slug: /guides/split-rules
sidebar_position: 15
title: "多字符分隔符 · StringUtils"
sidebar_label: "多字符分隔符"
description: "协议约定两个冒号为分隔符时，用 splitByWholeSeparator 保留字段内部的单个冒号。普通 split 会把传入的字符当作分隔符集合。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "多字符分隔符", "StringUtils", "splitByWholeSeparator", "连续分隔符", "splitKeep"]
---

## 运行示例 {#example}

保存为 `src/main/java/SplitRulesGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class SplitRulesGuide {
    public static void main(String[] args) throws Exception {
        String input = "x:y::z";
        System.out.println(java.util.Arrays.toString(StringUtils.split(input, "::")));
        System.out.println(java.util.Arrays.toString(StringUtils.splitByWholeSeparator(input, "::")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SplitRulesGuide
```

## 运行结果 {#result}

```text
[x, y, z]
[x:y, z]
```

## 连续分隔符 {#keep-fields}

比较单字符和完整分隔串对连续空字段与末尾空字段的处理。

保存为 `src/main/java/KeepFields.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class KeepFields {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.toString(StringUtils.splitKeep("a,,b,", ',')));
        System.out.println(Arrays.toString(StringUtils.splitByWholeSeparatorPreserveAllTokens("a::::b::", "::")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=KeepFields
```

```text
[a, ,, ,, b, ,]
[a, , b, ]
```

## 方法参考 {#api}

### 整个分隔符 {#api-whole-separators}

多字符标记作为整体参与匹配。保留空项的版本适用于有固定列位的输入，max 限制最多生成的项数。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.splitByWholeSeparator(String, String)` | `str, separator` | `String[]` |
| `StringUtils.splitByWholeSeparator(String, String, int)` | `str, separator, max` | `String[]` |
| `StringUtils.splitByWholeSeparatorPreserveAllTokens(String, String)` | `str, separator` | `String[]` |
| `StringUtils.splitByWholeSeparatorPreserveAllTokens(String, String, int)` | `str, separator, max` | `String[]` |

## 延伸阅读 {#related}

- [按分隔符拆分](split.md)
- [字符串](index.md)
