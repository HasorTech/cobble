---
slug: /guides/event-bus
sidebar_position: 1
title: "Publish events · EventBus"
sidebar_label: "Publish events"
description: "Subscribe to a payment topic on EventBus, then publish a payment event with an integer order ID as its payload."
keywords: ["Cobble", "Java 17", "Event bus", "Dispatch", "Publish events", "cobble-lang", "EventBus", "Topic", "subscribe", "publish", "Asynchronous dispatch and completion", "BusContext", "BusListener", "clearAllListener"]
---

## Run the example {#example}

Save the class as `src/main/java/EventBusDemo.java`.

```java
import net.hasor.cobble.bus.EventBus;

public class EventBusDemo {
    public static void main(String[] args) throws Exception {
        var bus = new EventBus();
        var paid = bus.topic("paid", Integer.class);
        paid.subscribe(orderId -> System.out.println(paid.getName() + "/" + orderId));
        paid.publish(42).get();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EventBusDemo
```

## Reading the result {#result}

```text
paid/42
```

The listener receives only the order ID `42`. It reads the topic name from `paid.getName()`.

## Asynchronous dispatch and completion {#event-dispatch}

Pass an executor to `subscribe` to run the listener on a worker thread. The `Future` returned by `publish` completes when all listeners finish. The example waits with `get()` before clearing subscriptions.

Save as `src/main/java/EventDispatch.java`.

```java
import java.util.concurrent.Executors;
import net.hasor.cobble.bus.BusContext;
import net.hasor.cobble.bus.EventBus;

public class EventDispatch {
    public static void main(String[] args) throws Exception {
        BusContext bus = new EventBus();
        var job = bus.topic("job", Integer.class);
        var worker = Executors.newSingleThreadExecutor();
        try {
            job.subscribe(worker, id -> System.out.println("job " + id));
            job.publish(1).get();
            bus.clearAllListener();
            System.out.println(job.listenerCount());
            System.out.println(bus.containsTopic("job"));
        } finally {
            worker.shutdown();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EventDispatch
```

```text
job 1
0
true
```

## Method reference {#api}

### Topics and listeners {#api-names-and-listeners}

`clearAllListener()` removes subscriptions from every topic on the bus. The topics remain registered. The code that creates the executor must shut it down.

`net.hasor.cobble.bus.BusContext`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BusContext.clearAllListener()` | — | `void` |

`net.hasor.cobble.bus.EventBus`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EventBus.clearAllListener()` | — | `void` |

`net.hasor.cobble.bus.BusListener`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BusListener.onEvent(T)` | `message` | `void` |

## Related guides {#related}

- [Select a dispatch mode](event-topics.md)
- [Cancel a subscription](subscribe.md)
- [Handle backpressure](event-backpressure.md)
