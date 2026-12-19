---
slug: /guides/split
sidebar_position: 14
title: "Split by delimiter · StringUtils"
sidebar_label: "Split by delimiter"
description: "Cobble StringUtils · Keep empty fields when column positions matter. split skips gaps while splitPreserveAllTokens retains even the trailing field."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Split by delimiter", "cobble-lang", "StringUtils", "split", "splitPreserveAllTokens"]
---

## Run the example {#example}

Save the class as `src/main/java/SplitDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class SplitDemo {
    public static void main(String[] args) throws Exception {
        String row = "A,,C,";
        System.out.println(Arrays.toString(StringUtils.split(row, ",")));
        System.out.println(Arrays.toString(StringUtils.splitPreserveAllTokens(row, ",")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SplitDemo
```

## Reading the result {#result}

```text
[A, C]
[A, , C, ]
```

split skips gaps while splitPreserveAllTokens retains even the trailing field.

## Method reference {#api}

### Keeping fields {#api-keeping-fields}

split skips empty items between adjacent delimiters. PreserveAllTokens keeps those items. splitKeep retains delimiter information. Choose based on the field contract.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.split(String)` | `str` | `String[]` |
| `StringUtils.split(String, String)` | `str, separatorChars` | `String[]` |
| `StringUtils.split(String, char)` | `str, separatorChar` | `String[]` |
| `StringUtils.split(String, String, int)` | `str, separatorChars, max` | `String[]` |
| `StringUtils.splitKeep(String, String)` | `str, separatorStr` | `String[]` |
| `StringUtils.splitKeep(String, char)` | `str, separatorChar` | `String[]` |
| `StringUtils.splitPreserveAllTokens(String)` | `str` | `String[]` |
| `StringUtils.splitPreserveAllTokens(String, String)` | `str, separatorChars` | `String[]` |
| `StringUtils.splitPreserveAllTokens(String, char)` | `str, separatorChar` | `String[]` |
| `StringUtils.splitPreserveAllTokens(String, String, int)` | `str, separatorChars, max` | `String[]` |

## Related guides {#related}

- [Extract delimited text](substring.md)
- [Check for blank strings](strings.md)
- [Classify characters](chars.md)
