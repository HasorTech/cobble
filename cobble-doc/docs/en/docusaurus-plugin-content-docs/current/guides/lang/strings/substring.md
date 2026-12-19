---
slug: /guides/substring
sidebar_position: 17
title: "Extract delimited text · StringUtils"
sidebar_label: "Extract delimited text"
description: "Cobble StringUtils · Extract the job ID from a log line with substringBetween. Missing markers yield null, so check the result before parsing it."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Extract delimited text", "cobble-lang", "StringUtils", "substringBetween", "substringAfter", "ordinalIndexOf", "countMatches", "First, last and repeated delimiters", "substringBefore", "substringBeforeLast"]
---

## Run the example {#example}

Save the class as `src/main/java/SubstringDemo.java`.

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

## Reading the result {#result}

```text
42
ready
null
```

Missing markers yield null, so check the result before parsing it.

## Locate repeated delimiters {#search}

Use ordinalIndexOf to locate a particular occurrence and countMatches to count all separators.

Save as `src/main/java/SubstringSearchExample.java`.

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

The second slash is at index 4. Occurrences start at one and positions at zero. A missing occurrence returns -1.

## First, last and repeated delimiters {#tag-values}

Split a filename at its first or last dot and extract several values enclosed by paired delimiters.

Save as `src/main/java/TagValues.java`.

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

## Method reference {#api}

### Delimiter boundaries {#api-delimiter-boundaries}

Before and After use the first occurrence and Last variants the final one. Between selects one segment while substringsBetween collects several. Check results when delimiters are missing.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.substringAfter(String, String)` | `str, separator` | `String` |
| `StringUtils.substringAfterLast(String, String)` | `str, separator` | `String` |
| `StringUtils.substringBefore(String, String)` | `str, separator` | `String` |
| `StringUtils.substringBeforeLast(String, String)` | `str, separator` | `String` |
| `StringUtils.substringBetween(String, String)` | `str, tag` | `String` |
| `StringUtils.substringBetween(String, String, String)` | `str, open, close` | `String` |
| `StringUtils.substringsBetween(String, String, String)` | `str, open, close` | `String[]` |

## Related guides {#related}

- [Split by delimiter](split.md)
- [Check for blank strings](strings.md)
- [Classify characters](chars.md)
