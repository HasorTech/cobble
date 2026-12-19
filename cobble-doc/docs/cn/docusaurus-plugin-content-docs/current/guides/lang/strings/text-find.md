---
slug: /guides/text-find
sidebar_position: 7
title: "查找字符位置 · StringUtils"
sidebar_label: "查找字符位置"
description: "从路径中取出文件名时用 lastIndexOf 找到最后一个斜杠。第一个分隔符和匹配总数则分别由 indexOf 和 countMatches 返回。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "查找字符位置", "StringUtils", "indexOf", "lastIndexOf", "countMatches", "分隔符和搜索方向", "contains", "containsIgnoreCase"]
---

## 运行示例 {#example}

保存为 `src/main/java/TextFindGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class TextFindGuide {
    public static void main(String[] args) throws Exception {
        String path = "a/b/c";
        System.out.println(StringUtils.indexOf(path, "/"));
        System.out.println(StringUtils.lastIndexOf(path, "/"));
        System.out.println(StringUtils.countMatches(path, "/"));
        System.out.println(StringUtils.substringAfterLast(path, "/"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextFindGuide
```

## 运行结果 {#result}

```text
1
3
2
c
```

## 分隔符和搜索方向 {#find-delimiters}

候选字符适合检查分隔符，候选子串适合定位路径片段。从右数第二个斜线可定位父目录的起点。

保存为 `src/main/java/FindDelimiters.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class FindDelimiters {
    public static void main(String[] args) throws Exception {
        String s = "src/API/v1/API";
        char[] sep = {'/', ':'};
        System.out.println(Arrays.asList(
                StringUtils.contains(s, "api"), StringUtils.containsIgnoreCase(s, "api")));
        System.out.println(Arrays.asList(
                StringUtils.containsAny(s, sep), StringUtils.containsNone(s, sep)));
        System.out.println(Arrays.asList(
                StringUtils.indexOfAny(s, sep), StringUtils.lastIndexOfAny(s, new String[]{"API", "v1"})));
        System.out.println(Arrays.asList(
                StringUtils.indexOfIgnoreCase(s, "api"), StringUtils.lastIndexOfIgnoreCase(s, "api")));
        System.out.println(StringUtils.lastOrdinalIndexOf(s, "/", 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FindDelimiters
```

```text
[false, true]
[true, false]
[3, 11]
[4, 11]
7
```

## 方法参考 {#api}

### 方向和次数 {#api-direction-and-occurrence}

indexOf 和 lastIndexOf 的位置从零开始。ordinalIndexOf 按第几次出现定位，第一次传 1。未命中检查负下标，不能直接传入截取操作。

<details>
<summary>StringUtils 的 22 个方法签名</summary>

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.contains(String, String)` | `str, searchStr` | `boolean` |
| `StringUtils.contains(String, char)` | `str, searchChar` | `boolean` |
| `StringUtils.containsIgnoreCase(String, String)` | `str, searchStr` | `boolean` |
| `StringUtils.countMatches(String, String)` | `str, sub` | `int` |
| `StringUtils.indexOf(String, String)` | `str, searchStr` | `int` |
| `StringUtils.indexOf(String, char)` | `str, searchChar` | `int` |
| `StringUtils.indexOf(String, String, int)` | `str, searchStr, startPos` | `int` |
| `StringUtils.indexOf(String, char, int)` | `str, searchChar, startPos` | `int` |
| `StringUtils.indexOfAny(String, String)` | `str, searchChars` | `int` |
| `StringUtils.indexOfAny(String, String[])` | `str, searchStrs` | `int` |
| `StringUtils.indexOfAny(String, char[])` | `str, searchChars` | `int` |
| `StringUtils.indexOfIgnoreCase(String, String)` | `str, searchStr` | `int` |
| `StringUtils.indexOfIgnoreCase(String, String, int)` | `str, searchStr, startPos` | `int` |
| `StringUtils.lastIndexOf(String, String)` | `str, searchStr` | `int` |
| `StringUtils.lastIndexOf(String, char)` | `str, searchChar` | `int` |
| `StringUtils.lastIndexOf(String, String, int)` | `str, searchStr, startPos` | `int` |
| `StringUtils.lastIndexOf(String, char, int)` | `str, searchChar, startPos` | `int` |
| `StringUtils.lastIndexOfAny(String, String[])` | `str, searchStrs` | `int` |
| `StringUtils.lastIndexOfIgnoreCase(String, String)` | `str, searchStr` | `int` |
| `StringUtils.lastIndexOfIgnoreCase(String, String, int)` | `str, searchStr, startPos` | `int` |
| `StringUtils.lastOrdinalIndexOf(String, String, int)` | `str, searchStr, ordinal` | `int` |
| `StringUtils.ordinalIndexOf(String, String, int)` | `str, searchStr, ordinal` | `int` |

</details>

## 延伸阅读 {#related}

- [前缀和后缀](prefixes.md)
- [字符串](index.md)
