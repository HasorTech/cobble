---
slug: /guides/numcheck
sidebar_position: 1
title: "Validate numeric text · NumberUtils"
sidebar_label: "Validate numeric text"
description: "Cobble NumberUtils · Distinguish digit-only identifiers from signed amounts. Each row shows the input followed by isDigits and isNumber."
keywords: ["Cobble", "Java 17", "Basic utilities", "Numbers", "Validate numeric text", "cobble-lang", "NumberUtils", "isDigits", "isNumber"]
---

## Run the example {#example}

Save the class as `src/main/java/NumcheckDemo.java`.

```java
import java.util.List;
import net.hasor.cobble.NumberUtils;

public class NumcheckDemo {
    public static void main(String[] args) throws Exception {
        for (String s : List.of("12", "-12", "1.5")) {
            System.out.println(s + " " + NumberUtils.isDigits(s) + " " + NumberUtils.isNumber(s));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumcheckDemo
```

## Reading the result {#result}

```text
12 true true
-12 false true
1.5 false true
```

Each row shows the input followed by isDigits and isNumber.

## Method reference {#api}

### Numeric syntax {#api-numeric-syntax}

Identifiers often require digits only. Amounts may include a sign and decimal point. isNumber accepts a wider syntax, so validate domain rules separately.

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.isDigits(String)` | `str` | `boolean` |
| `NumberUtils.isNumber(Object)` | `object` | `boolean` |
| `NumberUtils.isNumber(String)` | `str` | `boolean` |

## Related guides {#related}

- [Parse numbers](numparse.md)
- [Mix numeric types](math.md)
- [Round numbers](round.md)
