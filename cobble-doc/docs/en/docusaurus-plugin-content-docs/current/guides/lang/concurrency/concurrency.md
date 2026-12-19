---
slug: /guides/concurrency
sidebar_position: 3
title: "Await a result · BasicFuture"
sidebar_label: "Await a result"
description: "Return a result or failure from a worker thread with BasicFuture and set a timeout on the caller’s wait for the result."
keywords: ["Cobble", "Java 17", "Basic utilities", "Concurrency", "Await a result", "cobble-lang", "BasicFuture", "completed", "failed", "TimeoutException", "start"]
---

A worker parses the input while the main thread waits up to two seconds. The application starts the worker. A `BasicFuture` carries its result back to the caller.

## Report success or failure {#worker-result}

Save this as `src/main/java/FutureDemo.java`.

```java
import java.util.concurrent.TimeUnit;
import net.hasor.cobble.concurrent.future.BasicFuture;

public class FutureDemo {
    public static void main(String[] args) throws Exception {
        var result = new BasicFuture<Integer>();
        Thread worker = new Thread(() -> {
            try {
                result.completed(Integer.parseInt("42"));
            } catch (NumberFormatException ex) {
                result.failed(ex);
            }
        });

        worker.start();
        System.out.println(result.get(2, TimeUnit.SECONDS));
    }
}
```

## Get the result {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=FutureDemo
```

```text
42
```

- On success, `completed` stores the result and `get` returns `42`.
- Change the input to `"bad"` and the worker calls `failed`. The main thread’s `get` throws `ExecutionException`. Its `getCause()` returns the original `NumberFormatException`.
- If the wait expires, `get` throws `TimeoutException`. The timeout ends that wait and the worker can continue.

## Method reference {#api}

### Waiting and inspecting {#api-waiting-and-inspecting}

get can block and its timed overload limits the wait. Inspect state alongside the result so pending work is not mistaken for a null value.

`net.hasor.cobble.concurrent.future.BasicFuture`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicFuture.cancel()` | — | `boolean` |
| `BasicFuture.cancel(boolean)` | `mayInterruptIfRunning` | `boolean` |
| `BasicFuture.completed(T)` | `result` | `boolean` |
| `BasicFuture.failed(Throwable)` | `exception` | `boolean` |
| `BasicFuture.get()` | — | `T` |
| `BasicFuture.get(long, TimeUnit)` | `timeout, unit` | `T` |
| `BasicFuture.getCause()` | — | `Throwable` |
| `BasicFuture.getResult()` | — | `T` |
| `BasicFuture.isCancelled()` | — | `boolean` |
| `BasicFuture.isDone()` | — | `boolean` |

`net.hasor.cobble.concurrent.future.Future`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Future.await()` | — | `void` |
| `Future.cancel()` | — | `boolean` |
| `Future.cancel(boolean)` | `mayInterruptIfRunning` | `boolean` |
| `Future.completed(T)` | `result` | `boolean` |
| `Future.failed(Throwable)` | `exception` | `boolean` |
| `Future.getCause()` | — | `Throwable` |
| `Future.getResult()` | — | `T` |

`net.hasor.cobble.concurrent.future.Cancellable`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Cancellable.cancel()` | — | `boolean` |

## Related guides {#related}

- [Register completion callbacks](future-callbacks.md)
- [Create a thread factory](thread-factory.md)
- [Create a fixed thread pool](thread-pool.md)
