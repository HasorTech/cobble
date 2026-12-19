---
slug: /guides/convert-list
sidebar_position: 2
title: "转换分隔列表 · ArrayConverter"
sidebar_label: "转换分隔列表"
description: "把配置中的端口列表转换为 int 数组时，用 ArrayConverter 指定数组类型和元素转换器，再设置分隔符。示例只改变局部实例的配置。"
keywords: ["Cobble", "Java 17", "cobble-lang", "类型转换", "转换分隔列表", "ArrayConverter", "IntegerConverter", "setDelimiter", "toString", "数组转回文本", "setAllowedChars", "convert"]
---

## 运行示例 {#example}

保存为 `src/main/java/ConvertListGuide.java`。

```java
import net.hasor.cobble.convert.convert.ArrayConverter;
import net.hasor.cobble.convert.convert.IntegerConverter;

public class ConvertListGuide {
    public static void main(String[] args) throws Exception {
        var converter = new ArrayConverter(int[].class, new IntegerConverter());
        converter.setDelimiter(';');
        int[] ports = (int[]) converter.convert(int[].class, "80;443");
        System.out.println(java.util.Arrays.toString(ports));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ConvertListGuide
```

## 运行结果 {#result}

```text
[80, 443]
```

## 数组转回文本 {#array-format}

允许负号参与解析。将同一个数组转为字符串时，比较仅取首项和输出全部元素。

保存为 `src/main/java/ArrayFormat.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.convert.convert.ArrayConverter;
import net.hasor.cobble.convert.convert.IntegerConverter;

public class ArrayFormat {
    public static void main(String[] args) throws Exception {
        var a = new ArrayConverter(int[].class, new IntegerConverter());
        a.setAllowedChars(new char[]{'-'});
        int[] values = (int[]) a.convert(int[].class, "-1,2");
        a.setOnlyFirstToString(true);
        System.out.println(a.convert(String.class, values));
        a.setOnlyFirstToString(false);
        System.out.println(Arrays.asList(a.convert(String.class, values), !a.toString().isEmpty()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArrayFormat
```

```text
-1
[-1,2, true]
```

## 方法参考 {#api}

### 数组转换规则 {#api-array-conversion-settings}

设置分隔符和允许的字符时，保留元素自身需要的符号。反向转成文本时，setOnlyFirstToString 控制是否仅输出第一项。

`net.hasor.cobble.convert.convert.ArrayConverter`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ArrayConverter.setAllowedChars(char[])` | `allowedChars` | `void` |
| `ArrayConverter.setDelimiter(char)` | `delimiter` | `void` |
| `ArrayConverter.setOnlyFirstToString(boolean)` | `onlyFirstToString` | `void` |
| `ArrayConverter.toString()` | — | `String` |

## 延伸阅读 {#related}

- [转换请求参数](type-conversion.md)
- [类型转换](index.md)
