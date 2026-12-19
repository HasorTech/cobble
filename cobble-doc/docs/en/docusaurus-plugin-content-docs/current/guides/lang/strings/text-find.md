---
slug: /guides/text-find
sidebar_position: 7
title: "Locate text · StringUtils"
sidebar_label: "Locate text"
description: "Use lastIndexOf to find the last slash in a path. Compare the first and last indices and count occurrences before extracting a file name."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Locate text", "StringUtils", "indexOf", "lastIndexOf", "countMatches", "Delimiters and search direction", "contains", "containsIgnoreCase"]
---

## Run the example {#example}

Save as `src/main/java/TextFindGuide.java`.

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

## Output {#result}

```text
1
3
2
c
```

## Delimiters and search direction {#find-delimiters}

Check delimiters as characters and path components as substrings. The second slash from the right marks the start of the parent name.

Save as `src/main/java/FindDelimiters.java`.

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

## Method reference {#api}

### Direction and occurrence {#api-direction-and-occurrence}

Index positions start at zero. For ordinalIndexOf the first occurrence is one. Check negative results before slicing.

<details>
<summary>StringUtils · 22 signatures</summary>

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Test prefixes and suffixes](prefixes.md)
- [Strings](index.md)
