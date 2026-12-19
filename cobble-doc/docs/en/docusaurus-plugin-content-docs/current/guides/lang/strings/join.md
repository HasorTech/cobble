---
slug: /guides/join
sidebar_position: 19
title: "Join strings · StringUtils"
sidebar_label: "Join strings"
description: "Cobble StringUtils · join keeps a slot for each null tag. Remove null references with clearNull for a compact list. Empty strings still occupy slots."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Join strings", "cobble-lang", "ArrayUtils", "StringUtils", "join", "clearNull"]
---

## Run the example {#example}

Save the class as `src/main/java/JoinDemo.java`.

```java
import net.hasor.cobble.ArrayUtils;
import net.hasor.cobble.StringUtils;

public class JoinDemo {
    public static void main(String[] args) throws Exception {
        String[] tags = {"new", null, "paid"};
        System.out.println(StringUtils.join(tags, ","));
        System.out.println(StringUtils.join(ArrayUtils.clearNull(tags), ","));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=JoinDemo
```

## Reading the result {#result}

```text
new,,paid
new,paid
```

Remove null references with clearNull for a compact list. Empty strings still occupy slots.

## Method reference {#api}

### Join ranges {#api-join-ranges}

Array overloads support an exclusive end. Iterable and Iterator forms consume the sequence. A null element leaves an empty field between separators.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.join(Object[])` | `array` | `String` |
| `StringUtils.join(Iterable<?>, String)` | `iterable, separator` | `String` |
| `StringUtils.join(Iterable<?>, char)` | `iterable, separator` | `String` |
| `StringUtils.join(Iterator<?>, String)` | `iterator, separator` | `String` |
| `StringUtils.join(Iterator<?>, char)` | `iterator, separator` | `String` |
| `StringUtils.join(Object[], String)` | `array, separator` | `String` |
| `StringUtils.join(Object[], char)` | `array, separator` | `String` |
| `StringUtils.join(Object[], String, int, int)` | `array, separator, startIndex, endIndex` | `String` |
| `StringUtils.join(Object[], char, int, int)` | `array, separator, startIndex, endIndex` | `String` |

## Related guides {#related}

- [Expand placeholders](tokens.md)
- [Check for blank strings](strings.md)
- [Classify characters](chars.md)
