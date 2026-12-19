---
slug: /guides/subscribe
sidebar_position: 3
title: "Cancel a subscription · EventBus"
sidebar_label: "Cancel a subscription"
description: "Preview API. Cobble EventBus · subscribeOnce receives the first publication only. The regular listener still receives B. Closing its subscription prevents delivery of C."
keywords: ["Cobble", "Java 17", "Event bus", "Subscriptions", "Cancel a subscription", "cobble-lang", "EventBus", "topic", "subscribe", "subscribeOnce", "publish"]
---

## Run the preview example {#example}

This example requires the [development build](../index.md#development).

Save the class as `src/main/java/SubscribeDemo.java`.

```java
import net.hasor.cobble.bus.EventBus;

public class SubscribeDemo {
    public static void main(String[] args) throws Exception {
        var topic = new EventBus().topic("orders", String.class);
        var listener = topic.subscribe(System.out::println);
        topic.subscribeOnce(s -> System.out.println("once " + s));
        topic.publish("A").get();
        topic.publish("B").get();
        listener.close();
        topic.publish("C").get();
        System.out.println(listener.isActive());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SubscribeDemo
```

## Reading the result {#result}

```text
A
once A
B
false
```

The regular listener still receives B. Closing its subscription prevents delivery of C.

## Method reference {#api}

### Subscription lifetime {#api-subscription-lifetime}

Use subscribeOnce for the next event only. Retain a subscription for closing or cancellation. Clearing all listeners affects other subscribers too.

`net.hasor.cobble.bus.Topic`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Topic.clearListener()` (development only) | — | `void` |
| `Topic.listenerCount()` (development only) | — | `int` |
| `Topic.subscribe(BusListener<? super T>)` (development only) | `listener` | `Subscription` |
| `Topic.subscribe(Executor, BusListener<? super T>)` (development only) | `executor, listener` | `Subscription` |
| `Topic.subscribeAsync(Executor, int, AsyncBusListener<? super T>)` (development only) | `executor, capacity, listener` | `AsyncSubscription` |
| `Topic.subscribeOnce(BusListener<? super T>)` (development only) | `listener` | `Subscription` |
| `Topic.subscribeOnce(Executor, BusListener<? super T>)` (development only) | `executor, listener` | `Subscription` |

`net.hasor.cobble.bus.Subscription`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Subscription.close()` (development only) | — | `void` |
| `Subscription.getTopic()` (development only) | — | `Topic<?>` |
| `Subscription.isActive()` (development only) | — | `boolean` |
| `Subscription.unsubscribe()` (development only) | — | `boolean` |

## Related guides {#related}

- [Handle backpressure](event-backpressure.md)
- [Publish events](event-bus.md)
- [Select a dispatch mode](event-topics.md)
