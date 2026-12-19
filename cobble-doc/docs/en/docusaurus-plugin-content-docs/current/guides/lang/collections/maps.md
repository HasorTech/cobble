---
slug: /guides/maps
sidebar_position: 10
title: "Ignore key case · LinkedCaseInsensitiveMap"
sidebar_label: "Ignore key case"
description: "Use LinkedCaseInsensitiveMap for HTTP headers. A lowercase lookup finds the latest value, but size counts both spellings."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Ignore key case", "cobble-lang", "LinkedCaseInsensitiveMap", "size", "Case-insensitive updates", "putAll"]
---

## Run the example {#example}

Save the class as `src/main/java/MapsDemo.java`.

```java
import net.hasor.cobble.ref.LinkedCaseInsensitiveMap;

public class MapsDemo {
    public static void main(String[] args) throws Exception {
        var headers = new LinkedCaseInsensitiveMap<String>();
        headers.put("Accept", "text/plain");
        headers.put("ACCEPT", "text/html");
        System.out.println(headers.get("accept"));
        System.out.println(headers.size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MapsDemo
```

## Reading the result {#result}

```text
text/html
2
```

A lowercase lookup finds the latest value, but size counts both spellings. Normalize keys before insertion if uniqueness matters.

## Case-insensitive updates {#header-updates}

Initialize, compute, merge and remove a single header using different casing. Compare each return value.

Save as `src/main/java/HeaderUpdates.java`.

```java
import java.util.Arrays;
import java.util.Map;
import net.hasor.cobble.ref.LinkedCaseInsensitiveMap;

public class HeaderUpdates {
    public static void main(String[] args) throws Exception {
        var m = new LinkedCaseInsensitiveMap<Integer>();
        m.putAll(Map.of("Count", 1));
        System.out.println(Arrays.asList(m.containsKey("COUNT"), m.getOrDefault("count", 0)));
        System.out.println(Arrays.asList(m.putIfAbsent("count", 10), m.computeIfAbsent("COUNT", k -> 20)));
        System.out.println(m.computeIfPresent("Count", (k, v) -> v + 1));
        System.out.println(m.compute("count", (k, v) -> v == null ? 1 : v + 1));
        System.out.println(Arrays.asList(m.merge("COUNT", 4, Integer::sum), m.remove("count")));
        m.clear();
        System.out.println(m.size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=HeaderUpdates
```

```text
[true, 1]
[1, 1]
2
3
[7, 7]
0
```

## Method reference {#api}

### Updating equivalent keys {#api-updating-equivalent-keys}

Case matching applies to writes and conditional updates. Use computeIfAbsent for missing entries and merge to combine a new value with an existing one.

`net.hasor.cobble.ref.LinkedCaseInsensitiveMap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `LinkedCaseInsensitiveMap.clear()` | — | `void` |
| `LinkedCaseInsensitiveMap.compute(String, BiFunction<? super String, ? super V, ? extends V>)` | `key, remappingFunction` | `V` |
| `LinkedCaseInsensitiveMap.computeIfAbsent(String, Function<? super String, ? extends V>)` | `key, mappingFunction` | `V` |
| `LinkedCaseInsensitiveMap.computeIfPresent(String, BiFunction<? super String, ? super V, ? extends V>)` | `key, remappingFunction` | `V` |
| `LinkedCaseInsensitiveMap.containsKey(Object)` | `key` | `boolean` |
| `LinkedCaseInsensitiveMap.get(Object)` | `key` | `V` |
| `LinkedCaseInsensitiveMap.getOrDefault(Object, V)` | `key, defaultValue` | `V` |
| `LinkedCaseInsensitiveMap.merge(String, V, BiFunction<? super V, ? super V, ? extends V>)` | `key, value, remappingFunction` | `V` |
| `LinkedCaseInsensitiveMap.put(String, V)` | `key, value` | `V` |
| `LinkedCaseInsensitiveMap.putAll(Map<? extends String, ? extends V>)` | `m` | `void` |
| `LinkedCaseInsensitiveMap.putIfAbsent(String, V)` | `key, value` | `V` |
| `LinkedCaseInsensitiveMap.remove(Object)` | `key` | `V` |

## Related guides {#related}

- [Group by key](group.md)
- [Use integer keys](int-map.md)
- [Use namespaced keys](space-map.md)
