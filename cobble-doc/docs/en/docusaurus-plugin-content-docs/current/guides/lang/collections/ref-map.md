---
slug: /guides/ref-map
sidebar_position: 13
title: "Store entries by reference · ConcurrentReferenceHashMap"
sidebar_label: "Store entries by reference"
description: "Weak entries can disappear, so callers must handle cache misses. A deliberately absent key demonstrates fallback without relying on garbage collection timing."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Store entries by reference", "cobble-lang", "ConcurrentReferenceHashMap", "clear", "isEmpty", "Conditional updates and cleanup", "putIfAbsent", "containsKey"]
---

## Run the example {#example}

Save the class as `src/main/java/RefMapDemo.java`.

```java
import net.hasor.cobble.ref.ConcurrentReferenceHashMap;

public class RefMapDemo {
    public static void main(String[] args) throws Exception {
        var cache = new ConcurrentReferenceHashMap<String, String>(16, ConcurrentReferenceHashMap.ReferenceType.WEAK);
        cache.put("page", "cached");
        System.out.println(cache.getOrDefault("missing", "reload"));
        cache.clear();
        System.out.println(cache.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RefMapDemo
```

## Reading the result {#result}

```text
reload
true
```

A deliberately absent key demonstrates fallback without relying on garbage collection timing.

## Conditional updates and cleanup {#reference-entries}

Keep strong references to the key and values while checking insertion, replacement and removal. Purge stale entries at the end.

Save as `src/main/java/ReferenceEntries.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ref.ConcurrentReferenceHashMap;

public class ReferenceEntries {
    public static void main(String[] args) throws Exception {
        var m = new ConcurrentReferenceHashMap<String, String>();
        System.out.println(Arrays.asList(m.putIfAbsent("id", "a"), m.containsKey("id"), m.get("id")));
        System.out.println(Arrays.asList(m.replace("id", "b"), m.entrySet().size(), m.remove("id")));
        m.purgeUnreferencedEntries();
        System.out.println(m.size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReferenceEntries
```

```text
[null, true, a]
[a, 1, b]
0
```

## Method reference {#api}

### Conditional updates {#api-conditional-updates}

Use putIfAbsent to keep an earlier write. Conditional replace and remove check an expected value. Handle cache misses even after a successful insert.

<details>
<summary>ConcurrentReferenceHashMap · 14 signatures</summary>

`net.hasor.cobble.ref.ConcurrentReferenceHashMap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ConcurrentReferenceHashMap.clear()` | — | `void` |
| `ConcurrentReferenceHashMap.containsKey(Object)` | `key` | `boolean` |
| `ConcurrentReferenceHashMap.entrySet()` | — | `Set<Map.Entry<K, V>>` |
| `ConcurrentReferenceHashMap.get(Object)` | `key` | `V` |
| `ConcurrentReferenceHashMap.getOrDefault(Object, V)` | `key, defaultValue` | `V` |
| `ConcurrentReferenceHashMap.isEmpty()` | — | `boolean` |
| `ConcurrentReferenceHashMap.purgeUnreferencedEntries()` | — | `void` |
| `ConcurrentReferenceHashMap.put(K, V)` | `key, value` | `V` |
| `ConcurrentReferenceHashMap.putIfAbsent(K, V)` | `key, value` | `V` |
| `ConcurrentReferenceHashMap.remove(Object)` | `key` | `V` |
| `ConcurrentReferenceHashMap.remove(Object, Object)` | `key, value` | `boolean` |
| `ConcurrentReferenceHashMap.replace(K, V)` | `key, value` | `V` |
| `ConcurrentReferenceHashMap.replace(K, V, V)` | `key, oldValue, newValue` | `boolean` |
| `ConcurrentReferenceHashMap.size()` | — | `int` |

</details>

## Related guides {#related}

- [Use a weak set](weak-set.md)
- [Partition a list](collections.md)
- [Group by key](group.md)
