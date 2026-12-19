---
slug: /guides/event-bus
sidebar_position: 1
title: "发布事件 · EventBus"
sidebar_label: "发布事件"
description: "Cobble EventBus · 先按事件名注册监听器，再通过 fireEvent 传递订单号。使用主题接口的工程可以通过 topic、subscribe 和 publish 完成对应操作。"
keywords: ["Cobble", "Java 17", "事件总线", "事件派发", "发布事件", "cobble-lang", "EventBus", "addListener", "fireEvent", "监听顺序和异步派发", "BusContext", "BusListener", "pushListener"]
---

## 运行示例 {#example}

保存为 `src/main/java/EventBusDemo.java`。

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

## 结果说明 {#result}

```text
paid/42
```

使用主题接口的工程可以通过 topic、subscribe 和 publish 完成对应操作。

## 监听顺序和异步派发 {#event-dispatch}

pushListener 注册一次性监听器，派发后再次移除会返回 false。常驻监听器仍能接收同步、异步和延迟事件。

保存为 `src/main/java/EventDispatch.java`。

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

## 方法参考 {#api}

### 事件名和监听器 {#api-names-and-listeners}

按事件名注册时保留监听器以便移除。同步、异步和延迟派发的完成时机不同。名称中带 WithoutThrow 的入口要另外安排错误观察。

<details>
<summary>BusContext 的 13 个方法签名</summary>

`net.hasor.cobble.bus.BusContext`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BusContext.addListener(String, BusListener)`（仅正式版） | `event, eventListener` | `boolean` |
| `BusContext.asyncFireEvent(Executor, String, Object)`（仅正式版） | `executor, event, args` | `Future<Void>` |
| `BusContext.asyncFireEvent(Executor, String, Object, BusCaller)`（仅正式版） | `executor, event, args, caller` | `Future<Object>` |
| `BusContext.clearAllListener()` | — | `void` |
| `BusContext.clearListener(String)`（仅正式版） | `event` | `void` |
| `BusContext.fireEvent(String, Object)`（仅正式版） | `event, args` | `void` |
| `BusContext.fireEvent(String, Object, BusCaller)`（仅正式版） | `event, args, caller` | `Object` |
| `BusContext.fireEventWithoutThrow(String, Object)`（仅正式版） | `event, args` | `void` |
| `BusContext.fireEventWithoutThrow(String, Object, BusCaller)`（仅正式版） | `event, args, caller` | `Object` |
| `BusContext.lazyFireEvent(Executor, String, Object, long, TimeUnit)`（仅正式版） | `executor, event, args, sleep, timeUnit` | `Future<Void>` |
| `BusContext.lazyFireEvent(Executor, String, Object, BusCaller, long, TimeUnit)`（仅正式版） | `executor, event, args, caller, sleep, timeUnit` | `Future<Object>` |
| `BusContext.pushListener(String, BusListener)`（仅正式版） | `event, eventListener` | `boolean` |
| `BusContext.removeListener(String, BusListener)`（仅正式版） | `event, eventListener` | `boolean` |

</details>

<details>
<summary>EventBus 的 13 个方法签名</summary>

`net.hasor.cobble.bus.EventBus`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EventBus.addListener(String, BusListener)`（仅正式版） | `event, eventListener` | `boolean` |
| `EventBus.asyncFireEvent(Executor, String, Object)`（仅正式版） | `executor, event, args` | `Future<Void>` |
| `EventBus.asyncFireEvent(Executor, String, Object, BusCaller)`（仅正式版） | `executor, event, args, caller` | `Future<Object>` |
| `EventBus.clearAllListener()` | — | `void` |
| `EventBus.clearListener(String)`（仅正式版） | `event` | `void` |
| `EventBus.fireEvent(String, Object)`（仅正式版） | `event, data` | `void` |
| `EventBus.fireEvent(String, Object, BusCaller)`（仅正式版） | `event, data, caller` | `Object` |
| `EventBus.fireEventWithoutThrow(String, Object)`（仅正式版） | `event, data` | `void` |
| `EventBus.fireEventWithoutThrow(String, Object, BusCaller)`（仅正式版） | `event, data, caller` | `Object` |
| `EventBus.lazyFireEvent(Executor, String, Object, long, TimeUnit)`（仅正式版） | `executor, event, args, sleep, timeUnit` | `Future<Void>` |
| `EventBus.lazyFireEvent(Executor, String, Object, BusCaller, long, TimeUnit)`（仅正式版） | `executor, event, args, caller, sleep, timeUnit` | `Future<Object>` |
| `EventBus.pushListener(String, BusListener)`（仅正式版） | `event, eventListener` | `boolean` |
| `EventBus.removeListener(String, BusListener)`（仅正式版） | `event, eventListener` | `boolean` |

</details>

`net.hasor.cobble.bus.BusListener`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BusListener.onEvent(T)`（仅开发版） | `message` | `void` |
| `BusListener.onEvent(String, Object)`（仅正式版） | `event, data` | `Object` |

`net.hasor.cobble.bus.BusCaller`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BusCaller.doEvent(BusListener, Object)`（仅正式版） | `listener, lastResult` | `Object` |

## 延伸阅读 {#related}

- [选择主题派发模式](event-topics.md)
- [取消事件订阅](subscribe.md)
- [处理异步背压](event-backpressure.md)
