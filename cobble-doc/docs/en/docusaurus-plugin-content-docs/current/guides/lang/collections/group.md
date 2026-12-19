---
slug: /guides/group
sidebar_position: 4
title: "Group by key · CollectionUtils"
sidebar_label: "Group by key"
description: "Cobble CollectionUtils · Group order IDs by initial letter. groupBy collects equal keys into a list. Fetch each group by key to avoid depending on map iteration order."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Group by key", "cobble-lang", "CollectionUtils", "groupBy", "charAt", "get"]
---

## Run the example {#example}

Save the class as `src/main/java/GroupDemo.java`.

```java
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class GroupDemo {
    public static void main(String[] args) throws Exception {
        var groups = CollectionUtils.groupBy(List.of("A1", "B1", "A2"), s -> s.charAt(0));
        System.out.println(groups.get('A'));
        System.out.println(groups.get('B'));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=GroupDemo
```

## Reading the result {#result}

```text
[A1, A2]
[B1]
```

groupBy collects equal keys into a list. Fetch each group by key to avoid depending on map iteration order.

## Method reference {#api}

### Grouping key {#api-grouping-key}

Derive a key for each record. Normalize case and missing values in the key function if the domain requires it.

`net.hasor.cobble.CollectionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CollectionUtils.groupBy(List<T>, Function<T, G>)` | `list, groupBy` | `Map<G, List<T>>` |
| `CollectionUtils.groupBy(List<T>, Function<T, G>, Function<T, V>)` | `list, groupBy, convert` | `Map<G, List<V>>` |

## Related guides {#related}

- [Partition a list](collections.md)
- [Build a tree](tree.md)
- [Merge iterators](merge-iterator.md)
