---
slug: /guides/future-callbacks
sidebar_position: 5
title: "Register completion callbacks · BasicFuture"
sidebar_label: "Register completion callbacks"
description: "Run BasicFuture through success, failure and cancellation. Inspect callback order, final listeners, results and errors for each outcome."
keywords: ["Cobble", "Java 17", "Basic utilities", "Concurrency", "Register completion callbacks", "cobble-lang", "BasicFuture", "onCompleted", "getResult", "onFinal", "completed", "Three completion paths", "CancelFutureCallback", "getMessage"]
---

## Run the example {#example}

Save the class as `src/main/java/FutureCallbacksDemo.java`.

```java
import net.hasor.cobble.concurrent.future.BasicFuture;

public class FutureCallbacksDemo {
    public static void main(String[] args) throws Exception {
        var task = new BasicFuture<String>();
        task.onCompleted(f -> System.out.println(f.getResult()));
        task.onFinal(f -> System.out.println("done"));
        task.completed("ready");
        System.out.println(task.completed("again"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FutureCallbacksDemo
```

## Reading the result {#result}

```text
ready
done
false
```

The second completion returns false and leaves the original result intact.

## Three completion paths {#completion-paths}

Complete three independent operations by success, failure and cancellation. Observe the order of constructor callbacks, state listeners and final listeners.

Save as `src/main/java/CompletionPaths.java`.

```java
import java.io.IOException;
import java.util.Arrays;
import net.hasor.cobble.concurrent.future.BasicFuture;
import net.hasor.cobble.concurrent.future.CancelFutureCallback;
import net.hasor.cobble.concurrent.future.Cancellable;
import net.hasor.cobble.concurrent.future.Future;
import net.hasor.cobble.concurrent.future.Futures;

public class CompletionPaths {
    public static void main(String[] args) throws Exception {
        var callback = new CancelFutureCallback<String>() {
            public void completed(String value) { System.out.println(value); }
            public void failed(Throwable ex) { System.out.println(ex.getMessage()); }
            public void cancelled() { System.out.println("cancelled"); }
        };
        for (int i = 0; i < 3; i++) {
            var state = new BasicFuture<String>(callback);
            Future<String> task = state;
            task.onCompleted(f -> System.out.println("success"));
            task.onFailed(f -> System.out.println("failure"));
            task.onCancel(f -> System.out.println("cancel"));
            task.onFinal(f -> System.out.println("final"));
            if (i == 0) task.completed("ok");
            if (i == 1) task.failed(new IOException("disk"));
            if (i == 2) {
                Cancellable cancel = () -> task.cancel();
                cancel.cancel();
            }
            task.await();
            System.out.println(Arrays.asList(
                    state.isDone(), state.isCancelled(), state.getResult(), state.getCause() != null));
        }
        System.out.println(Arrays.asList(
                Futures.buildCancel().isCancelled(), Futures.buildNoop().isDone()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CompletionPaths
```

```text
ok
success
final
[true, false, ok, false]
disk
failure
final
[true, false, null, true]
cancelled
cancel
final
[true, true, null, false]
[true, true]
```

## Method reference {#api}

### Completion notifications {#api-completion-notifications}

Register callbacks before submission and assign responsibility for success, failure, cancellation and final cleanup.

`net.hasor.cobble.concurrent.future.Future`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Future.onCancel(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `Future.onCompleted(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `Future.onFailed(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `Future.onFinal(FutureListener<Future<T>>)` | `listener` | `Future<T>` |

### Callback roles {#api-callback-roles}

Success handlers receive a value and failure handlers receive the cause. Register cancellation and final handlers separately. Use final handlers for shared cleanup.

`net.hasor.cobble.concurrent.future.BasicFuture`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicFuture.onCancel(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `BasicFuture.onCompleted(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `BasicFuture.onFailed(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `BasicFuture.onFinal(FutureListener<Future<T>>)` | `listener` | `Future<T>` |

`net.hasor.cobble.concurrent.future.FutureCallback`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FutureCallback.completed(T)` | `result` | `void` |
| `FutureCallback.failed(Throwable)` | `ex` | `void` |

`net.hasor.cobble.concurrent.future.CancelFutureCallback`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CancelFutureCallback.cancelled()` | — | `void` |

`net.hasor.cobble.concurrent.future.FutureListener`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FutureListener.operationComplete(F)` | `future` | `void` |

## Related guides {#related}

- [Await a result](concurrency.md)
- [Create a thread factory](thread-factory.md)
- [Create a fixed thread pool](thread-pool.md)
