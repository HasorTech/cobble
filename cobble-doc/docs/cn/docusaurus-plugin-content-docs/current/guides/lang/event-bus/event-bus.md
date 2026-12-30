---
slug: /guides/event-bus
sidebar_position: 1
title: "发布事件"
description: "在 EventBus 中订阅付款主题，再发布一条以整数订单号为消息内容的付款事件。"
keywords: ["Cobble", "Java 17", "事件总线", "事件派发", "发布事件", "cobble-lang", "EventBus", "Topic", "subscribe", "publish", "异步派发与完成通知", "BusContext", "BusListener", "clearAllListener"]
---

## 运行示例 {#example}

保存为 `src/main/java/EventBusDemo.java`。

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

## 结果说明 {#result}

```text
paid/42
```

监听器的参数是订单号 `42`。示例通过 `paid.getName()` 取得主题名。

## 异步派发与完成通知 {#event-dispatch}

在 `subscribe` 时传入执行器，让监听器在工作线程中处理消息。`publish` 返回的 `Future` 会在所有监听器处理结束后完成。示例用 `get()` 等待处理结束，再清空订阅。

保存为 `src/main/java/EventDispatch.java`。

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

## 方法参考 {#api}

### 主题和监听器 {#api-names-and-listeners}

`clearAllListener()` 清空总线上所有主题的订阅，主题本身仍然存在。执行器由创建它的代码关闭。

`net.hasor.cobble.bus.BusContext`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BusContext.clearAllListener()` | — | `void` |

`net.hasor.cobble.bus.EventBus`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EventBus.clearAllListener()` | — | `void` |

`net.hasor.cobble.bus.BusListener`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BusListener.onEvent(T)` | `message` | `void` |

## 延伸阅读 {#related}

- [主题派发模式](event-topics.md)
- [取消事件订阅](subscribe.md)
- [处理异步背压](event-backpressure.md)
