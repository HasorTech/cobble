---
slug: /guides/tuple
sidebar_position: 3
title: "Tuple"
sidebar_label: "Tuple"
description: "Use Tuple.of to group values of different types in Java. Read the name and count by position with getArg0 and getArg1."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "Tuple.of", "cobble-lang", "Tuple", "getArg0", "getArg1", "Positional and bulk access", "getArg2"]
---

A `Tuple` holds values in order. Here, `Tuple.of("orders", 12)` pairs a string with an integer.

## Run the example {#example}

Save the class as `src/main/java/TupleDemo.java`.

```java
import net.hasor.cobble.ref.Tuple;

public class TupleDemo {
    public static void main(String[] args) throws Exception {
        Tuple page = Tuple.of("orders", 12);
        String name = page.getArg0();
        int count = page.getArg1();
        System.out.println(name + "=" + count);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TupleDemo
```

## Reading the result {#result}

```text
orders=12
```

Positions start at zero and both callers must agree on their types. Prefer named fields for long-lived contracts.

## Positional and bulk access {#tuple-positions}

Positions start at zero. Compare accessor order with the list and recreate the tuple from an array to check equality.

Save as `src/main/java/TuplePositions.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ref.Tuple;

public class TuplePositions {
    public static void main(String[] args) throws Exception {
        var t = Tuple.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9);
        System.out.println(Arrays.asList(t.getArg2(), t.getArg3(), t.getArg4(), t.getArg5()));
        System.out.println(Arrays.asList(t.getArg6(), t.getArg7(), t.getArg8(), t.getArg9()));
        var copy = Tuple.of(t.toArray());
        System.out.println(Arrays.asList(t.toString(), t.toList()));
        System.out.println(Arrays.asList(t.equals(copy), t.hashCode() == copy.hashCode()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TuplePositions
```

```text
[2, 3, 4, 5]
[6, 7, 8, 9]
[Tuple[0, 1, 2, 3, 4, 5, 6, 7, 8, 9], [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]]
[true, true]
```

## Method reference {#api}

### Positions and conversion {#api-positions-and-conversion}

of preserves argument order. Access positions from zero up to the actual arity or convert the tuple to a list or array for iteration.

<details>
<summary>Tuple · 16 signatures</summary>

`net.hasor.cobble.ref.Tuple`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Tuple.equals(Object)` | `obj` | `boolean` |
| `Tuple.getArg0()` | — | `T` |
| `Tuple.getArg1()` | — | `T` |
| `Tuple.getArg2()` | — | `T` |
| `Tuple.getArg3()` | — | `T` |
| `Tuple.getArg4()` | — | `T` |
| `Tuple.getArg5()` | — | `T` |
| `Tuple.getArg6()` | — | `T` |
| `Tuple.getArg7()` | — | `T` |
| `Tuple.getArg8()` | — | `T` |
| `Tuple.getArg9()` | — | `T` |
| `Tuple.hashCode()` | — | `int` |
| `Tuple.of(Object...)` | `values` | `Tuple` |
| `Tuple.toArray()` | — | `Object[]` |
| `Tuple.toList()` | — | `List<T>` |
| `Tuple.toString()` | — | `String` |

</details>

## Related guides {#related}

- [Handle null objects](values.md)
- [Choose a provider scope](providers.md)
- [Object pooling](object-pool.md)
