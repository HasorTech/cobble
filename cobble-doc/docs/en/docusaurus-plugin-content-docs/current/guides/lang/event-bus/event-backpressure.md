---
slug: /guides/event-backpressure
sidebar_position: 4
title: "Handle backpressure · ConsumeStatus"
sidebar_label: "Handle backpressure"
description: "Preview · ConsumeStatus · A manually drained queue makes backpressure reproducible. PENDING keeps the head in a one-slot subscription and the next publication is rejected."
keywords: ["Cobble", "Java 17", "Event bus", "Subscriptions", "Handle backpressure", "cobble-lang", "ConsumeStatus", "EventBus", "topic", "subscribeAsync", "publish"]
---

## Run the preview example {#example}

This example requires the [development build](../index.md#development).

Save the class as `src/main/java/EventBackpressureDemo.java`.

```java
import java.util.ArrayDeque;
import java.util.concurrent.atomic.AtomicInteger;
import net.hasor.cobble.bus.ConsumeStatus;
import net.hasor.cobble.bus.EventBus;

public class EventBackpressureDemo {
    public static void main(String[] args) throws Exception {
        var topic = new EventBus().topic("queue", Integer.class);
        var work = new ArrayDeque<Runnable>();
        var attempts = new AtomicInteger();
        var sub = topic.subscribeAsync(work::add, 1,
                n -> attempts.getAndIncrement() == 0 ? ConsumeStatus.PENDING : ConsumeStatus.CONSUMED);
        var first = topic.publish(1);
        work.remove().run();
        System.out.println(sub.isPending());
        System.out.println(topic.publish(2).getCause().getClass().getSimpleName());
        topic.onWritable(() -> System.out.println("writable"));
        sub.resume();
        work.remove().run();
        first.get();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EventBackpressureDemo
```

## Reading the result {#result}

```text
true
RejectedExecutionException
writable
```

PENDING keeps the head in a one-slot subscription and the next publication is rejected. Resume consumption to trigger the writable notification.

## Method reference {#api}

### Resuming delivery {#api-resuming-delivery}

Check pending state and queue size. Resume after the consumer is ready instead of retrying continuously while it rejects work.

`net.hasor.cobble.bus.AsyncSubscription`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AsyncSubscription.isPending()` (development only) | — | `boolean` |
| `AsyncSubscription.resume()` (development only) | — | `void` |
| `AsyncSubscription.size()` (development only) | — | `int` |

### Backpressure notifications {#api-backpressure-notifications}

The async consumer reports status. A pending event stays at the head. Use writable notification to decide when to try publishing again.

`net.hasor.cobble.bus.AsyncBusListener`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AsyncBusListener.onEvent(T)` (development only) | `message` | `ConsumeStatus` |

`net.hasor.cobble.bus.Topic`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Topic.onWritable(Runnable)` (development only) | `notification` | `boolean` |

## Related guides {#related}

- [Cancel a subscription](subscribe.md)
- [Publish events](event-bus.md)
- [Select a dispatch mode](event-topics.md)
