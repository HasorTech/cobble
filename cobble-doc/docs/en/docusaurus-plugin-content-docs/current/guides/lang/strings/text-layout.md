---
slug: /guides/text-layout
sidebar_position: 12
title: "Pad and abbreviate text · StringUtils"
sidebar_label: "Pad and abbreviate text"
description: "Use StringUtils to pad identifiers, center short labels and abbreviate long values in a fixed-width plain text report."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Pad and abbreviate text", "cobble-lang", "StringUtils", "leftPad"]
---

## Run the example {#example}

Save as `src/main/java/TextLayoutExample.java`.

```java
import net.hasor.cobble.StringUtils;

public class TextLayoutExample {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.leftPad("42", 5, '0'));
        System.out.println(StringUtils.rightPad("ID", 4, '-'));
        System.out.println(StringUtils.center("OK", 6, '-'));
        System.out.println(StringUtils.abbreviate("processing", 7));
        System.out.println(StringUtils.abbreviateMiddle("orders.csv", "...", 9));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextLayoutExample
```

## Result {#result}

```text
00042
ID--
--OK--
proc...
ord...csv
```

Padding only extends short strings. The three dots count toward the abbreviation limit. Java string length may differ from the display width of a terminal cell.

## Method reference {#api}

### Width selection {#api-width-selection}

Choose left or right padding or distribute it with center. abbreviateMiddle can retain a file extension. abbreviate favors the beginning.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.abbreviate(String, int)` | `str, maxWidth` | `String` |
| `StringUtils.abbreviate(String, int, int)` | `str, offset, maxWidth` | `String` |
| `StringUtils.abbreviateMiddle(String, String, int)` | `str, middle, length` | `String` |
| `StringUtils.center(String, int)` | `str, size` | `String` |
| `StringUtils.center(String, int, String)` | `str, size, padStr` | `String` |
| `StringUtils.center(String, int, char)` | `str, size, padChar` | `String` |
| `StringUtils.leftPad(String, int)` | `str, size` | `String` |
| `StringUtils.leftPad(String, int, String)` | `str, size, padStr` | `String` |
| `StringUtils.leftPad(String, int, char)` | `str, size, padChar` | `String` |
| `StringUtils.rightPad(String, int)` | `str, size` | `String` |
| `StringUtils.rightPad(String, int, String)` | `str, size, padStr` | `String` |
| `StringUtils.rightPad(String, int, char)` | `str, size, padChar` | `String` |

## Related guides {#related}

- [Convert naming styles](case.md)
- [Normalize whitespace](trim.md)
