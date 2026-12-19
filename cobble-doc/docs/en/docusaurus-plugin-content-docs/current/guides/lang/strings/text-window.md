---
slug: /guides/text-window
sidebar_position: 18
title: "Slice text by position · StringUtils"
sidebar_label: "Slice text by position"
description: "For fixed-width values, mid takes an offset and length while substring takes start and end indices. Use right to keep a suffix of known length."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Slice text by position", "StringUtils", "left", "mid", "substring", "right"]
---

## Run the example {#example}

Save as `src/main/java/TextWindowGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class TextWindowGuide {
    public static void main(String[] args) throws Exception {
        String code = "CN202608";
        System.out.println(StringUtils.left(code, 2));
        System.out.println(StringUtils.mid(code, 2, 4));
        System.out.println(StringUtils.substring(code, 2, 6));
        System.out.println(StringUtils.right(code, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextWindowGuide
```

## Output {#result}

```text
CN
2026
2026
08
```

## Method reference {#api}

### Indices and lengths {#api-indices-and-lengths}

left and right take lengths. mid uses start and length. substring excludes the end index. Check negative positions against the selected method.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.left(String, int)` | `str, len` | `String` |
| `StringUtils.mid(String, int, int)` | `str, pos, len` | `String` |
| `StringUtils.right(String, int)` | `str, len` | `String` |
| `StringUtils.substring(String, int)` | `str, start` | `String` |
| `StringUtils.substring(String, int, int)` | `str, start, end` | `String` |

## Related guides {#related}

- [Extract delimited text](substring.md)
- [Strings](index.md)
