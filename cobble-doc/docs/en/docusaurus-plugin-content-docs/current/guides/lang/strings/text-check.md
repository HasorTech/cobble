---
slug: /guides/text-check
sidebar_position: 3
title: "Validate character sets · StringUtils"
sidebar_label: "Validate character sets"
description: "A user name has both a length and a character policy. Check letters and digits with isAlphanumeric or specify an allowlist with containsOnly."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Validate character sets", "StringUtils", "isAlphanumeric", "containsOnly", "indexOfAnyBut", "Whitespace and character sets", "isNotEmpty"]
---

## Run the example {#example}

Save as `src/main/java/TextCheckGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class TextCheckGuide {
    public static void main(String[] args) throws Exception {
        String s = "A_7";
        System.out.println(StringUtils.isAlphanumeric(s));
        System.out.println(StringUtils.containsOnly(s, "ABC_0123456789"));
        System.out.println(StringUtils.indexOfAnyBut(s, "ABC0123456789"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextCheckGuide
```

## Output {#result}

```text
false
true
1
```

## Whitespace and character sets {#field-rules}

Check a name, an identifier and whitespace. Space variants allow ordinary spaces. Printable ASCII excludes accented letters.

Save as `src/main/java/FieldRules.java`.

```java
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.StringUtils;

public class FieldRules {
    public static void main(String[] args) throws Exception {
        for (String x : List.of("René", "A B", "1 2", " ")) {
            System.out.println(Arrays.asList(
                    x, StringUtils.isNotEmpty(x), StringUtils.isWhitespace(x),
                    StringUtils.isAsciiPrintable(x)));
            System.out.println(Arrays.asList(
                    StringUtils.isAlpha(x), StringUtils.isAlphaSpace(x),
                    StringUtils.isAlphanumericSpace(x)));
            System.out.println(Arrays.asList(StringUtils.isNumeric(x), StringUtils.isNumericSpace(x)));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FieldRules
```

```text
[René, true, false, false]
[true, true, true]
[false, false]
[A B, true, false, true]
[false, true, true]
[false, false]
[1 2, true, false, true]
[false, false, true]
[false, true]
[ , true, true, true]
[false, true, true]
[false, true]
```

## Method reference {#api}

### Character classes {#api-character-classes}

Choose letters, digits, mixed characters or printable ASCII. Space variants allow spaces without automatically accepting every control character.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.isAllLowerCase(String)` | `str` | `boolean` |
| `StringUtils.isAllUpperCase(String)` | `str` | `boolean` |
| `StringUtils.isAlpha(String)` | `str` | `boolean` |
| `StringUtils.isAlphanumeric(String)` | `str` | `boolean` |
| `StringUtils.isAlphanumericSpace(String)` | `str` | `boolean` |
| `StringUtils.isAlphaSpace(String)` | `str` | `boolean` |
| `StringUtils.isAsciiPrintable(String)` | `str` | `boolean` |
| `StringUtils.isNumeric(String)` | `str` | `boolean` |
| `StringUtils.isNumericSpace(String)` | `str` | `boolean` |

### Allowing and excluding {#api-allowing-and-excluding}

containsOnly requires all characters to be allowed. containsNone excludes a set. indexOfAnyBut locates the first exception.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.containsAny(String, String)` | `str, searchChars` | `boolean` |
| `StringUtils.containsAny(String, char[])` | `str, searchChars` | `boolean` |
| `StringUtils.containsNone(String, String)` | `str, invalidChars` | `boolean` |
| `StringUtils.containsNone(String, char[])` | `str, searchChars` | `boolean` |
| `StringUtils.containsOnly(String, String)` | `str, validChars` | `boolean` |
| `StringUtils.containsOnly(String, char[])` | `str, valid` | `boolean` |
| `StringUtils.indexOfAnyBut(String, String)` | `str, searchChars` | `int` |
| `StringUtils.indexOfAnyBut(String, char[])` | `str, searchChars` | `int` |

## Related guides {#related}

- [Choose fallback text](defaults.md)
- [Strings](index.md)
