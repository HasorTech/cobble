---
slug: /guides/convert-list
sidebar_position: 2
title: "Convert delimited lists · ArrayConverter"
sidebar_label: "Convert delimited lists"
description: "Convert a port list into an int array with ArrayConverter. Set the component converter and delimiter on a local instance to leave shared conversion rules unchanged."
keywords: ["Cobble", "Java 17", "cobble-lang", "Type conversion", "Convert delimited lists", "ArrayConverter", "IntegerConverter", "setDelimiter", "toString", "Converting arrays back to text", "setAllowedChars", "convert"]
---

## Run the example {#example}

Save as `src/main/java/ConvertListGuide.java`.

```java
import net.hasor.cobble.convert.convert.ArrayConverter;
import net.hasor.cobble.convert.convert.IntegerConverter;

public class ConvertListGuide {
    public static void main(String[] args) throws Exception {
        var converter = new ArrayConverter(int[].class, new IntegerConverter());
        converter.setDelimiter(';');
        int[] ports = (int[]) converter.convert(int[].class, "80;443");
        System.out.println(java.util.Arrays.toString(ports));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ConvertListGuide
```

## Output {#result}

```text
[80, 443]
```

## Converting arrays back to text {#array-format}

Allow a minus sign when parsing. Convert the array back to a string using either its first item or all items.

Save as `src/main/java/ArrayFormat.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.convert.convert.ArrayConverter;
import net.hasor.cobble.convert.convert.IntegerConverter;

public class ArrayFormat {
    public static void main(String[] args) throws Exception {
        var a = new ArrayConverter(int[].class, new IntegerConverter());
        a.setAllowedChars(new char[]{'-'});
        int[] values = (int[]) a.convert(int[].class, "-1,2");
        a.setOnlyFirstToString(true);
        System.out.println(a.convert(String.class, values));
        a.setOnlyFirstToString(false);
        System.out.println(Arrays.asList(a.convert(String.class, values), !a.toString().isEmpty()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArrayFormat
```

```text
-1
[-1,2, true]
```

## Method reference {#api}

### Array conversion settings {#api-array-conversion-settings}

Keep characters that belong to individual values when configuring tokenization. setOnlyFirstToString controls whether conversion to text uses only the first item.

`net.hasor.cobble.convert.convert.ArrayConverter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ArrayConverter.setAllowedChars(char[])` | `allowedChars` | `void` |
| `ArrayConverter.setDelimiter(char)` | `delimiter` | `void` |
| `ArrayConverter.setOnlyFirstToString(boolean)` | `onlyFirstToString` | `void` |
| `ArrayConverter.toString()` | — | `String` |

## Related guides {#related}

- [Convert request parameters](type-conversion.md)
- [Type conversion](index.md)
