---
slug: /guides/subscribe
sidebar_position: 3
title: "取消事件订阅"
description: "Cobble EventBus · subscribeOnce 只接收第一次发布。普通订阅会继续接收 B，关闭句柄后 C 不再送达该监听器。"
keywords: ["Cobble", "Java 17", "事件总线", "订阅控制", "取消事件订阅", "cobble-lang", "EventBus", "topic", "subscribe", "subscribeOnce", "publish"]
---

## 运行示例 {#example}

保存为 `src/main/java/SubscribeDemo.java`。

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

## 结果说明 {#result}

```text
A
once A
B
false
```

普通订阅会继续接收 B，关闭句柄后 C 不再送达该监听器。

## 方法参考 {#api}

### 订阅生命周期 {#api-subscription-lifetime}

临时订阅用 subscribeOnce。普通订阅可保存句柄后关闭或取消；清空主题的所有监听器会同时影响其他订阅者。

`net.hasor.cobble.bus.Topic`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Topic.clearListener()` | — | `void` |
| `Topic.listenerCount()` | — | `int` |
| `Topic.subscribe(BusListener<? super T>)` | `listener` | `Subscription` |
| `Topic.subscribe(Executor, BusListener<? super T>)` | `executor, listener` | `Subscription` |
| `Topic.subscribeAsync(Executor, int, AsyncBusListener<? super T>)` | `executor, capacity, listener` | `AsyncSubscription` |
| `Topic.subscribeOnce(BusListener<? super T>)` | `listener` | `Subscription` |
| `Topic.subscribeOnce(Executor, BusListener<? super T>)` | `executor, listener` | `Subscription` |

`net.hasor.cobble.bus.Subscription`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Subscription.close()` | — | `void` |
| `Subscription.getTopic()` | — | `Topic<?>` |
| `Subscription.isActive()` | — | `boolean` |
| `Subscription.unsubscribe()` | — | `boolean` |

## 延伸阅读 {#related}

- [处理异步背压](event-backpressure.md)
- [发布事件](event-bus.md)
- [主题派发模式](event-topics.md)
