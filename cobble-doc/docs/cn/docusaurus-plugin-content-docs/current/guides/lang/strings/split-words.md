---
slug: /guides/split-words
sidebar_position: 16
title: "按字符类型切词 · StringUtils"
sidebar_label: "按字符类型切词"
description: "从 Java 名称提取单词时，splitByCharacterTypeCamelCase 会把连续大写字母结尾处的新词首字母交给下一个词，数字单独成组。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "按字符类型切词", "StringUtils", "splitByCharacterType", "splitByCharacterTypeCamelCase"]
---

## 运行示例 {#example}

保存为 `src/main/java/SplitWordsGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class SplitWordsGuide {
    public static void main(String[] args) throws Exception {
        String input = "XMLParser2";
        System.out.println(java.util.Arrays.toString(StringUtils.splitByCharacterType(input)));
        System.out.println(java.util.Arrays.toString(StringUtils.splitByCharacterTypeCamelCase(input)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SplitWordsGuide
```

## 运行结果 {#result}

```text
[XMLP, arser, 2]
[XML, Parser, 2]
```

## 方法参考 {#api}

### 字符边界 {#api-character-boundaries}

普通版本在字符类别变化时切分，CamelCase 版本还考虑首字母大写的单词紧接缩写的情况。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.splitByCharacterType(String)` | `str` | `String[]` |
| `StringUtils.splitByCharacterTypeCamelCase(String)` | `str` | `String[]` |

## 延伸阅读 {#related}

- [多字符分隔符](split-rules.md)
- [字符串](index.md)
