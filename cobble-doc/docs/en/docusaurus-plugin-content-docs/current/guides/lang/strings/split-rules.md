---
slug: /guides/split-rules
sidebar_position: 15
title: "Split on a complete separator · StringUtils"
sidebar_label: "Split on a complete separator"
description: "Use splitByWholeSeparator when a protocol reserves a pair of colons. A single colon inside a field survives only if the entire separator is matched."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Split on a complete separator", "StringUtils", "splitByWholeSeparator", "Adjacent delimiters", "splitKeep"]
---

## Run the example {#example}

Save as `src/main/java/SplitRulesGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class SplitRulesGuide {
    public static void main(String[] args) throws Exception {
        String input = "x:y::z";
        System.out.println(java.util.Arrays.toString(StringUtils.split(input, "::")));
        System.out.println(java.util.Arrays.toString(StringUtils.splitByWholeSeparator(input, "::")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SplitRulesGuide
```

## Output {#result}

```text
[x, y, z]
[x:y, z]
```

## Adjacent delimiters {#keep-fields}

Compare adjacent and trailing empty fields for a character and a multi-character separator.

Save as `src/main/java/KeepFields.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class KeepFields {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.toString(StringUtils.splitKeep("a,,b,", ',')));
        System.out.println(Arrays.toString(StringUtils.splitByWholeSeparatorPreserveAllTokens("a::::b::", "::")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=KeepFields
```

```text
[a, ,, ,, b, ,]
[a, , b, ]
```

## Method reference {#api}

### Whole separators {#api-whole-separators}

The delimiter is matched as a unit. Preserve empty entries for positional input and use max to cap the number of results.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.splitByWholeSeparator(String, String)` | `str, separator` | `String[]` |
| `StringUtils.splitByWholeSeparator(String, String, int)` | `str, separator, max` | `String[]` |
| `StringUtils.splitByWholeSeparatorPreserveAllTokens(String, String)` | `str, separator` | `String[]` |
| `StringUtils.splitByWholeSeparatorPreserveAllTokens(String, String, int)` | `str, separator, max` | `String[]` |

## Related guides {#related}

- [Split by delimiter](split.md)
- [Strings](index.md)
