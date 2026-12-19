---
slug: /guides/text-reverse
sidebar_position: 13
title: "反转和重复 · StringUtils"
sidebar_label: "反转和重复"
description: "调整域名顺序时用 reverseDelimited 反转各段，段内字符保持原顺序。reverse 反转整串字符，repeat 可以生成固定长度的分隔线。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "反转和重复", "StringUtils", "reverseDelimited", "reverse", "repeat"]
---

## 运行示例 {#example}

保存为 `src/main/java/TextReverseGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class TextReverseGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.reverseDelimited("app.example.org", '.'));
        System.out.println(StringUtils.reverse("abc"));
        System.out.println(StringUtils.repeat("-", 4));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextReverseGuide
```

## 运行结果 {#result}

```text
org.example.app
cba
----
```

## 方法参考 {#api}

### 反转单位 {#api-reversal-unit}

reverse 对整串操作，reverseDelimited 调换各段顺序。repeat 的分隔符重载只在副本之间插入分隔符。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.repeat(String, int)` | `str, repeat` | `String` |
| `StringUtils.repeat(char, int)` | `character, repeat` | `String` |
| `StringUtils.repeat(String, String, int)` | `str, separator, repeat` | `String` |
| `StringUtils.reverse(String)` | `str` | `String` |
| `StringUtils.reverseDelimited(String, char)` | `str, separatorChar` | `String` |

## 延伸阅读 {#related}

- [文本补齐和缩写](text-layout.md)
- [字符串](index.md)
