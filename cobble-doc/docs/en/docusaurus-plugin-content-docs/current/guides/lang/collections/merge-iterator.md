---
slug: /guides/merge-iterator
sidebar_position: 6
title: "Merge iterators · CollectionUtils"
sidebar_label: "Merge iterators"
description: "Consume two sources in order with mergeIterator. Iteration moves to the second source after the first is exhausted, without first building a combined list."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Merge iterators", "cobble-lang", "CollectionUtils", "iterator", "mergeIterator", "forEachRemaining"]
---

## Run the example {#example}

Save the class as `src/main/java/MergeIteratorDemo.java`.

```java
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class MergeIteratorDemo {
    public static void main(String[] args) throws Exception {
        var a = List.of(1, 2).iterator();
        var b = List.of(3).iterator();
        CollectionUtils.mergeIterator(a, b).forEachRemaining(System.out::println);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MergeIteratorDemo
```

## Reading the result {#result}

```text
1
2
3
```

Iteration moves to the second source after the first is exhausted, without first building a combined list.

## Method reference {#api}

### Order and buffering {#api-order-and-buffering}

Chain sources without collecting the whole result first. Add a bounded iterator buffer when replay is required.

`net.hasor.cobble.CollectionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CollectionUtils.bufferedIterator(Iterator<T>, int)` | `oriIterator, bufferedSize` | `BufferedIterator<T>` |
| `CollectionUtils.mergeIterator(Iterator<T>, Iterator<T>)` | `iterator1, iterator2` | `Iterator<T>` |

## Related guides {#related}

- [Transform an iterator](convert-iterator.md)
- [Partition a list](collections.md)
- [Group by key](group.md)
