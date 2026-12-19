---
slug: /guides/letter-case
sidebar_position: 11
title: "Change letter case · StringUtils"
sidebar_label: "Change letter case"
description: "Capitalize only the first character of a label with capitalize. Use swapCase to invert letter case throughout a string, including acronyms."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Change letter case", "StringUtils", "capitalize", "uncapitalize", "swapCase", "Initial and whole-string case", "firstCharToUpperCase", "firstCharToLowerCase"]
---

## Run the example {#example}

Save as `src/main/java/LetterCaseGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class LetterCaseGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.capitalize("userID"));
        System.out.println(StringUtils.uncapitalize("UserID"));
        System.out.println(StringUtils.swapCase("userID"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LetterCaseGuide
```

## Output {#result}

```text
UserID
userID
USERid
```

## Initial and whole-string case {#case-forms}

Compare changing a property's initial with folding the whole name. A mixed name fails both uniform-case checks.

Save as `src/main/java/CaseForms.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class CaseForms {
    public static void main(String[] args) throws Exception {
        String name = "userName";
        System.out.println(Arrays.asList(
                StringUtils.firstCharToUpperCase(name), StringUtils.firstCharToLowerCase("UserName")));
        System.out.println(Arrays.asList(StringUtils.lowerCase(name), StringUtils.upperCase(name)));
        System.out.println(Arrays.asList(
                StringUtils.isAllLowerCase(name), StringUtils.isAllUpperCase(name)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CaseForms
```

```text
[UserName, userName]
[username, USERNAME]
[false, false]
```

## Method reference {#api}

### Scope of case conversion {#api-scope-of-case-conversion}

Changing the first character preserves the tail. For locale-sensitive whole-string casing, use the overload accepting a Locale.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.capitalize(String)` | `str` | `String` |
| `StringUtils.firstCharToLowerCase(String)` | `value` | `String` |
| `StringUtils.firstCharToUpperCase(String)` | `value` | `String` |
| `StringUtils.lowerCase(String)` | `str` | `String` |
| `StringUtils.lowerCase(String, Locale)` | `str, locale` | `String` |
| `StringUtils.swapCase(String)` | `str` | `String` |
| `StringUtils.uncapitalize(String)` | `str` | `String` |
| `StringUtils.upperCase(String)` | `str` | `String` |
| `StringUtils.upperCase(String, Locale)` | `str, locale` | `String` |

## Related guides {#related}

- [Convert naming styles](case.md)
- [Strings](index.md)
