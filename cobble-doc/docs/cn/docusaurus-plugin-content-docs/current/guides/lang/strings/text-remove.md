---
slug: /guides/text-remove
sidebar_position: 23
title: "删除和覆盖文本 · StringUtils"
sidebar_label: "删除和覆盖文本"
description: "删除固定前缀时使用 removeStart，避免误删正文中相同的内容。已知敏感字段所在区间时，用 overlay 覆盖指定区间。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "删除和覆盖文本", "StringUtils", "removeStart", "removeEndIgnoreCase", "overlay", "删除指定字符", "remove", "deleteWhitespace"]
---

## 运行示例 {#example}

保存为 `src/main/java/TextRemoveGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class TextRemoveGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.removeStart("id:id:7", "id:"));
        System.out.println(StringUtils.removeEndIgnoreCase("DATA.CSV", ".csv"));
        System.out.println(StringUtils.overlay("12345678", "****", 2, 6));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextRemoveGuide
```

## 运行结果 {#result}

```text
id:7
DATA
12****78
```

## 删除指定字符 {#compact-label}

删除连字符仍保留空格。删除空白会保留连字符。

保存为 `src/main/java/CompactLabel.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class CompactLabel {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                StringUtils.remove("a - b", '-'), StringUtils.deleteWhitespace("a - b")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CompactLabel
```

```text
[a  b, a-b]
```

## 方法参考 {#api}

### 删除边界 {#api-removal-boundaries}

remove 删除匹配内容，Start 和 End 仅限两端，IgnoreCase 忽略大小写。overlay 按下标覆盖一段，结束位置不包含在内。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.overlay(String, String, int, int)` | `str, overlay, start, end` | `String` |
| `StringUtils.remove(String, String)` | `str, remove` | `String` |
| `StringUtils.remove(String, char)` | `str, remove` | `String` |
| `StringUtils.removeEnd(String, String)` | `str, remove` | `String` |
| `StringUtils.removeEndIgnoreCase(String, String)` | `str, remove` | `String` |
| `StringUtils.removeStart(String, String)` | `str, remove` | `String` |
| `StringUtils.removeStartIgnoreCase(String, String)` | `str, remove` | `String` |

## 延伸阅读 {#related}

- [批量替换文本](replace.md)
- [字符串](index.md)
