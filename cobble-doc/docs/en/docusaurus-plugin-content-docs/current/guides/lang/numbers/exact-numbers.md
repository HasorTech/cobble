---
slug: /guides/exact-numbers
sidebar_position: 4
title: "Parse exact numbers · NumberUtils"
sidebar_label: "Parse exact numbers"
description: "Parse decimal amounts and large integers directly from text without a double conversion. Interpret a signed long bit pattern as an unsigned value with createUnsignedLong."
keywords: ["Cobble", "Java 17", "cobble-lang", "Numbers", "Parse exact numbers", "NumberUtils", "createBigDecimal", "createBigInteger", "createUnsignedLong"]
---

## Run the example {#example}

Save as `src/main/java/ExactNumbersGuide.java`.

```java
import net.hasor.cobble.NumberUtils;

public class ExactNumbersGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.createBigDecimal("19.90").toPlainString());
        System.out.println(NumberUtils.createBigInteger("9223372036854775808"));
        System.out.println(NumberUtils.createUnsignedLong(-1L));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ExactNumbersGuide
```

## Output {#result}

```text
19.90
9223372036854775808
18446744073709551615
```

## Method reference {#api}

### Large and unsigned values {#api-large-and-unsigned-values}

BigInteger represents arbitrary-precision integers and BigDecimal preserves decimals. createUnsignedLong interprets a negative long by its unsigned bit pattern.

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.createBigDecimal(String)` | `val` | `BigDecimal` |
| `NumberUtils.createBigInteger(String)` | `val` | `BigInteger` |
| `NumberUtils.createUnsignedLong(long)` | `value` | `BigInteger` |

## Related guides {#related}

- [Parse numbers](numparse.md)
- [Numbers](index.md)
