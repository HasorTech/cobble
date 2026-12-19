---
slug: /guides/object-pool
sidebar_position: 5
title: "Object pooling · RecycleObjectPool"
sidebar_label: "Object pooling"
description: "Reset a reusable buffer before returning it. A finally block ensures return on failure. Stop using the object after recycle because another caller may acquire it."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "Object pooling", "cobble-lang", "RecycleObjectPool", "setLength", "append", "recycle"]
---

## Run the example {#example}

Save the class as `src/main/java/ObjectPoolDemo.java`.

```java
import net.hasor.cobble.ref.RecycleObjectPool;

public class ObjectPoolDemo {
    public static void main(String[] args) throws Exception {
        var pool = new RecycleObjectPool<StringBuilder>(StringBuilder::new, b -> b.setLength(0), b -> b.setLength(0));
        var buffer = pool.get();
        try {
            System.out.println(buffer.append("done"));
        } finally {
            pool.recycle(buffer);
        }
        var next = pool.get();
        System.out.println(next.length());
        pool.recycle(next);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ObjectPoolDemo
```

## Reading the result {#result}

```text
done
0
```

A finally block ensures return on failure. Stop using the object after recycle because another caller may acquire it.

## Method reference {#api}

### Borrowing period {#api-borrowing-period}

Pair get with recycle in finally. Clear request state before returning an object and stop using it after release.

`net.hasor.cobble.ref.RecycleObjectPool`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `RecycleObjectPool.get()` | — | `T` |
| `RecycleObjectPool.recycle(T)` | `object` | `void` |

## Related guides {#related}

- [Choose a provider scope](providers.md)
- [Evict LRU entries](cache.md)
- [Handle null objects](values.md)
