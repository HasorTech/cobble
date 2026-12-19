---
slug: /guides/text-compare
sidebar_position: 5
title: "比较文本差异 · StringUtils"
sidebar_label: "比较文本差异"
description: "用 StringUtils 对比公共前缀、首个差异位置和编辑距离。通过大小写、空白和多候选匹配示例，区分相等判断和差异度量。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "比较文本差异", "cobble-lang", "StringUtils", "getCommonPrefix", "选项匹配", "equalsIgnoreCase"]
---

## 运行示例 {#example}

保存为 `src/main/java/TextCompareExample.java`。

```java
import net.hasor.cobble.StringUtils;

public class TextCompareExample {
    public static void main(String[] args) throws Exception {
        String a = "order1.csv";
        String b = "order2.csv";
        System.out.println(StringUtils.getCommonPrefix(new String[]{a, b}));
        System.out.println(StringUtils.indexOfDifference(a, b));
        System.out.println(StringUtils.getLevenshteinDistance(a, b));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextCompareExample
```

## 结果说明 {#result}

```text
order
5
1
```

下标从零开始。两个名称的第六个字符不同，只需替换一个字符。比较文件名时可先检查公共前缀，再用编辑距离给近似名称排序。

## 选项匹配 {#match-labels}

本段需要[开发版依赖](../index.md#development)。比较大小写、空白值和多个候选项。`equalsAnyIgnoreCase` 用于从一组允许的名称中匹配输入。

保存为 `src/main/java/MatchLabels.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class MatchLabels {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                StringUtils.equals("GET", "get"), StringUtils.equalsIgnoreCase("GET", "get")));
        System.out.println(Arrays.asList(
                StringUtils.equalsBlankIgnoreCase("", " "), StringUtils.equalsAnyIgnoreCase("get", "GET",
                "POST")));
        System.out.println(StringUtils.difference("user.id", "user.name"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MatchLabels
```

```text
[false, true]
[true, true]
name
```

## 方法参考 {#api}

### 相等判断 {#api-equality}

忽略大小写不自动去掉空白。equalsBlankIgnoreCase 先执行 trimToEmpty，因此 null 和仅有普通空格的输入也可以相等。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.equals(String, String)` | `str1, str2` | `boolean` |
| `StringUtils.equalsAnyIgnoreCase(String, String...)`（仅开发版） | `value, candidates` | `boolean` |
| `StringUtils.equalsBlankIgnoreCase(String, String)` | `str1, str2` | `boolean` |
| `StringUtils.equalsIgnoreCase(String, String)` | `str1, str2` | `boolean` |

### 差异范围 {#api-extent-of-differences}

indexOfDifference 返回首个差异的下标，difference 取得第二个输入从该处开始的内容。编辑距离表示变换次数，不能作为下标使用。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.difference(String, String)` | `str1, str2` | `String` |
| `StringUtils.getCommonPrefix(String[])` | `strs` | `String` |
| `StringUtils.getLevenshteinDistance(String, String)` | `s, t` | `int` |
| `StringUtils.indexOfDifference(String[])` | `strs` | `int` |
| `StringUtils.indexOfDifference(String, String)` | `str1, str2` | `int` |

## 延伸阅读 {#related}

- [判断字符类型](chars.md)
- [判断空白字符串](strings.md)
