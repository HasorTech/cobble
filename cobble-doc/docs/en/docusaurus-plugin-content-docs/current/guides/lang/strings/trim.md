---
slug: /guides/trim
sidebar_position: 8
title: "Normalize whitespace · StringUtils"
sidebar_label: "Normalize whitespace"
description: "Cobble StringUtils · Use strip to remove surrounding em spaces from pasted text. Choose normalizeSpace if runs of internal whitespace should collapse too."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Normalize whitespace", "cobble-lang", "StringUtils", "trim", "strip", "normalizeSpace", "Edges and empty results", "trimBlankStart", "trimBlankEnd"]
---

## Run the example {#example}

Save the class as `src/main/java/TrimDemo.java`.

```java
import net.hasor.cobble.StringUtils;

public class TrimDemo {
    public static void main(String[] args) throws Exception {
        String s = "\u2003red   fox\u2003";
        System.out.println("[" + StringUtils.trim(s) + "]");
        System.out.println("[" + StringUtils.strip(s) + "]");
        System.out.println(StringUtils.normalizeSpace(s));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TrimDemo
```

## Reading the result {#result}

```text
[ red   fox ]
[red   fox]
red fox
```

Choose normalizeSpace if runs of internal whitespace should collapse too.

## Edges and empty results {#trim-edges}

Trim a chosen character at one edge. Brackets show remaining spaces. Compare empty strings and null results for absent input.

Save as `src/main/java/TrimEdges.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class TrimEdges {
    public static void main(String[] args) throws Exception {
        String s = " a ";
        System.out.println("[" + StringUtils.trimBlankStart(s) + "][" + StringUtils.trimBlankEnd(s) + "][" + StringUtils.trimBlank(s) + "]");
        System.out.println(Arrays.asList(
                StringUtils.trimStart("--a--", '-'), StringUtils.trimEnd("--a--", '-')));
        System.out.println(Arrays.asList(
                StringUtils.stripStart("xyaxy", "xy"), StringUtils.stripEnd("xyaxy", "xy")));
        System.out.println(Arrays.toString(StringUtils.stripAll(new String[]{" a ", " b "})));
        System.out.println(Arrays.asList(
                StringUtils.trimToEmpty(null).length(), StringUtils.trimToNull(" ") == null));
        System.out.println(Arrays.asList(
                StringUtils.stripToEmpty(null).length(), StringUtils.stripToNull(" ") == null));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TrimEdges
```

```text
[a ][ a][a]
[a--, --a]
[axy, xya]
[a, b]
[0, true]
[0, true]
```

## Method reference {#api}

### Stripping character sets {#api-stripping-character-sets}

Supply a set of characters to strip or choose Start and End for one side. stripAll handles arrays. ToNull and ToEmpty choose how to represent an empty result.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.strip(String)` | `str` | `String` |
| `StringUtils.strip(String, String)` | `str, stripChars` | `String` |
| `StringUtils.stripAll(String[])` | `strs` | `String[]` |
| `StringUtils.stripAll(String[], String)` | `strs, stripChars` | `String[]` |
| `StringUtils.stripEnd(String, String)` | `str, stripChars` | `String` |
| `StringUtils.stripStart(String, String)` | `str, stripChars` | `String` |
| `StringUtils.stripToEmpty(String)` | `str` | `String` |
| `StringUtils.stripToNull(String)` | `str` | `String` |

### Boundary and internal whitespace {#api-boundary-and-internal-whitespace}

trim handles low-valued boundary characters. normalizeSpace also collapses runs while deleteWhitespace removes whitespace. Preserve meaningful field boundaries.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.deleteWhitespace(String)` | `str` | `String` |
| `StringUtils.normalizeSpace(String)` | `str` | `String` |
| `StringUtils.trim(String)` | `str` | `String` |
| `StringUtils.trim(String, char)` | `str, trimChar` | `String` |
| `StringUtils.trimBlank(String)` | `str` | `String` |
| `StringUtils.trimBlankEnd(String)` | `str` | `String` |
| `StringUtils.trimBlankStart(String)` | `str` | `String` |
| `StringUtils.trimEnd(String, char)` | `str, trimChar` | `String` |
| `StringUtils.trimStart(String, char)` | `str, trimChar` | `String` |
| `StringUtils.trimToEmpty(String)` | `str` | `String` |
| `StringUtils.trimToNull(String)` | `str` | `String` |

## Related guides {#related}

- [Convert naming styles](case.md)
- [Check for blank strings](strings.md)
- [Classify characters](chars.md)
