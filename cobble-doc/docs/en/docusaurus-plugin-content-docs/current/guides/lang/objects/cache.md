---
slug: /guides/cache
sidebar_position: 6
title: "Evict LRU entries · SimpleLRU"
sidebar_label: "Evict LRU entries"
description: "A two-entry SimpleLRU evicts the least recently used entry on the third insertion. Reading A changes the access order, so B leaves first."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "Evict LRU entries", "cobble-lang", "SimpleLRU", "keySet"]
---

## Run the example {#example}

Save the class as `src/main/java/CacheDemo.java`.

```java
import net.hasor.cobble.ref.SimpleLRU;

public class CacheDemo {
    public static void main(String[] args) throws Exception {
        var cache = new SimpleLRU<String, Integer>(2);
        cache.put("A", 1);
        cache.put("B", 2);
        cache.get("A");
        cache.put("C", 3);
        System.out.println(cache.keySet());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CacheDemo
```

## Reading the result {#result}

```text
[A, C]
```

Reading A changes the access order, so B leaves first.

## Related guides {#related}

- [Choose a provider scope](providers.md)
- [Object pooling](object-pool.md)
- [Handle null objects](values.md)
