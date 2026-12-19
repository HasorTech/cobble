---
slug: /guides/trim
sidebar_position: 8
title: "清理空白 · StringUtils"
sidebar_label: "清理空白"
description: "Cobble StringUtils · 清理复制来的文字时，strip 可以去掉两端的全角宽空格。若内部连续空白也需要折叠，再用 normalizeSpace。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "清理空白", "cobble-lang", "StringUtils", "trim", "strip", "normalizeSpace", "边界字符和空值", "trimBlankStart", "trimBlankEnd"]
---

## 运行示例 {#example}

保存为 `src/main/java/TrimDemo.java`。

```java
import net.hasor.cobble.StringUtils;

public class TrimDemo {
    public static void main(String[] args) throws Exception {
        String s = "\u2003red   fox\u2003";
        System.out.println("[" + StringUtils.trim(s) + "]");
        System.out.println("[" + StringUtils.strip(s) + "]");
        System.out.println(StringUtils.normalizeSpace(s));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TrimDemo
```

## 结果说明 {#result}

```text
[ red   fox ]
[red   fox]
red fox
```

若内部连续空白也需要折叠，再用 normalizeSpace。

## 边界字符和空值 {#trim-edges}

指定字符只清理对应边界。用方括号标出保留的空格，再比较空串和空引用两种回退策略。

保存为 `src/main/java/TrimEdges.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class TrimEdges {
    public static void main(String[] args) throws Exception {
        String s = " a ";
        System.out.println("[" + StringUtils.trimBlankStart(s) + "][" + StringUtils.trimBlankEnd(s) + "][" + StringUtils.trimBlank(s) + "]");
        System.out.println(Arrays.asList(
                StringUtils.trimStart("--a--", '-'), StringUtils.trimEnd("--a--", '-')));
        System.out.println(Arrays.asList(
                StringUtils.stripStart("xyaxy", "xy"), StringUtils.stripEnd("xyaxy", "xy")));
        System.out.println(Arrays.toString(StringUtils.stripAll(new String[]{" a ", " b "})));
        System.out.println(Arrays.asList(
                StringUtils.trimToEmpty(null).length(), StringUtils.trimToNull(" ") == null));
        System.out.println(Arrays.asList(
                StringUtils.stripToEmpty(null).length(), StringUtils.stripToNull(" ") == null));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TrimEdges
```

```text
[a ][ a][a]
[a--, --a]
[axy, xya]
[a, b]
[0, true]
[0, true]
```

## 方法参考 {#api}

### 按字符集合清理 {#api-stripping-character-sets}

strip 可指定要移除的字符集合，Start 和 End 分别处理一端。stripAll 用于字符串数组，ToNull 和 ToEmpty 决定空白结果的表示。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.strip(String)` | `str` | `String` |
| `StringUtils.strip(String, String)` | `str, stripChars` | `String` |
| `StringUtils.stripAll(String[])` | `strs` | `String[]` |
| `StringUtils.stripAll(String[], String)` | `strs, stripChars` | `String[]` |
| `StringUtils.stripEnd(String, String)` | `str, stripChars` | `String` |
| `StringUtils.stripStart(String, String)` | `str, stripChars` | `String` |
| `StringUtils.stripToEmpty(String)` | `str` | `String` |
| `StringUtils.stripToNull(String)` | `str` | `String` |

### 首尾和内部空白 {#api-boundary-and-internal-whitespace}

trim 处理两端的低位字符。normalizeSpace 还合并内部连续空白，deleteWhitespace 直接移除空白。保留字段边界时避免对整行删除空白。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.deleteWhitespace(String)` | `str` | `String` |
| `StringUtils.normalizeSpace(String)` | `str` | `String` |
| `StringUtils.trim(String)` | `str` | `String` |
| `StringUtils.trim(String, char)` | `str, trimChar` | `String` |
| `StringUtils.trimBlank(String)` | `str` | `String` |
| `StringUtils.trimBlankEnd(String)` | `str` | `String` |
| `StringUtils.trimBlankStart(String)` | `str` | `String` |
| `StringUtils.trimEnd(String, char)` | `str, trimChar` | `String` |
| `StringUtils.trimStart(String, char)` | `str, trimChar` | `String` |
| `StringUtils.trimToEmpty(String)` | `str` | `String` |
| `StringUtils.trimToNull(String)` | `str` | `String` |

## 延伸阅读 {#related}

- [转换命名风格](case.md)
- [判断空白字符串](strings.md)
- [判断字符类型](chars.md)
