---
slug: /guides/text-reverse
sidebar_position: 13
title: "Reverse and repeat · StringUtils"
sidebar_label: "Reverse and repeat"
description: "Use reverseDelimited to reverse domain components while preserving each name. Compare character reversal and repeating a separator for a fixed-width line."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Reverse and repeat", "StringUtils", "reverseDelimited", "reverse", "repeat"]
---

## Run the example {#example}

Save as `src/main/java/TextReverseGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class TextReverseGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.reverseDelimited("app.example.org", '.'));
        System.out.println(StringUtils.reverse("abc"));
        System.out.println(StringUtils.repeat("-", 4));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextReverseGuide
```

## Output {#result}

```text
org.example.app
cba
----
```

## Method reference {#api}

### Reversal unit {#api-reversal-unit}

reverse operates on the whole string while reverseDelimited reorders components. The separator overload of repeat inserts separators only between copies.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.repeat(String, int)` | `str, repeat` | `String` |
| `StringUtils.repeat(char, int)` | `character, repeat` | `String` |
| `StringUtils.repeat(String, String, int)` | `str, separator, repeat` | `String` |
| `StringUtils.reverse(String)` | `str` | `String` |
| `StringUtils.reverseDelimited(String, char)` | `str, separatorChar` | `String` |

## Related guides {#related}

- [Pad and abbreviate text](text-layout.md)
- [Strings](index.md)
