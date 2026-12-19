---
slug: /guides/strings
sidebar_position: 1
title: "Check for blank strings · StringUtils"
sidebar_label: "Check for blank strings"
description: "Cobble StringUtils · A space still counts toward length in isEmpty. Use isBlank for required fields to reject null, empty input and whitespace."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Check for blank strings", "cobble-lang", "StringUtils", "isEmpty", "isBlank", "Missing labels", "getOrDefault", "quote"]
---

## Run the example {#example}

Save the class as `src/main/java/StringsDemo.java`.

```java
import net.hasor.cobble.StringUtils;

public class StringsDemo {
    public static void main(String[] args) throws Exception {
        String s = " \t";
        System.out.println(StringUtils.isEmpty(s));
        System.out.println(StringUtils.isBlank(s));
        System.out.println(StringUtils.isBlank(null));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StringsDemo
```

## Reading the result {#result}

```text
false
true
true
```

Use isBlank for required fields to reject null, empty input and whitespace.

## Missing labels {#missing-label}

Supply a fallback for a missing label before measuring and quoting it. Check the length of a null reference separately.

Save as `src/main/java/MissingLabel.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class MissingLabel {
    public static void main(String[] args) throws Exception {
        String label = StringUtils.getOrDefault(null, "draft");
        System.out.println(Arrays.asList(
                StringUtils.quote(label), StringUtils.length(label), StringUtils.length(null),
                StringUtils.toString(42)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MissingLabel
```

```text
["draft", 5, 0, 42]
```

## Method reference {#api}

### Whitespace and length {#api-whitespace-and-length}

An empty string has zero length. Require nonblank input for mandatory fields. isWhitespace tests character content and differs from a blank check that includes null.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.isBlank(CharSequence)` | `str` | `boolean` |
| `StringUtils.isEmpty(CharSequence)` | `str` | `boolean` |
| `StringUtils.isNotBlank(CharSequence)` | `str` | `boolean` |
| `StringUtils.isNotEmpty(CharSequence)` | `str` | `boolean` |
| `StringUtils.isWhitespace(String)` | `str` | `boolean` |
| `StringUtils.length(String)` | `str` | `int` |

## Related guides {#related}

- [Classify characters](chars.md)
- [Normalize whitespace](trim.md)
- [Convert naming styles](case.md)
