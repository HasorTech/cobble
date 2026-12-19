---
slug: /guides/enumerations
sidebar_position: 7
title: "Adapt enumerations · CollectionUtils"
sidebar_label: "Adapt enumerations"
description: "Use asEnumeration for legacy Java APIs. Combine sources in order with mergeEnumeration and materialize the remaining elements with asList."
keywords: ["Cobble", "Java 17", "cobble-lang", "Collections", "Adapt enumerations", "CollectionUtils", "asEnumeration", "mergeEnumeration"]
---

## Run the example {#example}

Save as `src/main/java/EnumerationsGuide.java`.

```java
import net.hasor.cobble.CollectionUtils;

public class EnumerationsGuide {
    public static void main(String[] args) throws Exception {
        var a = CollectionUtils.asEnumeration(java.util.List.of(1, 2).iterator());
        var b = java.util.Collections.enumeration(java.util.List.of(3));
        System.out.println(CollectionUtils.asList(CollectionUtils.mergeEnumeration(a, b)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EnumerationsGuide
```

## Output {#result}

```text
[1, 2, 3]
```

## Method reference {#api}

### Enumeration adapters {#api-enumeration-adapters}

Adapt a list or iterator to an enumeration. Merging consumes the first input before the second without promising replay.

`net.hasor.cobble.CollectionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CollectionUtils.asEnumeration(Iterator<T>)` | `iterator` | `Enumeration<T>` |
| `CollectionUtils.asEnumeration(List<T>)` | `list` | `Enumeration<T>` |
| `CollectionUtils.mergeEnumeration(Enumeration<T>, Enumeration<T>)` | `enum1, enum2` | `Enumeration<T>` |

## Related guides {#related}

- [Merge iterators](merge-iterator.md)
- [Collections](index.md)
