---
slug: /guides/join
sidebar_position: 19
title: "拼接字符串 · StringUtils"
sidebar_label: "拼接字符串"
description: "Cobble StringUtils · 拼接标签时，join 为 null 留下空位。生成紧凑列表前用 clearNull 移除空引用，空字符串仍会占位。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "拼接字符串", "cobble-lang", "ArrayUtils", "StringUtils", "join", "clearNull"]
---

## 运行示例 {#example}

保存为 `src/main/java/JoinDemo.java`。

```java
import net.hasor.cobble.ArrayUtils;
import net.hasor.cobble.StringUtils;

public class JoinDemo {
    public static void main(String[] args) throws Exception {
        String[] tags = {"new", null, "paid"};
        System.out.println(StringUtils.join(tags, ","));
        System.out.println(StringUtils.join(ArrayUtils.clearNull(tags), ","));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=JoinDemo
```

## 结果说明 {#result}

```text
new,,paid
new,paid
```

生成紧凑列表前用 clearNull 移除空引用，空字符串仍会占位。

## 方法参考 {#api}

### 拼接范围 {#api-join-ranges}

数组重载可以限定起始和结束位置，结束位置不参与拼接。Iterable 或 Iterator 版本消费输入序列。保留 null 会在分隔符之间留下空位。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.join(Object[])` | `array` | `String` |
| `StringUtils.join(Iterable<?>, String)` | `iterable, separator` | `String` |
| `StringUtils.join(Iterable<?>, char)` | `iterable, separator` | `String` |
| `StringUtils.join(Iterator<?>, String)` | `iterator, separator` | `String` |
| `StringUtils.join(Iterator<?>, char)` | `iterator, separator` | `String` |
| `StringUtils.join(Object[], String)` | `array, separator` | `String` |
| `StringUtils.join(Object[], char)` | `array, separator` | `String` |
| `StringUtils.join(Object[], String, int, int)` | `array, separator, startIndex, endIndex` | `String` |
| `StringUtils.join(Object[], char, int, int)` | `array, separator, startIndex, endIndex` | `String` |

## 延伸阅读 {#related}

- [替换模板占位符](tokens.md)
- [判断空白字符串](strings.md)
- [判断字符类型](chars.md)
