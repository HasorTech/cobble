---
slug: /guides/thread-pool
sidebar_position: 2
title: "Create a fixed thread pool · ThreadUtils"
sidebar_label: "Create a fixed thread pool"
description: "Cobble ThreadUtils · Create a fixed daemon pool for background work. Wait for the task result and shut down the pool explicitly before the application exits."
keywords: ["Cobble", "Java 17", "Basic utilities", "Concurrency", "Create a fixed thread pool", "cobble-lang", "ThreadUtils", "daemonFixedThreadPool", "isDaemon"]
---

## Run the example {#example}

Save the class as `src/main/java/ThreadPoolDemo.java`.

```java
import net.hasor.cobble.concurrent.ThreadUtils;

public class ThreadPoolDemo {
    public static void main(String[] args) throws Exception {
        var pool = ThreadUtils.daemonFixedThreadPool(ThreadPoolDemo.class.getClassLoader(), 2);
        try {
            System.out.println(pool.submit(() -> Thread.currentThread().isDaemon()).get());
        } finally {
            pool.shutdown();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ThreadPoolDemo
```

## Reading the result {#result}

```text
true
```

Wait for the task result and shut down the pool explicitly before the application exits.

## Method reference {#api}

### Choosing a pool {#api-choosing-a-pool}

A fixed size bounds worker concurrency. Daemon workers alone cannot keep the JVM alive. Await important jobs and close the pool.

`net.hasor.cobble.concurrent.ThreadUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ThreadUtils.daemonFixedThreadPool(ClassLoader, int)` | `loader, nThreads` | `ExecutorService` |
| `ThreadUtils.frontFixedThreadPool(ClassLoader, int)` | `loader, nThreads` | `ExecutorService` |

## Related guides {#related}

- [Await a result](concurrency.md)
- [Create a thread factory](thread-factory.md)
- [Register completion callbacks](future-callbacks.md)
