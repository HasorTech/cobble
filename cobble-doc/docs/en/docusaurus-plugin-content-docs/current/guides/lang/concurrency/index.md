---
slug: /category/concurrency
sidebar_position: 12
title: "Concurrency"
sidebar_label: "Concurrency"
description: "Create threads and pools, wait for asynchronous results, register callbacks, schedule work and limit call rates."
keywords: ["Cobble", "Java", "Concurrency", "ThreadUtils", "BasicFuture", "Future", "HashedWheelTimer", "QoSBucket"]
omitLead: true
---

Cobble’s concurrency utilities schedule work and communicate results between threads. Pools bound concurrency, timers delay execution and rate limiters control request volume over time.

## Classes and usage {#usage}

- `ThreadUtils` — Configure threads, factories and fixed-size pools. [Create a thread factory](thread-factory.md) · [Create a fixed thread pool](thread-pool.md)
- `BasicFuture` — Pass results between threads and handle failure, timeout or cancellation. [Await a result](concurrency.md)
- `Futures` — Wrap cached results, failures and cancellations. [Pre-completed futures](future-state.md)
- `BasicFuture` — Attach success, failure, cancellation and completion handlers. [Register completion callbacks](future-callbacks.md)
- `HashedWheelTimer` — Schedule delayed work and cancel it through a handle. [Schedule delayed tasks](timer.md)
- `QoSBucket` — Control request rate and burst capacity with tokens. [Limit request rates](rate-limiting.md)
