---
slug: /guides/quotient
sidebar_position: 6
title: "Division and remainder · NumberUtils"
sidebar_label: "Division and remainder"
description: "For ten items in batches of three, use the integer quotient for full batches and the remainder for leftovers. With integer arguments divide still truncates. Supply a decimal operand before specifying precision and rounding."
keywords: ["Cobble", "Java 17", "cobble-lang", "Numbers", "Division and remainder", "NumberUtils", "aliquot", "mod", "divide"]
---

## Run the example {#example}

Save as `src/main/java/QuotientGuide.java`.

```java
import net.hasor.cobble.NumberUtils;

public class QuotientGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.aliquot(10, 3));
        System.out.println(NumberUtils.mod(10, 3));
        System.out.println(NumberUtils.divide(10, 3, 2, java.math.RoundingMode.HALF_UP));
        System.out.println(NumberUtils.divide(new java.math.BigDecimal("10"), 3, 2, java.math.RoundingMode.HALF_UP));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=QuotientGuide
```

## Output {#result}

```text
3
1
3
3.33
```

## Method reference {#api}

### Quotient and remainder {#api-quotient-and-remainder}

aliquot gives an integral quotient and mod a remainder. divide uses integer division for integral inputs. Only decimal division uses precision and rounding. Check for zero divisors.

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.aliquot(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.divide(Number, Number, int, RoundingMode)` | `obj1, obj2, precision, roundingEnum` | `Number` |
| `NumberUtils.mod(Number, Number)` | `obj1, obj2` | `Number` |

## Related guides {#related}

- [Mix numeric types](math.md)
- [Numbers](index.md)
