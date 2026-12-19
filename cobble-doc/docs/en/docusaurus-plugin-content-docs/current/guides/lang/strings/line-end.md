---
slug: /guides/line-end
sidebar_position: 9
title: "Remove line endings · StringUtils"
sidebar_label: "Remove line endings"
description: "Use chomp to remove one trailing line ending without losing content. Use chop only when an ordinary final character may also be removed."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Remove line endings", "StringUtils", "chomp", "chop"]
---

## Run the example {#example}

Save as `src/main/java/LineEndGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class LineEndGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.chomp("ok\r\n"));
        System.out.println(StringUtils.chomp("ok"));
        System.out.println(StringUtils.chop("ok"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LineEndGuide
```

## Output {#result}

```text
ok
ok
o
```

## Method reference {#api}

### Removing a suffix {#api-removing-a-suffix}

Choose chomp to keep an ordinary last character. chop removes that character and treats a trailing CRLF as one ending.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.chomp(String)` | `str` | `String` |
| `StringUtils.chomp(String, String)` | `str, separator` | `String` |
| `StringUtils.chop(String)` | `str` | `String` |

## Related guides {#related}

- [Normalize whitespace](trim.md)
- [Strings](index.md)
