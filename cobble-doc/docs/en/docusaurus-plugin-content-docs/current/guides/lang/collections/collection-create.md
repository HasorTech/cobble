---
slug: /guides/collection-create
sidebar_position: 2
title: "Create lists and maps · CollectionUtils"
sidebar_label: "Create lists and maps"
description: "Create a list of candidates and check for a shared item. For small maps, pass alternating keys and values to asMap and look up a single entry."
keywords: ["Cobble", "Java 17", "cobble-lang", "Collections", "Create lists and maps", "CollectionUtils", "asList", "containsAny", "asMap"]
---

## Run the example {#example}

Save as `src/main/java/CollectionCreateGuide.java`.

```java
import net.hasor.cobble.CollectionUtils;

public class CollectionCreateGuide {
    public static void main(String[] args) throws Exception {
        var roles = CollectionUtils.asList("reader", "editor");
        System.out.println(CollectionUtils.containsAny(roles, java.util.List.of("editor")));
        var ports = CollectionUtils.asMap("http", 80, "https", 443);
        System.out.println(ports.get("https"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CollectionCreateGuide
```

## Output {#result}

```text
true
443
```

## Method reference {#api}

### Accepted inputs {#api-accepted-inputs}

asList accepts an iterator, enumeration or values. asMap takes alternating keys and values with one final value per key. Use containsAny for an intersection test.

<details>
<summary>CollectionUtils · 14 signatures</summary>

`net.hasor.cobble.CollectionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CollectionUtils.asList(Enumeration<T>)` | `enumeration` | `List<T>` |
| `CollectionUtils.asList(Iterator<T>)` | `iterator` | `List<T>` |
| `CollectionUtils.asList(T...)` | `arrays` | `List<T>` |
| `CollectionUtils.asMap(K, V)` | `key1, val1` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V)` | `key1, val1, key2, val2` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6, key7, val7` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6, key7, val7, key8, val8` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6, key7, val7, key8, val8, key9, val9` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6, key7, val7, key8, val8, key9, val9, key0, val0` | `Map<K, V>` |
| `CollectionUtils.containsAny(Collection<?>, Collection<?>)` | `coll1, coll2` | `boolean` |

</details>

## Related guides {#related}

- [Partition a list](collections.md)
- [Collections](index.md)
