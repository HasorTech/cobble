---
slug: /guides/event-topics
sidebar_position: 2
title: "Select a dispatch mode · Topic"
sidebar_label: "Select a dispatch mode"
description: "Preview API. Use serialTopic for ordered events. Compare its mode to a regular topic and await both publications to observe delivery order."
keywords: ["Cobble", "Java 17", "Event bus", "Dispatch", "Select a dispatch mode", "cobble-lang", "EventBus", "topic", "serialTopic", "getMode", "subscribe", "Topic", "publish", "Topic and subscription lifecycle", "BusContext", "ConsumeStatus"]
---

## Run the preview example {#example}

This example requires the [development build](../index.md#development).

Save the class as `src/main/java/EventTopicsDemo.java`.

```java
import net.hasor.cobble.bus.EventBus;

public class EventTopicsDemo {
    public static void main(String[] args) throws Exception {
        var bus = new EventBus();
        var normal = bus.topic("metrics", Integer.class);
        var serial = bus.serialTopic("orders", Integer.class, 4);
        System.out.println(normal.getMode());
        System.out.println(serial.getMode());
        serial.subscribe(System.out::println);
        serial.publish(1).get();
        serial.publish(2).get();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EventTopicsDemo
```

## Reading the result {#result}

```text
PARALLEL
SERIAL
1
2
```

Compare its mode to a regular topic and await both publications to observe delivery order.

## Topic and subscription lifecycle {#topic-lifetime}

Inspect names, message types and subscription counts on an isolated bus. Access the global instance without mutating it.

Save as `src/main/java/TopicLifetime.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.bus.BusContext;
import net.hasor.cobble.bus.ConsumeStatus;
import net.hasor.cobble.bus.EventBus;

public class TopicLifetime {
    public static void main(String[] args) throws Exception {
        BusContext bus = new EventBus();
        var topic = bus.topic("test", Integer.class);
        var serial = bus.serialTopic("queue", Integer.class, 4);
        System.out.println(Arrays.asList(
                EventBus.global() != null, bus.containsTopic("test"), serial.getName()));
        System.out.println(Arrays.asList(topic.getType(), topic.getName()));
        var sub = topic.subscribe(n -> System.out.println(n));
        System.out.println(Arrays.asList(sub.getTopic() == topic, topic.listenerCount()));
        topic.publish(7).get();
        System.out.println(Arrays.asList(sub.unsubscribe(), topic.listenerCount()));
        var queue = new java.util.ArrayDeque<Runnable>();
        var async = topic.subscribeAsync(queue::add, 2, n -> ConsumeStatus.CONSUMED);
        var sent = topic.publish(8);
        System.out.println(async.size());
        queue.remove().run();
        sent.get();
        System.out.println(async.size());
        topic.clearListener();
        System.out.println(topic.listenerCount());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TopicLifetime
```

```text
[true, true, queue]
[class java.lang.Integer, test]
[true, 1]
7
[true, 0]
1
0
0
```

## Method reference {#api}

### Topic context {#api-topic-context}

Keep the topic name and payload type consistent on a bus. Manage subscriber lifetimes explicitly when using a global bus.

`net.hasor.cobble.bus.BusContext`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BusContext.containsTopic(String)` (development only) | `name` | `boolean` |
| `BusContext.serialTopic(String, Class<T>, int)` (development only) | `name, type, queueCapacity` | `Topic<T>` |
| `BusContext.topic(String, Class<T>)` (development only) | `name, type` | `Topic<T>` |
| `BusContext.topic(String, Class<T>, TopicMode)` (development only) | `name, type, mode` | `Topic<T>` |

`net.hasor.cobble.bus.EventBus`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EventBus.global()` (development only) | — | `EventBus` |

### Topic modes {#api-topic-modes}

Inspect the mode, name and payload type on the topic. Choose a queue capacity when creating a serial topic.

`net.hasor.cobble.bus.EventBus`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EventBus.containsTopic(String)` (development only) | `name` | `boolean` |
| `EventBus.serialTopic(String, Class<T>, int)` (development only) | `name, type, queueCapacity` | `Topic<T>` |
| `EventBus.topic(String, Class<T>)` (development only) | `name, type` | `Topic<T>` |
| `EventBus.topic(String, Class<T>, TopicMode)` (development only) | `name, type, mode` | `Topic<T>` |

`net.hasor.cobble.bus.Topic`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Topic.getMode()` (development only) | — | `TopicMode` |
| `Topic.getName()` (development only) | — | `String` |
| `Topic.getType()` (development only) | — | `Class<T>` |
| `Topic.publish(T)` (development only) | `message` | `Future<Void>` |

## Related guides {#related}

- [Publish events](event-bus.md)
- [Cancel a subscription](subscribe.md)
- [Handle backpressure](event-backpressure.md)
