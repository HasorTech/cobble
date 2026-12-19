---
slug: /guides/random
sidebar_position: 10
title: "Generate random numbers · RandomUtils"
sidebar_label: "Generate random numbers"
description: "Generate integers, bytes and decimals with RandomUtils. Check inclusive bounds, array length and the effect of trailing zeros on decimal scale."
keywords: ["Cobble", "Java 17", "Basic utilities", "Numbers", "Generate random numbers", "cobble-lang", "RandomUtils", "nextInt", "Random sample constraints", "nextBoolean", "nextLong"]
---

## Run the example {#example}

Save the class as `src/main/java/RandomDemo.java`.

```java
import net.hasor.cobble.RandomUtils;

public class RandomDemo {
    public static void main(String[] args) throws Exception {
        int roll = RandomUtils.nextInt(1, 6);
        System.out.println(roll >= 1 && roll <= 6);
        System.out.println(RandomUtils.nextInt(4, 4));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RandomDemo
```

## Reading the result {#result}

```text
true
4
```

Test the range instead of expecting a particular draw. Equal bounds give a deterministic check.

## Random sample constraints {#sample-types}

Check type, length and bounds so that the checks hold across draws. The method `nextDecimal(5, 2)` strips trailing zeros, so check only that the scale is at most two.

Save as `src/main/java/SampleTypes.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.RandomUtils;

public class SampleTypes {
    public static void main(String[] args) throws Exception {
        Boolean enabled = RandomUtils.nextBoolean();
        Long id = RandomUtils.nextLong();
        System.out.println(Arrays.asList(enabled != null, id != null, RandomUtils.nextBytes(8).length));
        System.out.println(Arrays.asList(
                Double.isFinite(RandomUtils.nextDouble()), Float.isFinite(RandomUtils.nextFloat())));
        var n = RandomUtils.nextBigInteger(1, 10);
        System.out.println(n.signum() > 0 && n.intValue() <= 10);
        System.out.println(RandomUtils.nextDecimal(5, 2).scale() <= 2);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SampleTypes
```

```text
[true, true, 8]
[true, true]
true
true
```

## Method reference {#api}

### Range and precision {#api-range-and-precision}

Select the output type first. Integer bounds are inclusive. Allocate bytes or fill an existing array. For decimals distinguish precision from scale.

<details>
<summary>RandomUtils · 14 signatures</summary>

`net.hasor.cobble.RandomUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `RandomUtils.nextBigInteger(Number, Number)` | `startInclusive, endInclusive` | `BigInteger` |
| `RandomUtils.nextBoolean()` | — | `boolean` |
| `RandomUtils.nextBytes(byte[])` | `b` | `void` |
| `RandomUtils.nextBytes(int)` | `count` | `byte[]` |
| `RandomUtils.nextDecimal(Integer, Integer)` | `precision, scale` | `BigDecimal` |
| `RandomUtils.nextDecimal(Number, Number, Integer)` | `startInclusive, endInclusive, scale` | `BigDecimal` |
| `RandomUtils.nextDouble()` | — | `double` |
| `RandomUtils.nextDouble(double, double)` | `startInclusive, endInclusive` | `double` |
| `RandomUtils.nextFloat()` | — | `float` |
| `RandomUtils.nextFloat(float, float)` | `startInclusive, endInclusive` | `float` |
| `RandomUtils.nextInt()` | — | `int` |
| `RandomUtils.nextInt(int, int)` | `startInclusive, endInclusive` | `int` |
| `RandomUtils.nextLong()` | — | `long` |
| `RandomUtils.nextLong(long, long)` | `startInclusive, endInclusive` | `long` |

</details>

## Related guides {#related}

- [Sample by weight](ratio.md)
- [Validate numeric text](numcheck.md)
- [Parse numbers](numparse.md)
