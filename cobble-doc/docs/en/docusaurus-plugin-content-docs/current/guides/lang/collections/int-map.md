---
slug: /guides/int-map
sidebar_position: 11
title: "Use integer keys · IntHashMap"
sidebar_label: "Use integer keys"
description: "IntHashMap accepts int keys directly. Its lookup returns Object. Check the type before casting and allow for null after removal."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Use integer keys", "cobble-lang", "IntHashMap", "remove", "Integer keys and values"]
---

## Run the example {#example}

Save the class as `src/main/java/IntMapDemo.java`.

```java
import net.hasor.cobble.ref.IntHashMap;

public class IntMapDemo {
    public static void main(String[] args) throws Exception {
        var users = new IntHashMap();
        users.put(42, "Ada");
        System.out.println(users.get(42));
        users.remove(42);
        System.out.println(users.get(42));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=IntMapDemo
```

## Reading the result {#result}

```text
Ada
null
```

Its lookup returns Object. Check the type before casting and allow for null after removal.

## Integer keys and values {#integer-keys}

Use distinct keys and values to see what contains tests, then clear the map.

Save as `src/main/java/IntegerKeys.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ref.IntHashMap;

public class IntegerKeys {
    public static void main(String[] args) throws Exception {
        var map = new IntHashMap();
        map.put(7, "seven");
        System.out.println(Arrays.asList(
                map.size(), map.containsKey(7), map.containsValue("seven"), map.contains("seven")));
        map.clear();
        System.out.println(map.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=IntegerKeys
```

```text
[1, true, true, true]
true
```

## Method reference {#api}

### Keys and values {#api-keys-and-values}

Use containsKey for primitive keys and containsValue for stored values. Check membership again after removal.

`net.hasor.cobble.ref.IntHashMap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `IntHashMap.clear()` | — | `void` |
| `IntHashMap.contains(Object)` | `value` | `boolean` |
| `IntHashMap.containsKey(int)` | `key` | `boolean` |
| `IntHashMap.containsValue(Object)` | `value` | `boolean` |
| `IntHashMap.get(int)` | `key` | `Object` |
| `IntHashMap.isEmpty()` | — | `boolean` |
| `IntHashMap.put(int, Object)` | `key, value` | `Object` |
| `IntHashMap.remove(int)` | `key` | `Object` |
| `IntHashMap.size()` | — | `int` |

## Related guides {#related}

- [Ignore key case](maps.md)
- [Use namespaced keys](space-map.md)
- [Partition a list](collections.md)
