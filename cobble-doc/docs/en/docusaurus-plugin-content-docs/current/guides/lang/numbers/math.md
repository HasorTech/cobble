---
slug: /guides/math
sidebar_position: 5
title: "Mix numeric types · NumberUtils"
sidebar_label: "Mix numeric types"
description: "Cobble NumberUtils · Keep the result of add as a Number when mixing integral and fractional values. Check its type before multiplying to avoid truncating the fraction."
keywords: ["Cobble", "Java 17", "Basic utilities", "Numbers", "Mix numeric types", "cobble-lang", "NumberUtils", "add", "multiply", "gt", "maximum", "Mixed comparisons and bounds", "subtract", "negate"]
---

## Run the example {#example}

Save the class as `src/main/java/MathDemo.java`.

```java
import net.hasor.cobble.NumberUtils;

public class MathDemo {
    public static void main(String[] args) throws Exception {
        Number sum = NumberUtils.add(3, 0.5D);
        System.out.println(sum);
        System.out.println(sum.getClass().getSimpleName());
        System.out.println(NumberUtils.multiply(sum, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MathDemo
```

## Reading the result {#result}

```text
3.5
Double
7.0
```

Check its type before multiplying to avoid truncating the fraction.

## Comparisons and extrema {#compare}

Use gt to compare numeric values of different types and maximum to select the largest of three integers.

Save as `src/main/java/MathCompareExample.java`.

```java
import net.hasor.cobble.NumberUtils;

public class MathCompareExample {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.gt(3.5, 3));
        System.out.println(NumberUtils.maximum(8, 15, 12));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MathCompareExample
```

```text
true
15
```

The decimal exceeds the integer, and 15 is the largest candidate.

## Mixed comparisons and bounds {#bounds-check}

Clamp remaining inventory to the allowed interval. Compare the sign of a floating point comparison with equality across wrapper types.

Save as `src/main/java/BoundsCheck.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.NumberUtils;

public class BoundsCheck {
    public static void main(String[] args) throws Exception {
        Number stock = NumberUtils.subtract(4L, 6);
        System.out.println(Arrays.asList(
                stock, NumberUtils.negate(stock), NumberUtils.between(stock.intValue(), 0, 10)));
        System.out.println(Arrays.asList(NumberUtils.minimum(4, 6, 10), NumberUtils.compare(4f, 6f)));
        System.out.println(Arrays.asList(
                NumberUtils.eq(4, 4L), NumberUtils.lt(stock, 0), NumberUtils.lteq(stock, -2),
                NumberUtils.gteq(stock, 0)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BoundsCheck
```

```text
[-2, 2, 0]
[4, -1]
[true, true, true, false]
```

## Method reference {#api}

### Arithmetic {#api-arithmetic}

Mixed inputs can change the result type. Keep Number until the final conversion to avoid losing fractions prematurely.

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.add(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.multiply(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.negate(Number)` | `obj` | `Number` |
| `NumberUtils.subtract(Number, Number)` | `obj1, obj2` | `Number` |

### Comparison and bounds {#api-comparison-and-bounds}

Predicates such as gt return booleans. minimum and maximum compare three values. between clamps to bounds and returns the input unchanged for reversed bounds.

<details>
<summary>NumberUtils · 15 signatures</summary>

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.between(double, double, double)` | `value, min, max` | `double` |
| `NumberUtils.between(float, float, float)` | `value, min, max` | `float` |
| `NumberUtils.between(int, int, int)` | `value, min, max` | `int` |
| `NumberUtils.between(long, long, long)` | `value, min, max` | `long` |
| `NumberUtils.compare(double, double)` | `lhs, rhs` | `int` |
| `NumberUtils.compare(float, float)` | `lhs, rhs` | `int` |
| `NumberUtils.eq(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.gt(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.gteq(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.lt(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.lteq(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.maximum(int, int, int)` | `a, b, c` | `int` |
| `NumberUtils.maximum(long, long, long)` | `a, b, c` | `long` |
| `NumberUtils.minimum(int, int, int)` | `a, b, c` | `int` |
| `NumberUtils.minimum(long, long, long)` | `a, b, c` | `long` |

</details>

## Related guides {#related}

- [Round numbers](round.md)
- [Check range overlap](range-tuple.md)
- [Validate numeric text](numcheck.md)
