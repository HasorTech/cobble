---
slug: /guides/chars
sidebar_position: 4
title: "Classify characters · CharUtils"
sidebar_label: "Classify characters"
description: "Use isAsciiNumeric for a wire format that accepts ASCII digits only. Full-width digits fail that test. A space is printable while a newline is a control character."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Classify characters", "cobble-lang", "CharUtils", "isAsciiNumeric", "isAsciiControl", "isAsciiPrintable", "Character classes and digits", "toChar", "isCharType"]
---

## Run the example {#example}

Save the class as `src/main/java/CharsDemo.java`.

```java
import net.hasor.cobble.CharUtils;

public class CharsDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(CharUtils.isAsciiNumeric('7'));
        System.out.println(CharUtils.isAsciiNumeric('７'));
        System.out.println(CharUtils.isAsciiControl('\n'));
        System.out.println(CharUtils.isAsciiPrintable(' '));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CharsDemo
```

## Reading the result {#result}

```text
true
false
true
true
```

Full-width digits fail that test. A space is printable while a newline is a control character.

## Character classes and digits {#character-kinds}

A digit's value differs from its character code. Classify the character before reading its value or escaping it.

Save as `src/main/java/CharacterKinds.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.CharUtils;

public class CharacterKinds {
    public static void main(String[] args) throws Exception {
        char c = CharUtils.toChar("7");
        System.out.println(Arrays.asList(
                CharUtils.isCharType(char.class), CharUtils.toCharacterObject("7"),
                CharUtils.toIntValue(c)));
        System.out.println(Arrays.asList(CharUtils.toString(c), CharUtils.unicodeEscaped(c)));
        for (char x : new char[]{'a', 'Z', c, 'é'}) {
            System.out.println(Arrays.asList(
                    x, CharUtils.isAscii(x), CharUtils.isAsciiAlpha(x), CharUtils.isAsciiAlphanumeric(x)));
            System.out.println(Arrays.asList(
                    CharUtils.isAsciiAlphaLower(x), CharUtils.isAsciiAlphaUpper(x)));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CharacterKinds
```

```text
[true, 7, 7]
[7, \u0037]
[a, true, true, true]
[true, false]
[Z, true, true, true]
[false, true]
[7, true, false, true]
[false, false]
[é, false, false, false]
[false, false]
```

## Method reference {#api}

### Characters and values {#api-characters-and-values}

ASCII tests use fixed ranges. Convert a digit with toIntValue and render an escape with unicodeEscaped. Use default overloads for absent boxed characters.

<details>
<summary>CharUtils · 23 signatures</summary>

`net.hasor.cobble.CharUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CharUtils.isAscii(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiAlpha(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiAlphaLower(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiAlphanumeric(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiAlphaUpper(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiControl(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiNumeric(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiPrintable(char)` | `ch` | `boolean` |
| `CharUtils.isCharType(Class<?>)` | `targetType` | `boolean` |
| `CharUtils.toChar(Character)` | `ch` | `char` |
| `CharUtils.toChar(String)` | `str` | `char` |
| `CharUtils.toChar(Character, char)` | `ch, defaultValue` | `char` |
| `CharUtils.toChar(String, char)` | `str, defaultValue` | `char` |
| `CharUtils.toCharacterObject(String)` | `str` | `Character` |
| `CharUtils.toCharacterObject(char)` | `ch` | `Character` |
| `CharUtils.toIntValue(Character)` | `ch` | `int` |
| `CharUtils.toIntValue(char)` | `ch` | `int` |
| `CharUtils.toIntValue(Character, int)` | `ch, defaultValue` | `int` |
| `CharUtils.toIntValue(char, int)` | `ch, defaultValue` | `int` |
| `CharUtils.toString(Character)` | `ch` | `String` |
| `CharUtils.toString(char)` | `ch` | `String` |
| `CharUtils.unicodeEscaped(Character)` | `ch` | `String` |
| `CharUtils.unicodeEscaped(char)` | `ch` | `String` |

</details>

## Related guides {#related}

- [Check for blank strings](strings.md)
- [Normalize whitespace](trim.md)
- [Convert naming styles](case.md)
