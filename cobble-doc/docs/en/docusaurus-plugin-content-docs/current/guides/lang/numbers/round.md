---
slug: /guides/round
sidebar_position: 7
title: "Round numbers · NumberUtils"
sidebar_label: "Round numbers"
description: "Cobble NumberUtils · At scale zero, roundDown truncates toward zero. roundHalfEven picks the even neighbor on an exact tie, including negative ties."
keywords: ["Cobble", "Java 17", "Basic utilities", "Numbers", "Round numbers", "cobble-lang", "NumberUtils", "roundDown", "roundHalfEven", "Values and display strings", "round", "toPlainString"]
---

## Run the example {#example}

Save the class as `src/main/java/RoundDemo.java`.

```java
import net.hasor.cobble.NumberUtils;

public class RoundDemo {
    public static void main(String[] args) throws Exception {
        for (double n : new double[]{2.5, 3.5, -3.5}) {
            System.out.println(NumberUtils.roundDown(n, 0) + " / " + NumberUtils.roundHalfEven(n, 0));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RoundDemo
```

## Reading the result {#result}

```text
2 / 2
4 / 4
-4 / -4
```

roundHalfEven picks the even neighbor on an exact tie, including negative ties.

## Values and display strings {#rounded-price}

Round a price for arithmetic and format it for display. Compare trailing zeros at scale two.

Save as `src/main/java/RoundedPrice.java`.

```java
import net.hasor.cobble.NumberUtils;

public class RoundedPrice {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.round(3.1, 2).toPlainString());
        System.out.println(NumberUtils.roundStr(3.1, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RoundedPrice
```

```text
3.10
3.10
```

## Method reference {#api}

### Rounding modes {#api-rounding-modes}

roundDown truncates toward zero and roundHalfEven breaks ties toward an even digit. Keep numeric results for arithmetic and choose roundStr for text.

<details>
<summary>NumberUtils · 14 signatures</summary>

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.round(BigDecimal, int)` | `number, scale` | `BigDecimal` |
| `NumberUtils.round(String, int)` | `numberStr, scale` | `BigDecimal` |
| `NumberUtils.round(double, int)` | `v, scale` | `BigDecimal` |
| `NumberUtils.round(BigDecimal, int, RoundingMode)` | `number, scale, roundingMode` | `BigDecimal` |
| `NumberUtils.round(String, int, RoundingMode)` | `numberStr, scale, roundingMode` | `BigDecimal` |
| `NumberUtils.round(double, int, RoundingMode)` | `v, scale, roundingMode` | `BigDecimal` |
| `NumberUtils.roundDown(BigDecimal, int)` | `value, scale` | `BigDecimal` |
| `NumberUtils.roundDown(Number, int)` | `number, scale` | `BigDecimal` |
| `NumberUtils.roundHalfEven(BigDecimal, int)` | `value, scale` | `BigDecimal` |
| `NumberUtils.roundHalfEven(Number, int)` | `number, scale` | `BigDecimal` |
| `NumberUtils.roundStr(String, int)` | `numberStr, scale` | `String` |
| `NumberUtils.roundStr(double, int)` | `v, scale` | `String` |
| `NumberUtils.roundStr(String, int, RoundingMode)` | `numberStr, scale, roundingMode` | `String` |
| `NumberUtils.roundStr(double, int, RoundingMode)` | `v, scale, roundingMode` | `String` |

</details>

## Related guides {#related}

- [Mix numeric types](math.md)
- [Check range overlap](range-tuple.md)
- [Validate numeric text](numcheck.md)
