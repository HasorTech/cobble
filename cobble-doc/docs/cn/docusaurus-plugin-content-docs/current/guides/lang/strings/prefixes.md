---
slug: /guides/prefixes
sidebar_position: 6
title: "前缀和后缀 · StringUtils"
sidebar_label: "前缀和后缀"
description: "筛选文件名时，先检查完整后缀再忽略大小写。endsWithAny 接受多个候选后缀，名称中间出现 .csv 的备份文件不会通过。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "前缀和后缀", "StringUtils", "startsWithIgnoreCase", "endsWithIgnoreCase", "endsWithAny", "路径两端", "startsWith", "startsWithAny"]
---

## 运行示例 {#example}

保存为 `src/main/java/PrefixesGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class PrefixesGuide {
    public static void main(String[] args) throws Exception {
        String file = "Order.CSV";
        System.out.println(StringUtils.startsWithIgnoreCase(file, "order"));
        System.out.println(StringUtils.endsWithIgnoreCase(file, ".csv"));
        System.out.println(StringUtils.endsWithAny("order.csv.bak", new String[]{".csv", ".tsv"}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PrefixesGuide
```

## 运行结果 {#result}

```text
true
true
false
```

## 路径两端 {#path-edges}

先检查协议候选和扩展名，再移除已知的前后缀。

保存为 `src/main/java/PathEdges.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class PathEdges {
    public static void main(String[] args) throws Exception {
        String url = "HTTPS://docs.test/a.xml";
        System.out.println(Arrays.asList(
                StringUtils.startsWith(url, "https"), StringUtils.startsWithAny(url, new String[]{"HTTP:",
                "HTTPS:"})));
        System.out.println(StringUtils.endsWith(url, ".xml"));
        System.out.println(StringUtils.removeEnd(StringUtils.removeStartIgnoreCase(url, "https://"), ".xml"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PathEdges
```

```text
[false, true]
true
docs.test/a
```

## 方法参考 {#api}

### 两端匹配 {#api-boundary-matches}

单个前后缀可指定忽略大小写，多个候选值使用 Any 系列。只关心两端时不必搜索整个文本。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.endsWith(String, String)` | `str, suffix` | `boolean` |
| `StringUtils.endsWithAny(String, String[])` | `string, searchStrings` | `boolean` |
| `StringUtils.endsWithIgnoreCase(String, String)` | `str, suffix` | `boolean` |
| `StringUtils.startsWith(String, String)` | `str, prefix` | `boolean` |
| `StringUtils.startsWithAny(String, String[])` | `string, searchStrings` | `boolean` |
| `StringUtils.startsWithIgnoreCase(String, String)` | `str, prefix` | `boolean` |

## 延伸阅读 {#related}

- [比较文本差异](text-compare.md)
- [字符串](index.md)
