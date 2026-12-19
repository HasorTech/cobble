---
slug: /guides/convert-iterator
sidebar_position: 8
title: "Transform an iterator · CollectionUtils"
sidebar_label: "Transform an iterator"
description: "Cobble CollectionUtils · convertIterator applies the conversion as you iterate. The two values are added as integers. Handle malformed values at consumption time."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Transform an iterator", "cobble-lang", "CollectionUtils", "iterator", "convertIterator", "next"]
---

## Run the example {#example}

Save the class as `src/main/java/ConvertIteratorDemo.java`.

```java
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class ConvertIteratorDemo {
    public static void main(String[] args) throws Exception {
        var rows = List.of("7", "21").iterator();
        var ids = CollectionUtils.convertIterator(rows, Integer::valueOf);
        System.out.println(ids.next() + ids.next());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ConvertIteratorDemo
```

## Reading the result {#result}

```text
28
```

The two values are added as integers. Handle malformed values at consumption time.

## Method reference {#api}

### Lazy transformation {#api-lazy-transformation}

Transformation occurs when fetching elements. Handle failures around consumption as well as iterator creation.

`net.hasor.cobble.CollectionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CollectionUtils.convertIterator(Iterator<T>, Function<T, O>)` | `oriIterator, converter` | `Iterator<O>` |

## Related guides {#related}

- [Merge iterators](merge-iterator.md)
- [Partition a list](collections.md)
- [Group by key](group.md)
