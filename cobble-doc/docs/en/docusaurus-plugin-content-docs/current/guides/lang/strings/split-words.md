---
slug: /guides/split-words
sidebar_position: 16
title: "Split words by character type · StringUtils"
sidebar_label: "Split words by character type"
description: "Split Java identifiers into words with splitByCharacterTypeCamelCase. It separates trailing numbers and preserves acronyms before a mixed-case word."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Split words by character type", "StringUtils", "splitByCharacterType", "splitByCharacterTypeCamelCase"]
---

## Run the example {#example}

Save as `src/main/java/SplitWordsGuide.java`.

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

## Output {#result}

```text
[XMLP, arser, 2]
[XML, Parser, 2]
```

## Method reference {#api}

### Character boundaries {#api-character-boundaries}

The basic form splits on character categories. The camel-case form adjusts boundaries between an acronym and a capitalized word.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.splitByCharacterType(String)` | `str` | `String[]` |
| `StringUtils.splitByCharacterTypeCamelCase(String)` | `str` | `String[]` |

## Related guides {#related}

- [Split on a complete separator](split-rules.md)
- [Strings](index.md)
