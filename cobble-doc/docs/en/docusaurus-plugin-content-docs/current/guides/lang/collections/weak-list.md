---
slug: /guides/weak-list
sidebar_position: 15
title: "Weak reference lists · WeakArrayList"
sidebar_label: "Weak reference lists"
description: "Use WeakArrayList for indexed access without keeping objects alive. Keep a strong reference until the final lookup so the example does not depend on garbage collection."
keywords: ["Cobble", "Java 17", "cobble-lang", "Collections", "Weak reference lists", "WeakArrayList", "add", "get", "remove", "size", "Capacity and cleanup", "ensureCapacity"]
---

## Run the example {#example}

Save as `src/main/java/WeakListGuide.java`.

```java
import net.hasor.cobble.ref.WeakArrayList;

public class WeakListGuide {
    public static void main(String[] args) throws Exception {
        Object key = new Object();
        var list = new WeakArrayList<Object>();
        list.add(key);
        System.out.println(list.get(0) == key);
        list.remove(0);
        System.out.println(list.size());
        java.lang.ref.Reference.reachabilityFence(key);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeakListGuide
```

## Output {#result}

```text
true
0
```

## Capacity and cleanup {#weak-capacity}

Reserve space, insert and replace an element. String literals keep this example independent of garbage collection timing.

Save as `src/main/java/WeakCapacity.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ref.WeakArrayList;

public class WeakCapacity {
    public static void main(String[] args) throws Exception {
        var list = new WeakArrayList<String>();
        list.ensureCapacity(8);
        list.add("a");
        System.out.println(list.set(0, "b"));
        list.trimToSize();
        System.out.println(Arrays.asList(list.expurge(), list.toString()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeakCapacity
```

```text
a
[1, {b}]
```

## Method reference {#api}

### References and capacity {#api-references-and-capacity}

Capacity operations do not retain elements. expurge cleans stale references. Recheck positions after cleanup.

`net.hasor.cobble.ref.WeakArrayList`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `WeakArrayList.add(int, T)` | `index, element` | `void` |
| `WeakArrayList.ensureCapacity(int)` | `minCapacity` | `void` |
| `WeakArrayList.expurge()` | — | `int` |
| `WeakArrayList.get(int)` | `index` | `T` |
| `WeakArrayList.remove(int)` | `index` | `T` |
| `WeakArrayList.set(int, T)` | `index, element` | `T` |
| `WeakArrayList.size()` | — | `int` |
| `WeakArrayList.toString()` | — | `String` |
| `WeakArrayList.trimToSize()` | — | `void` |

## Related guides {#related}

- [Use a weak set](weak-set.md)
- [Collections](index.md)
