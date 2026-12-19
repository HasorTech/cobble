---
slug: /guides/event-bus
sidebar_position: 1
title: "Publish events · EventBus"
sidebar_label: "Publish events"
description: "Register a listener by event name before passing an order ID to fireEvent. Projects using the topic API can use topic, subscribe and publish for the same workflow."
keywords: ["Cobble", "Java 17", "Event bus", "Dispatch", "Publish events", "cobble-lang", "EventBus", "addListener", "fireEvent", "Listener order and asynchronous dispatch", "BusContext", "BusListener", "pushListener"]
---

## Run the example {#example}

Save the class as `src/main/java/EventBusDemo.java`.

```java
import net.hasor.cobble.bus.EventBus;

public class EventBusDemo {
    public static void main(String[] args) throws Throwable {
        var bus = new EventBus();
        bus.addListener("paid", (event, data) -> {
            System.out.println(event + "/" + data);
            return null;
        });
        bus.fireEvent("paid", 42);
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

Projects using the topic API can use topic, subscribe and publish for the same workflow.

## Listener order and asynchronous dispatch {#event-dispatch}

pushListener registers a one-shot listener. Removal after dispatch returns false. The regular listener still receives synchronous, asynchronous and delayed events.

Save as `src/main/java/EventDispatch.java`.

```java
import java.util.concurrent.TimeUnit;
import net.hasor.cobble.bus.BusContext;
import net.hasor.cobble.bus.BusListener;
import net.hasor.cobble.bus.EventBus;

public class EventDispatch {
    public static void main(String[] args) throws Throwable {
        BusContext bus = new EventBus();
        BusListener first = (name, data) -> "first";
        bus.addListener("job", (name, data) -> "last");
        bus.pushListener("job", first);
        System.out.println(bus.fireEvent("job", "", (listener, result) -> listener.onEvent("job", result)));
        System.out.println(bus.removeListener("job", first));
        bus.fireEvent("job", 1);
        bus.fireEventWithoutThrow("job", 2);
        bus.asyncFireEvent(Runnable::run, "job", 3).get(3, TimeUnit.SECONDS);
        bus.lazyFireEvent(Runnable::run, "job", 4, 10, TimeUnit.MILLISECONDS).get(3, TimeUnit.SECONDS);
        bus.clearListener("job");
        bus.clearAllListener();
        System.out.println("done");
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EventDispatch
```

```text
first
false
done
```

## Method reference {#api}

### Names and listeners {#api-names-and-listeners}

Keep the listener for later removal. Immediate, asynchronous and deferred delivery finish at different times. Arrange separate error observation for WithoutThrow variants.

<details>
<summary>BusContext · 13 signatures</summary>

`net.hasor.cobble.bus.BusContext`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BusContext.addListener(String, BusListener)` (release only) | `event, eventListener` | `boolean` |
| `BusContext.asyncFireEvent(Executor, String, Object)` (release only) | `executor, event, args` | `Future<Void>` |
| `BusContext.asyncFireEvent(Executor, String, Object, BusCaller)` (release only) | `executor, event, args, caller` | `Future<Object>` |
| `BusContext.clearAllListener()` | — | `void` |
| `BusContext.clearListener(String)` (release only) | `event` | `void` |
| `BusContext.fireEvent(String, Object)` (release only) | `event, args` | `void` |
| `BusContext.fireEvent(String, Object, BusCaller)` (release only) | `event, args, caller` | `Object` |
| `BusContext.fireEventWithoutThrow(String, Object)` (release only) | `event, args` | `void` |
| `BusContext.fireEventWithoutThrow(String, Object, BusCaller)` (release only) | `event, args, caller` | `Object` |
| `BusContext.lazyFireEvent(Executor, String, Object, long, TimeUnit)` (release only) | `executor, event, args, sleep, timeUnit` | `Future<Void>` |
| `BusContext.lazyFireEvent(Executor, String, Object, BusCaller, long, TimeUnit)` (release only) | `executor, event, args, caller, sleep, timeUnit` | `Future<Object>` |
| `BusContext.pushListener(String, BusListener)` (release only) | `event, eventListener` | `boolean` |
| `BusContext.removeListener(String, BusListener)` (release only) | `event, eventListener` | `boolean` |

</details>

<details>
<summary>EventBus · 13 signatures</summary>

`net.hasor.cobble.bus.EventBus`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EventBus.addListener(String, BusListener)` (release only) | `event, eventListener` | `boolean` |
| `EventBus.asyncFireEvent(Executor, String, Object)` (release only) | `executor, event, args` | `Future<Void>` |
| `EventBus.asyncFireEvent(Executor, String, Object, BusCaller)` (release only) | `executor, event, args, caller` | `Future<Object>` |
| `EventBus.clearAllListener()` | — | `void` |
| `EventBus.clearListener(String)` (release only) | `event` | `void` |
| `EventBus.fireEvent(String, Object)` (release only) | `event, data` | `void` |
| `EventBus.fireEvent(String, Object, BusCaller)` (release only) | `event, data, caller` | `Object` |
| `EventBus.fireEventWithoutThrow(String, Object)` (release only) | `event, data` | `void` |
| `EventBus.fireEventWithoutThrow(String, Object, BusCaller)` (release only) | `event, data, caller` | `Object` |
| `EventBus.lazyFireEvent(Executor, String, Object, long, TimeUnit)` (release only) | `executor, event, args, sleep, timeUnit` | `Future<Void>` |
| `EventBus.lazyFireEvent(Executor, String, Object, BusCaller, long, TimeUnit)` (release only) | `executor, event, args, caller, sleep, timeUnit` | `Future<Object>` |
| `EventBus.pushListener(String, BusListener)` (release only) | `event, eventListener` | `boolean` |
| `EventBus.removeListener(String, BusListener)` (release only) | `event, eventListener` | `boolean` |

</details>

`net.hasor.cobble.bus.BusListener`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BusListener.onEvent(T)` (development only) | `message` | `void` |
| `BusListener.onEvent(String, Object)` (release only) | `event, data` | `Object` |

`net.hasor.cobble.bus.BusCaller`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BusCaller.doEvent(BusListener, Object)` (release only) | `listener, lastResult` | `Object` |

## Related guides {#related}

- [Select a dispatch mode](event-topics.md)
- [Cancel a subscription](subscribe.md)
- [Handle backpressure](event-backpressure.md)
