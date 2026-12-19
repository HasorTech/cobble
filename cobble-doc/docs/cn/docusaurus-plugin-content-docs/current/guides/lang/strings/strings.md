---
slug: /guides/strings
sidebar_position: 1
title: "判断空白字符串 · StringUtils"
sidebar_label: "判断空白字符串"
description: "Cobble StringUtils · 表单只填空格时，isEmpty 仍会看到字符。必填项用 isBlank 同时拦住 null、空串和纯空白。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "判断空白字符串", "cobble-lang", "StringUtils", "isEmpty", "isBlank", "缺省文本", "getOrDefault", "quote"]
---

## 运行示例 {#example}

保存为 `src/main/java/StringsDemo.java`。

```java
import net.hasor.cobble.StringUtils;

public class StringsDemo {
    public static void main(String[] args) throws Exception {
        String s = " \t";
        System.out.println(StringUtils.isEmpty(s));
        System.out.println(StringUtils.isBlank(s));
        System.out.println(StringUtils.isBlank(null));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StringsDemo
```

## 结果说明 {#result}

```text
false
true
true
```

必填项用 isBlank 同时拦住 null、空串和纯空白。

## 缺省文本 {#missing-label}

缺失字段先取默认值，再计算展示长度并加引号。单独观察空引用的长度。

保存为 `src/main/java/MissingLabel.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class MissingLabel {
    public static void main(String[] args) throws Exception {
        String label = StringUtils.getOrDefault(null, "draft");
        System.out.println(Arrays.asList(
                StringUtils.quote(label), StringUtils.length(label), StringUtils.length(null),
                StringUtils.toString(42)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MissingLabel
```

```text
["draft", 5, 0, 42]
```

## 方法参考 {#api}

### 空白和长度 {#api-whitespace-and-length}

空串的长度为零。判断必填输入时通常使用非空白条件。isWhitespace 针对字符组成，和允许 null 的空白判断用途不同。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.isBlank(CharSequence)` | `str` | `boolean` |
| `StringUtils.isEmpty(CharSequence)` | `str` | `boolean` |
| `StringUtils.isNotBlank(CharSequence)` | `str` | `boolean` |
| `StringUtils.isNotEmpty(CharSequence)` | `str` | `boolean` |
| `StringUtils.isWhitespace(String)` | `str` | `boolean` |
| `StringUtils.length(String)` | `str` | `int` |

## 延伸阅读 {#related}

- [判断字符类型](chars.md)
- [清理空白](trim.md)
- [转换命名风格](case.md)
