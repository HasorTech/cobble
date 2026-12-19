---
slug: /guides/text-window
sidebar_position: 18
title: "按位置截取 · StringUtils"
sidebar_label: "按位置截取"
description: "按固定宽度读取编号时，mid 接收起点和长度，而 substring 接收起点和结束位置。right 适用于只关心末尾几位的字段。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "按位置截取", "StringUtils", "left", "mid", "substring", "right"]
---

## 运行示例 {#example}

保存为 `src/main/java/TextWindowGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class TextWindowGuide {
    public static void main(String[] args) throws Exception {
        String code = "CN202608";
        System.out.println(StringUtils.left(code, 2));
        System.out.println(StringUtils.mid(code, 2, 4));
        System.out.println(StringUtils.substring(code, 2, 6));
        System.out.println(StringUtils.right(code, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextWindowGuide
```

## 运行结果 {#result}

```text
CN
2026
2026
08
```

## 方法参考 {#api}

### 下标和长度 {#api-indices-and-lengths}

left 和 right 按长度取两端。mid 使用起点和长度，substring 的结束位置不包含在结果内。负数下标的行为应与所选方法对应。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.left(String, int)` | `str, len` | `String` |
| `StringUtils.mid(String, int, int)` | `str, pos, len` | `String` |
| `StringUtils.right(String, int)` | `str, len` | `String` |
| `StringUtils.substring(String, int)` | `str, start` | `String` |
| `StringUtils.substring(String, int, int)` | `str, start, end` | `String` |

## 延伸阅读 {#related}

- [按标记截取子串](substring.md)
- [字符串](index.md)
