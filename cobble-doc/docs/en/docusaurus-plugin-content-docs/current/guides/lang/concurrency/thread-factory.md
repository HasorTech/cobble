---
slug: /guides/thread-factory
sidebar_position: 1
title: "Create a thread factory · ThreadUtils"
sidebar_label: "Create a thread factory"
description: "A thread factory sets the class loader and daemon status consistently. newThread creates a thread, start executes the task and join waits for completion."
keywords: ["Cobble", "Java 17", "Basic utilities", "Concurrency", "Create a thread factory", "cobble-lang", "ThreadUtils", "threadFactory", "newThread", "isDaemon", "start", "Thread factories and termination", "getClassLoader", "sleep"]
---

## Run the example {#example}

Save the class as `src/main/java/ThreadFactoryDemo.java`.

```java
import net.hasor.cobble.concurrent.ThreadUtils;

public class ThreadFactoryDemo {
    public static void main(String[] args) throws Exception {
        var factory = ThreadUtils.threadFactory(ThreadFactoryDemo.class.getClassLoader(), "worker-%d", true);
        var thread = factory.newThread(() -> System.out.println("running"));
        System.out.println(thread.isDaemon());
        thread.start();
        thread.join();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ThreadFactoryDemo
```

## Reading the result {#result}

```text
true
running
```

newThread creates a thread, start executes the task and join waits for completion.

## Thread factories and termination {#thread-kinds}

Create foreground and daemon threads. Join for completion and use a short sleep only to simulate work. Shut down the pool in finally.

Save as `src/main/java/ThreadKinds.java`.

```java
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.concurrent.ThreadUtils;

public class ThreadKinds {
    public static void main(String[] args) throws Exception {
        var loader = ThreadKinds.class.getClassLoader();
        Runnable work = () -> ThreadUtils.sleep(1);
        var front = ThreadUtils.frontThread(false, work);
        var daemon = ThreadUtils.daemonThread(false, work);
        var factory = ThreadUtils.daemonThreadFactory(loader);
        for (Thread t : List.of(front, daemon, factory.newThread(work))) {
            t.start();
            t.join();
            System.out.println(Arrays.asList(t.isDaemon(), ThreadUtils.isTerminated(t)));
        }
        var pool = ThreadUtils.frontFixedThreadPool(loader, 1);
        try {
            System.out.println(pool.submit(() -> Thread.currentThread().isDaemon()).get());
        } finally {
            pool.shutdown();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ThreadKinds
```

```text
[false, true]
[true, true]
[true, true]
false
```

## Method reference {#api}

### Creation and startup {#api-creation-and-startup}

A factory centralizes names and context class loaders. Direct helpers take a start option. Avoid starting the same thread twice and check the time unit of sleep.

<details>
<summary>ThreadUtils · 14 signatures</summary>

`net.hasor.cobble.concurrent.ThreadUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ThreadUtils.daemonThread(boolean, Callable)` | `run, runnable` | `Thread` |
| `ThreadUtils.daemonThread(boolean, Runnable)` | `run, runnable` | `Thread` |
| `ThreadUtils.daemonThread(boolean, ClassLoader, Callable)` | `run, loader, runnable` | `Thread` |
| `ThreadUtils.daemonThread(boolean, ClassLoader, Runnable)` | `run, loader, runnable` | `Thread` |
| `ThreadUtils.daemonThreadFactory(ClassLoader)` | `loader` | `ThreadFactory` |
| `ThreadUtils.daemonThreadFactory(ClassLoader, String)` | `loader, nameTemplate` | `ThreadFactory` |
| `ThreadUtils.frontThread(boolean, Callable)` | `run, runnable` | `Thread` |
| `ThreadUtils.frontThread(boolean, Runnable)` | `run, runnable` | `Thread` |
| `ThreadUtils.frontThread(boolean, ClassLoader, Callable)` | `run, loader, runnable` | `Thread` |
| `ThreadUtils.frontThread(boolean, ClassLoader, Runnable)` | `run, loader, runnable` | `Thread` |
| `ThreadUtils.isTerminated(Thread)` | `thread` | `boolean` |
| `ThreadUtils.sleep(long)` | `intervalMillis` | `void` |
| `ThreadUtils.sleep(long, TimeUnit)` | `interval, timeUnit` | `void` |
| `ThreadUtils.threadFactory(ClassLoader, String, boolean)` | `loader, nameTemplate, isDaemon` | `ThreadFactory` |

</details>

## Related guides {#related}

- [Create a fixed thread pool](thread-pool.md)
- [Await a result](concurrency.md)
- [Register completion callbacks](future-callbacks.md)
