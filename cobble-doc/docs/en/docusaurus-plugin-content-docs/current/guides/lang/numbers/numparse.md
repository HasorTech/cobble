---
slug: /guides/numparse
sidebar_position: 3
title: "Parse numbers · NumberUtils"
sidebar_label: "Parse numbers"
description: "Cobble NumberUtils · createNumber selects a numeric type from the format and range. A value beyond the integer limit cannot safely be cast to Integer."
keywords: ["Cobble", "Java 17", "Basic utilities", "Numbers", "Parse numbers", "cobble-lang", "NumberUtils", "createNumber", "Target types", "createInteger", "createLong"]
---

## Run the example {#example}

Save the class as `src/main/java/NumparseDemo.java`.

```java
import java.util.List;
import net.hasor.cobble.NumberUtils;

public class NumparseDemo {
    public static void main(String[] args) throws Exception {
        for (String s : List.of("42", "2147483648", "1.5")) {
            Number n = NumberUtils.createNumber(s);
            System.out.println(n.getClass().getSimpleName());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumparseDemo
```

## Reading the result {#result}

```text
Integer
Long
Float
```

A value beyond the integer limit cannot safely be cast to Integer.

## Target types {#parse-columns}

Create the wrapper required by each column. Compare the default and explicit fallbacks for a malformed count.

Save as `src/main/java/ParseColumns.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.NumberUtils;

public class ParseColumns {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                NumberUtils.createInteger("17"), NumberUtils.createLong("2147483648")));
        System.out.println(Arrays.asList(NumberUtils.createFloat("1.5"), NumberUtils.createDouble("1e3")));
        System.out.println(Arrays.asList(NumberUtils.stringToInt("x"), NumberUtils.stringToInt("x", -1)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ParseColumns
```

```text
[17, 2147483648]
[1.5, 1000.0]
[0, -1]
```

## Method reference {#api}

### Explicit and inferred types {#api-explicit-and-inferred-types}

Use a specific factory for a fixed type and check its range. Keep Number for inference. Use the fallback overload of stringToInt when an invalid integer has a defined default.

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.createDouble(String)` | `val` | `Double` |
| `NumberUtils.createFloat(String)` | `val` | `Float` |
| `NumberUtils.createInteger(String)` | `val` | `Integer` |
| `NumberUtils.createLong(String)` | `val` | `Long` |
| `NumberUtils.createNumber(String)` | `val` | `Number` |
| `NumberUtils.stringToInt(String)` | `str` | `int` |
| `NumberUtils.stringToInt(String, int)` | `str, defaultValue` | `int` |

## Related guides {#related}

- [Validate numeric text](numcheck.md)
- [Mix numeric types](math.md)
- [Round numbers](round.md)
