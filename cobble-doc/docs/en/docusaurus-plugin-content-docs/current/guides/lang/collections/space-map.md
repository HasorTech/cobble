---
slug: /guides/space-map
sidebar_position: 12
title: "Use namespaced keys · SpaceHashMap"
sidebar_label: "Use namespaced keys"
description: "Cobble SpaceHashMap · Separate port settings by environment. Supply a space and a key for a single value or just the key for a list across spaces."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Use namespaced keys", "cobble-lang", "SpaceHashMap", "size", "Cross-space operations", "putAll"]
---

## Run the example {#example}

Save the class as `src/main/java/SpaceMapDemo.java`.

```java
import net.hasor.cobble.ref.SpaceHashMap;

public class SpaceMapDemo {
    public static void main(String[] args) throws Exception {
        var settings = new SpaceHashMap<String, Integer>();
        settings.put("dev", "port", 8080);
        settings.put("test", "port", 9090);
        System.out.println(settings.get("test", "port"));
        System.out.println(settings.get("port").size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SpaceMapDemo
```

## Reading the result {#result}

```text
9090
2
```

Supply a space and a key for a single value or just the key for a list across spaces.

## Cross-space operations {#space-keys}

Write one key in two spaces. Compare deleting a single entry, removing the key everywhere and dropping a space.

Save as `src/main/java/SpaceKeys.java`.

```java
import java.util.Arrays;
import java.util.Map;
import net.hasor.cobble.ref.SpaceHashMap;

public class SpaceKeys {
    public static void main(String[] args) throws Exception {
        var m = new SpaceHashMap<String, Integer>();
        m.putAll("east", Map.of("port", 80));
        m.putAll("west", Map.of("port", 81));
        System.out.println(Arrays.asList(
                m.size(), m.spaceSet().size(), m.keySet().size(), m.valueSet().size()));
        System.out.println(Arrays.asList(m.iterator().hasNext(), m.cloneSpace("west").size()));
        System.out.println(m.remove("east", "port"));
        m.removeAll("port");
        m.deleteSpace("west");
        m.deleteAllSpace();
        System.out.println(m.spaceSet().size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SpaceKeys
```

```text
[1, 2, 1, 2]
[true, 1]
80
0
```

## Method reference {#api}

### Namespace boundaries {#api-namespace-boundaries}

A namespace lookup differs from a cross-space query. Distinguish removing an entry, deleting a namespace and clearing all spaces. Inspect names first.

<details>
<summary>SpaceHashMap · 17 signatures</summary>

`net.hasor.cobble.ref.SpaceHashMap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SpaceHashMap.cloneSpace(String)` | `space` | `SpaceHashMap<K, T>` |
| `SpaceHashMap.deleteAllSpace()` | — | `void` |
| `SpaceHashMap.deleteSpace(String)` | `space` | `void` |
| `SpaceHashMap.get(K)` | `key` | `List<T>` |
| `SpaceHashMap.get(String, K)` | `space, key` | `T` |
| `SpaceHashMap.iterator()` | — | `Iterator<Map.Entry<K, T>>` |
| `SpaceHashMap.keySet()` | — | `Set<K>` |
| `SpaceHashMap.keySet(String)` | `space` | `Set<K>` |
| `SpaceHashMap.put(String, K, T)` | `space, key, value` | `T` |
| `SpaceHashMap.putAll(String, Map<K, T>)` | `space, newMap` | `void` |
| `SpaceHashMap.remove(String, K)` | `space, key` | `T` |
| `SpaceHashMap.removeAll(K)` | `key` | `void` |
| `SpaceHashMap.size()` | — | `int` |
| `SpaceHashMap.size(String)` | `space` | `int` |
| `SpaceHashMap.spaceSet()` | — | `Set<String>` |
| `SpaceHashMap.valueSet()` | — | `Set<T>` |
| `SpaceHashMap.valueSet(String)` | `space` | `Set<T>` |

</details>

## Related guides {#related}

- [Ignore key case](maps.md)
- [Use integer keys](int-map.md)
- [Partition a list](collections.md)
