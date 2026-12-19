---
slug: /guides/text-check
sidebar_position: 3
title: "校验字符串组成 · StringUtils"
sidebar_label: "校验字符串组成"
description: "检查用户名时，整串字符的种类和长度是两个条件。isAlphanumeric 接受字母和数字，containsOnly 可以进一步限定允许的字符集合。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "校验字符串组成", "StringUtils", "isAlphanumeric", "containsOnly", "indexOfAnyBut", "空白和字符集合", "isNotEmpty"]
---

## 运行示例 {#example}

保存为 `src/main/java/TextCheckGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class TextCheckGuide {
    public static void main(String[] args) throws Exception {
        String s = "A_7";
        System.out.println(StringUtils.isAlphanumeric(s));
        System.out.println(StringUtils.containsOnly(s, "ABC_0123456789"));
        System.out.println(StringUtils.indexOfAnyBut(s, "ABC0123456789"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextCheckGuide
```

## 运行结果 {#result}

```text
false
true
1
```

## 空白和字符集合 {#field-rules}

逐行检查姓名、编号和空白输入。带 Space 的判断允许普通空格，ASCII 可打印范围还会排除重音字符。

保存为 `src/main/java/FieldRules.java`。

```java
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.StringUtils;

public class FieldRules {
    public static void main(String[] args) throws Exception {
        for (String x : List.of("René", "A B", "1 2", " ")) {
            System.out.println(Arrays.asList(
                    x, StringUtils.isNotEmpty(x), StringUtils.isWhitespace(x),
                    StringUtils.isAsciiPrintable(x)));
            System.out.println(Arrays.asList(
                    StringUtils.isAlpha(x), StringUtils.isAlphaSpace(x),
                    StringUtils.isAlphanumericSpace(x)));
            System.out.println(Arrays.asList(StringUtils.isNumeric(x), StringUtils.isNumericSpace(x)));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FieldRules
```

```text
[René, true, false, false]
[true, true, true]
[false, false]
[A B, true, false, true]
[false, true, true]
[false, false]
[1 2, true, false, true]
[false, false, true]
[false, true]
[ , true, true, true]
[false, true, true]
[false, true]
```

## 方法参考 {#api}

### 字符集合 {#api-character-classes}

按字母、数字、混合字符或可打印 ASCII 选择检查方式。名称中含 Space 的入口允许空格，不代表允许任意控制字符。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.isAllLowerCase(String)` | `str` | `boolean` |
| `StringUtils.isAllUpperCase(String)` | `str` | `boolean` |
| `StringUtils.isAlpha(String)` | `str` | `boolean` |
| `StringUtils.isAlphanumeric(String)` | `str` | `boolean` |
| `StringUtils.isAlphanumericSpace(String)` | `str` | `boolean` |
| `StringUtils.isAlphaSpace(String)` | `str` | `boolean` |
| `StringUtils.isAsciiPrintable(String)` | `str` | `boolean` |
| `StringUtils.isNumeric(String)` | `str` | `boolean` |
| `StringUtils.isNumericSpace(String)` | `str` | `boolean` |

### 允许和排除 {#api-allowing-and-excluding}

containsOnly 检查所有字符是否都在允许范围，containsNone 排除指定字符，indexOfAnyBut 定位第一个不符合要求的位置。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.containsAny(String, String)` | `str, searchChars` | `boolean` |
| `StringUtils.containsAny(String, char[])` | `str, searchChars` | `boolean` |
| `StringUtils.containsNone(String, String)` | `str, invalidChars` | `boolean` |
| `StringUtils.containsNone(String, char[])` | `str, searchChars` | `boolean` |
| `StringUtils.containsOnly(String, String)` | `str, validChars` | `boolean` |
| `StringUtils.containsOnly(String, char[])` | `str, valid` | `boolean` |
| `StringUtils.indexOfAnyBut(String, String)` | `str, searchChars` | `int` |
| `StringUtils.indexOfAnyBut(String, char[])` | `str, searchChars` | `int` |

## 延伸阅读 {#related}

- [空值回退](defaults.md)
- [字符串](index.md)
