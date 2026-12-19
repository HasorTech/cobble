---
slug: /guides/future-state
sidebar_position: 4
title: "Pre-completed futures · Futures"
sidebar_label: "Pre-completed futures"
description: "Return a completed Future immediately on a cache hit. A failed future keeps the original cause available to the caller without starting a worker thread."
keywords: ["Cobble", "Java 17", "cobble-lang", "Concurrency", "Pre-completed futures", "Futures", "buildCompleted", "buildFailed"]
---

## Run the example {#example}

Save as `src/main/java/FutureStateGuide.java`.

```java
import net.hasor.cobble.concurrent.future.Futures;

public class FutureStateGuide {
    public static void main(String[] args) throws Exception {
        var ok = Futures.buildCompleted("cached");
        var fail = Futures.buildFailed(new IllegalStateException("missing"));
        System.out.println(ok.getResult());
        System.out.println(fail.getCause().getMessage());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FutureStateGuide
```

## Output {#result}

```text
cached
missing
```

## Method reference {#api}

### Ready-made outcomes {#api-ready-made-outcomes}

Choose a completed, failed or cancelled outcome. Use a no-op instance when no work is required and retain the original cause for failures.

`net.hasor.cobble.concurrent.future.Futures`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Futures.buildCancel()` | — | `Future<T>` |
| `Futures.buildCompleted(T)` | `result` | `Future<T>` |
| `Futures.buildFailed(Throwable)` | `e` | `Future<T>` |
| `Futures.buildNoop()` | — | `Future<T>` |

## Related guides {#related}

- [Await a result](concurrency.md)
- [Concurrency](index.md)
