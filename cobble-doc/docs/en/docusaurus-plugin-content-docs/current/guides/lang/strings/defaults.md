---
slug: /guides/defaults
sidebar_position: 2
title: "Choose fallback text · StringUtils"
sidebar_label: "Choose fallback text"
description: "Choose a fallback for null, empty or blank input. Use defaultIfBlank for required labels and defaultIfEmpty when spaces carry meaning."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Choose fallback text", "StringUtils", "defaultString", "defaultIfEmpty", "defaultIfBlank", "Input constraints", "ObjectUtils", "checkNotNull", "doConvert"]
---

## Run the example {#example}

Save as `src/main/java/DefaultsGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class DefaultsGuide {
    public static void main(String[] args) throws Exception {
        String s = "  ";
        System.out.println(StringUtils.defaultString(null, "guest"));
        System.out.println(StringUtils.defaultIfEmpty(s, "guest").length());
        System.out.println(StringUtils.defaultIfBlank(s, "guest"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DefaultsGuide
```

## Output {#result}

```text
guest
2
guest
```

## Input constraints {#valid-quantity}

Check required input before converting and validating a quantity. Zero satisfies the nonnegative check.

Save as `src/main/java/ValidQuantity.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ObjectUtils;

public class ValidQuantity {
    public static void main(String[] args) throws Exception {
        String raw = ObjectUtils.checkNotNull("5", "quantity");
        int n = ObjectUtils.doConvert(raw, Integer::valueOf);
        System.out.println(Arrays.asList(
                ObjectUtils.checkInRange(n, 1, 10, "quantity"), ObjectUtils.checkPositiveOrZero(0,
                "stock")));
        System.out.println(Arrays.asList(
                ObjectUtils.assertTrue(n > 0), ObjectUtils.min(n, 3), ObjectUtils.max(n, 3)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ValidQuantity
```

```text
[5, 0]
[true, 3, 5]
```

## Method reference {#api}

### Fallback conditions {#api-fallback-conditions}

defaultString handles null. defaultIfEmpty includes empty strings. defaultIfBlank and getOrDefault also cover whitespace.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.defaultIfBlank(String, String)` | `str, defaultStr` | `String` |
| `StringUtils.defaultIfEmpty(String, String)` | `str, defaultStr` | `String` |
| `StringUtils.defaultString(String)` | `str` | `String` |
| `StringUtils.defaultString(String, String)` | `str, defaultStr` | `String` |
| `StringUtils.getOrDefault(String, String)` | `value, defaultValue` | `String` |

## Related guides {#related}

- [Check for blank strings](strings.md)
- [Strings](index.md)
