---
slug: /guides/text-remove
sidebar_position: 23
title: "Remove and overlay text · StringUtils"
sidebar_label: "Remove and overlay text"
description: "Use removeStart to remove a prefix without changing later occurrences. Use overlay when the start and end of a field are already known."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Remove and overlay text", "StringUtils", "removeStart", "removeEndIgnoreCase", "overlay", "Removing a character", "remove", "deleteWhitespace"]
---

## Run the example {#example}

Save as `src/main/java/TextRemoveGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class TextRemoveGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.removeStart("id:id:7", "id:"));
        System.out.println(StringUtils.removeEndIgnoreCase("DATA.CSV", ".csv"));
        System.out.println(StringUtils.overlay("12345678", "****", 2, 6));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextRemoveGuide
```

## Output {#result}

```text
id:7
DATA
12****78
```

## Removing a character {#compact-label}

Removing hyphens keeps spaces. Removing whitespace keeps hyphens.

Save as `src/main/java/CompactLabel.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class CompactLabel {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                StringUtils.remove("a - b", '-'), StringUtils.deleteWhitespace("a - b")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CompactLabel
```

```text
[a  b, a-b]
```

## Method reference {#api}

### Removal boundaries {#api-removal-boundaries}

remove deletes matches. Start and End restrict removal to a boundary. IgnoreCase ignores case. overlay replaces an index range excluding its end.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.overlay(String, String, int, int)` | `str, overlay, start, end` | `String` |
| `StringUtils.remove(String, String)` | `str, remove` | `String` |
| `StringUtils.remove(String, char)` | `str, remove` | `String` |
| `StringUtils.removeEnd(String, String)` | `str, remove` | `String` |
| `StringUtils.removeEndIgnoreCase(String, String)` | `str, remove` | `String` |
| `StringUtils.removeStart(String, String)` | `str, remove` | `String` |
| `StringUtils.removeStartIgnoreCase(String, String)` | `str, remove` | `String` |

## Related guides {#related}

- [Replace multiple patterns](replace.md)
- [Strings](index.md)
