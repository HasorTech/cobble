---
slug: /guides/range-tuple
sidebar_position: 9
title: "Check range overlap · Range"
sidebar_label: "Check range overlap"
description: "Range.between includes both endpoints. Sharing just noon counts as overlap. Check isOverlappedBy before requesting the intersection."
keywords: ["Cobble", "Java 17", "Basic utilities", "Numbers", "Check range overlap", "cobble-lang", "Range", "between", "isOverlappedBy", "intersectionWith", "getMinimum", "Interval endpoints"]
---

## Run the example {#example}

Save the class as `src/main/java/RangeTupleDemo.java`.

```java
import net.hasor.cobble.ref.Range;

public class RangeTupleDemo {
    public static void main(String[] args) throws Exception {
        var hours = Range.between(9, 12);
        var next = Range.between(12, 15);
        System.out.println(hours.isOverlappedBy(next));
        System.out.println(hours.intersectionWith(next).getMinimum());
        System.out.println(hours.isOverlappedBy(Range.between(13, 15)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RangeTupleDemo
```

## Reading the result {#result}

```text
true
12
false
```

Sharing just noon counts as overlap. Check isOverlappedBy before requesting the intersection.

## Interval endpoints {#range-edges}

Use a singleton interval to test containment. Compare an external element with disjoint intervals, then check equal ranges and hashes.

Save as `src/main/java/RangeEdges.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ref.Range;

public class RangeEdges {
    public static void main(String[] args) throws Exception {
        var r = Range.between(2, 5);
        var same = Range.between(2, 5);
        System.out.println(Arrays.asList(r.getMaximum(), r.contains(3), r.containsRange(Range.is(3))));
        System.out.println(Arrays.asList(r.isStartedBy(2), r.isEndedBy(5), r.elementCompareTo(6)));
        System.out.println(Arrays.asList(
                r.isAfter(1), r.isBefore(6), r.isAfterRange(Range.is(1)), r.isBeforeRange(Range.is(6))));
        System.out.println(Arrays.asList(r.isNaturalOrdering(), r.getComparator().compare(2, 5)));
        System.out.println(Arrays.asList(r.toString(), r.equals(same), r.hashCode() == same.hashCode()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RangeEdges
```

```text
[5, true, true]
[true, true, 1]
[true, true, true, true]
[true, -1]
[[2..5], true, true]
```

## Method reference {#api}

### Relative position {#api-relative-position}

Distinguish point containment, interval containment and partial overlap. Endpoints count. Check overlap before requesting the intersection.

`net.hasor.cobble.ref.Range`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Range.contains(T)` | `element` | `boolean` |
| `Range.containsRange(Range<T>)` | `otherRange` | `boolean` |
| `Range.elementCompareTo(T)` | `element` | `int` |
| `Range.intersectionWith(Range<T>)` | `other` | `Range<T>` |
| `Range.isAfter(T)` | `element` | `boolean` |
| `Range.isAfterRange(Range<T>)` | `otherRange` | `boolean` |
| `Range.isBefore(T)` | `element` | `boolean` |
| `Range.isBeforeRange(Range<T>)` | `otherRange` | `boolean` |
| `Range.isEndedBy(T)` | `element` | `boolean` |
| `Range.isOverlappedBy(Range<T>)` | `otherRange` | `boolean` |
| `Range.isStartedBy(T)` | `element` | `boolean` |

### Creating intervals {#api-creating-intervals}

Use is for a singleton interval and between for two endpoints. A custom comparator determines which endpoint is minimal or maximal.

`net.hasor.cobble.ref.Range`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Range.between(T, T)` | `fromInclusive, toInclusive` | `Range<T>` |
| `Range.between(T, T, Comparator<T>)` | `fromInclusive, toInclusive, comparator` | `Range<T>` |
| `Range.equals(Object)` | `obj` | `boolean` |
| `Range.getComparator()` | — | `Comparator<T>` |
| `Range.getMaximum()` | — | `T` |
| `Range.getMinimum()` | — | `T` |
| `Range.hashCode()` | — | `int` |
| `Range.is(T)` | `element` | `Range<T>` |
| `Range.is(T, Comparator<T>)` | `element, comparator` | `Range<T>` |
| `Range.isNaturalOrdering()` | — | `boolean` |
| `Range.toString()` | — | `String` |
| `Range.toString(String)` | `format` | `String` |

## Related guides {#related}

- [Mix numeric types](math.md)
- [Round numbers](round.md)
- [Validate numeric text](numcheck.md)
