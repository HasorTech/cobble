---
slug: /guides/weak-set
sidebar_position: 14
title: "Use a weak set · WeakHashSet"
sidebar_label: "Use a weak set"
description: "Track objects with WeakHashSet without keeping them alive solely for tracking. The reachability fence retains the test object through the duplicate check."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Use a weak set", "cobble-lang", "WeakHashSet", "add", "reachabilityFence", "Weak set membership"]
---

## Run the example {#example}

Save the class as `src/main/java/WeakSetDemo.java`.

```java
import java.lang.ref.Reference;
import net.hasor.cobble.ref.WeakHashSet;

public class WeakSetDemo {
    public static void main(String[] args) throws Exception {
        var seen = new WeakHashSet<Object>();
        Object key = new Object();
        System.out.println(seen.add(key));
        System.out.println(seen.add(key));
        System.out.println(seen.contains(key));
        Reference.reachabilityFence(key);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeakSetDemo
```

## Reading the result {#result}

```text
true
false
true
```

The reachability fence retains the test object through the duplicate check.

## Weak set membership {#weak-membership}

Hold one member, iterate, remove it explicitly and check for emptiness.

Save as `src/main/java/WeakMembership.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ref.WeakHashSet;

public class WeakMembership {
    public static void main(String[] args) throws Exception {
        var set = new WeakHashSet<String>();
        set.add("item");
        System.out.println(Arrays.asList(set.size(), set.iterator().next(), set.remove("item")));
        set.clear();
        System.out.println(set.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeakMembership
```

```text
[1, item, true]
true
```

## Method reference {#api}

### Weak set traversal {#api-weak-set-traversal}

Entries can disappear after collection. Hold a strong reference for as long as an operation needs a stable object.

`net.hasor.cobble.ref.WeakHashSet`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `WeakHashSet.add(E)` | `o` | `boolean` |
| `WeakHashSet.clear()` | — | `void` |
| `WeakHashSet.contains(Object)` | `o` | `boolean` |
| `WeakHashSet.isEmpty()` | — | `boolean` |
| `WeakHashSet.iterator()` | — | `Iterator<E>` |
| `WeakHashSet.remove(Object)` | `o` | `boolean` |
| `WeakHashSet.size()` | — | `int` |

## Related guides {#related}

- [Store entries by reference](ref-map.md)
- [Partition a list](collections.md)
- [Group by key](group.md)
