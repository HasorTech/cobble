---
slug: /guides/substring
sidebar_position: 17
title: "按标记截取子串 · StringUtils"
sidebar_label: "按标记截取子串"
description: "Cobble StringUtils · 从日志提取任务号时用 substringBetween 指定左右边界。标记缺失会得到 null，读取前先检查结果。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "按标记截取子串", "cobble-lang", "StringUtils", "substringBetween", "substringAfter", "ordinalIndexOf", "countMatches", "首尾分隔和多段提取", "substringBefore", "substringBeforeLast"]
---

## 运行示例 {#example}

保存为 `src/main/java/SubstringDemo.java`。

```java
import net.hasor.cobble.StringUtils;

public class SubstringDemo {
    public static void main(String[] args) throws Exception {
        String s = "job[42]:ready";
        System.out.println(StringUtils.substringBetween(s, "[", "]"));
        System.out.println(StringUtils.substringAfter(s, ":"));
        System.out.println(StringUtils.substringBetween("job", "[", "]"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SubstringDemo
```

## 结果说明 {#result}

```text
42
ready
null
```

标记缺失会得到 null，读取前先检查结果。

## 定位重复分隔符 {#search}

用 ordinalIndexOf 找到第几个分隔符，再用 countMatches 统计分隔符总数。

保存为 `src/main/java/SubstringSearchExample.java`。

```java
import net.hasor.cobble.StringUtils;

public class SubstringSearchExample {
    public static void main(String[] args) throws Exception {
        String path = "a/bb/c";
        System.out.println(StringUtils.ordinalIndexOf(path, "/", 2));
        System.out.println(StringUtils.countMatches(path, "/"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SubstringSearchExample
```

```text
4
2
```

第二个斜杠的下标是 4。出现次数从 1 开始计数，位置从 0 开始。查找失败会返回 -1。

## 首尾分隔和多段提取 {#tag-values}

文件名中有多个点时，首个点和最后一个点产生不同的前缀。成对标记则可一次提取多段。

保存为 `src/main/java/TagValues.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class TagValues {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                StringUtils.substringBefore("a.tar.gz", "."), StringUtils.substringBeforeLast("a.tar.gz",
                ".")));
        System.out.println(Arrays.toString(StringUtils.substringsBetween("[a][b]", "[", "]")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TagValues
```

```text
[a, a.tar]
[a, b]
```

## 方法参考 {#api}

### 标记边界 {#api-delimiter-boundaries}

Before 和 After 以第一次命中为界，Last 版本使用最后一次。Between 取得一段，substringsBetween 可收集多段。标记缺失时先检查返回值。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.substringAfter(String, String)` | `str, separator` | `String` |
| `StringUtils.substringAfterLast(String, String)` | `str, separator` | `String` |
| `StringUtils.substringBefore(String, String)` | `str, separator` | `String` |
| `StringUtils.substringBeforeLast(String, String)` | `str, separator` | `String` |
| `StringUtils.substringBetween(String, String)` | `str, tag` | `String` |
| `StringUtils.substringBetween(String, String, String)` | `str, open, close` | `String` |
| `StringUtils.substringsBetween(String, String, String)` | `str, open, close` | `String[]` |

## 延伸阅读 {#related}

- [按分隔符拆分](split.md)
- [判断空白字符串](strings.md)
- [判断字符类型](chars.md)
