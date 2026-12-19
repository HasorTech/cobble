---
slug: /guides/text-layout
sidebar_position: 12
title: "文本补齐和缩写 · StringUtils"
sidebar_label: "文本补齐和缩写"
description: "用 StringUtils 为编号补零、居中显示短标签，并用 abbreviate 限制长文本的输出长度，适合生成固定宽度的纯文本报表。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "文本补齐和缩写", "cobble-lang", "StringUtils", "leftPad"]
---

## 运行示例 {#example}

保存为 `src/main/java/TextLayoutExample.java`。

```java
import net.hasor.cobble.StringUtils;

public class TextLayoutExample {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.leftPad("42", 5, '0'));
        System.out.println(StringUtils.rightPad("ID", 4, '-'));
        System.out.println(StringUtils.center("OK", 6, '-'));
        System.out.println(StringUtils.abbreviate("processing", 7));
        System.out.println(StringUtils.abbreviateMiddle("orders.csv", "...", 9));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextLayoutExample
```

## 结果说明 {#result}

```text
00042
ID--
--OK--
proc...
ord...csv
```

补齐操作只会扩展较短的字符串。缩写时三个点占用输出宽度。这里按 Java 字符串长度计算，中文字符的终端显示宽度可能不同。

## 方法参考 {#api}

### 宽度选择 {#api-width-selection}

leftPad 和 rightPad 指定补齐方向，center 在两端分配填充。abbreviateMiddle 适合保留文件扩展名，abbreviate 更适合展示开头。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.abbreviate(String, int)` | `str, maxWidth` | `String` |
| `StringUtils.abbreviate(String, int, int)` | `str, offset, maxWidth` | `String` |
| `StringUtils.abbreviateMiddle(String, String, int)` | `str, middle, length` | `String` |
| `StringUtils.center(String, int)` | `str, size` | `String` |
| `StringUtils.center(String, int, String)` | `str, size, padStr` | `String` |
| `StringUtils.center(String, int, char)` | `str, size, padChar` | `String` |
| `StringUtils.leftPad(String, int)` | `str, size` | `String` |
| `StringUtils.leftPad(String, int, String)` | `str, size, padStr` | `String` |
| `StringUtils.leftPad(String, int, char)` | `str, size, padChar` | `String` |
| `StringUtils.rightPad(String, int)` | `str, size` | `String` |
| `StringUtils.rightPad(String, int, String)` | `str, size, padStr` | `String` |
| `StringUtils.rightPad(String, int, char)` | `str, size, padChar` | `String` |

## 延伸阅读 {#related}

- [转换命名风格](case.md)
- [清理空白](trim.md)
