---
slug: /guides/collections
sidebar_position: 1
title: "Partition a list · CollectionUtils"
sidebar_label: "Partition a list"
description: "Cobble CollectionUtils · Use splitList to cap each batch at two records. Five records produce three batches and the last one contains only the remaining item."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Partition a list", "cobble-lang", "CollectionUtils", "splitList"]
---

## Run the example {#example}

Save the class as `src/main/java/CollectionsDemo.java`.

```java
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class CollectionsDemo {
    public static void main(String[] args) throws Exception {
        var rows = List.of(1, 2, 3, 4, 5);
        System.out.println(CollectionUtils.splitList(rows, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CollectionsDemo
```

## Reading the result {#result}

```text
[[1, 2], [3, 4], [5]]
```

Five records produce three batches and the last one contains only the remaining item.

## Method reference {#api}

### Empty inputs and partitions {#api-empty-inputs-and-partitions}

Check the size and pass a positive batch limit. Consume the final batch by its actual length.

`net.hasor.cobble.CollectionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CollectionUtils.isEmpty(Collection<?>)` | `tables` | `boolean` |
| `CollectionUtils.isEmpty(Map<?, ?>)` | `maps` | `boolean` |
| `CollectionUtils.isEmpty(Object[])` | `args` | `boolean` |
| `CollectionUtils.isNotEmpty(Collection<?>)` | `tables` | `boolean` |
| `CollectionUtils.isNotEmpty(Map<?, ?>)` | `maps` | `boolean` |
| `CollectionUtils.size(Collection<?>)` | `list` | `int` |
| `CollectionUtils.size(Map<?, ?>)` | `map` | `int` |
| `CollectionUtils.splitList(List<T>, int)` | `sourceList, groupSize` | `List<List<T>>` |

## Related guides {#related}

- [Batch order IDs](strings-collections.md)
- [Group by key](group.md)
- [Build a tree](tree.md)
