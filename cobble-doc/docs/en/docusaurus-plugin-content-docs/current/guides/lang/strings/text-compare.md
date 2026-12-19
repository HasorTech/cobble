---
slug: /guides/text-compare
sidebar_position: 5
title: "Compare strings · StringUtils"
sidebar_label: "Compare strings"
description: "Compare common prefixes, first differences and edit distance in StringUtils. Try blank inputs, case folding and matching against multiple options."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Compare strings", "cobble-lang", "StringUtils", "getCommonPrefix", "Option matching", "equalsIgnoreCase"]
---

## Run the example {#example}

Save as `src/main/java/TextCompareExample.java`.

```java
import net.hasor.cobble.StringUtils;

public class TextCompareExample {
    public static void main(String[] args) throws Exception {
        String a = "order1.csv";
        String b = "order2.csv";
        System.out.println(StringUtils.getCommonPrefix(new String[]{a, b}));
        System.out.println(StringUtils.indexOfDifference(a, b));
        System.out.println(StringUtils.getLevenshteinDistance(a, b));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextCompareExample
```

## Result {#result}

```text
order
5
1
```

The sixth character differs at zero-based index 5. One substitution is enough. Filter by a common prefix before ranking similar names by edit distance.

## Option matching {#match-labels}

This section requires the [development build](../index.md#development). Compare case, blank values and multiple candidates. Use `equalsAnyIgnoreCase` to check an input against allowed names.

Save as `src/main/java/MatchLabels.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class MatchLabels {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                StringUtils.equals("GET", "get"), StringUtils.equalsIgnoreCase("GET", "get")));
        System.out.println(Arrays.asList(
                StringUtils.equalsBlankIgnoreCase("", " "), StringUtils.equalsAnyIgnoreCase("get", "GET",
                "POST")));
        System.out.println(StringUtils.difference("user.id", "user.name"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MatchLabels
```

```text
[false, true]
[true, true]
name
```

## Method reference {#api}

### Equality {#api-equality}

Case-insensitive comparison alone does not trim. equalsBlankIgnoreCase applies trimToEmpty first, so null and an input containing only plain spaces can compare equal.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.equals(String, String)` | `str1, str2` | `boolean` |
| `StringUtils.equalsAnyIgnoreCase(String, String...)` (development only) | `value, candidates` | `boolean` |
| `StringUtils.equalsBlankIgnoreCase(String, String)` | `str1, str2` | `boolean` |
| `StringUtils.equalsIgnoreCase(String, String)` | `str1, str2` | `boolean` |

### Extent of differences {#api-extent-of-differences}

indexOfDifference returns the first differing position. difference returns the second input from that position. Edit distance counts changes and is not an index.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.difference(String, String)` | `str1, str2` | `String` |
| `StringUtils.getCommonPrefix(String[])` | `strs` | `String` |
| `StringUtils.getLevenshteinDistance(String, String)` | `s, t` | `int` |
| `StringUtils.indexOfDifference(String[])` | `strs` | `int` |
| `StringUtils.indexOfDifference(String, String)` | `str1, str2` | `int` |

## Related guides {#related}

- [Classify characters](chars.md)
- [Check for blank strings](strings.md)
