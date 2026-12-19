---
slug: /guides/ratio
sidebar_position: 11
title: "Sample by weight · RandomRatio"
sidebar_label: "Sample by weight"
description: "Cobble RandomRatio · Give the candidates relative weights of three to one. Each getByRandom call draws one value. Four draws need not include exactly one green."
keywords: ["Cobble", "Java 17", "Basic utilities", "Numbers", "Sample by weight", "cobble-lang", "RandomRatio", "addRatio", "getFirst", "getLast", "Inspect weighted slots"]
---

## Run the example {#example}

Save the class as `src/main/java/RatioDemo.java`.

```java
import java.util.List;
import net.hasor.cobble.ref.RandomRatio;

public class RatioDemo {
    public static void main(String[] args) throws Exception {
        var pool = new RandomRatio<String>();
        pool.addRatio(3, "blue");
        pool.addRatio(1, "green");
        System.out.println(pool.getFirst());
        System.out.println(pool.getLast());
        System.out.println(List.of("blue", "green").contains(pool.getByRandom()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RatioDemo
```

## Reading the result {#result}

```text
blue
green
true
```

Each getByRandom call draws one value. Four draws need not include exactly one green.

## Inspect weighted slots {#weighted-slots}

Compare candidate indices with weight boundaries. Check the pool again after clearing.

Save as `src/main/java/WeightedSlots.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ref.RandomRatio;

public class WeightedSlots {
    public static void main(String[] args) throws Exception {
        var pool = new RandomRatio<String>();
        pool.addRatio(2, "A");
        pool.addRatio(3, "B");
        pool.forEach(System.out::println);
        System.out.println(Arrays.asList(
                pool.getBoundaryCount(), pool.getByIndex(1), pool.getByBoundary(1)));
        pool.clearRatio();
        System.out.println(pool.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeightedSlots
```

```text
A
B
[2, B, A]
true
```

## Method reference {#api}

### Weights and positions {#api-weights-and-positions}

Build candidates with addRatio. Select by index, cumulative boundary or weighted draw. Check for an empty set first.

`net.hasor.cobble.ref.RandomRatio`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `RandomRatio.addRatio(int, T)` | `ratio, value` | `void` |
| `RandomRatio.clearRatio()` | — | `void` |
| `RandomRatio.forEach(Consumer<T>)` | `action` | `void` |
| `RandomRatio.getBoundaryCount()` | — | `int` |
| `RandomRatio.getByBoundary(long)` | `boundaryNumber` | `T` |
| `RandomRatio.getByIndex(int)` | `index` | `T` |
| `RandomRatio.getByRandom()` | — | `T` |
| `RandomRatio.getFirst()` | — | `T` |
| `RandomRatio.getLast()` | — | `T` |
| `RandomRatio.isEmpty()` | — | `boolean` |

## Related guides {#related}

- [Generate random numbers](random.md)
- [Validate numeric text](numcheck.md)
- [Parse numbers](numparse.md)
