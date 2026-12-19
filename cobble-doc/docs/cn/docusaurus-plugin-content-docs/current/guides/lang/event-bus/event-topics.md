---
slug: /guides/event-topics
sidebar_position: 2
title: "选择主题派发模式 · Topic"
sidebar_label: "选择主题派发模式"
description: "开发版示例。有顺序依赖的订单事件可使用 serialTopic。对照普通主题的派发模式，再等待两次发布完成，观察监听器收到的顺序。"
keywords: ["Cobble", "Java 17", "事件总线", "事件派发", "选择主题派发模式", "cobble-lang", "EventBus", "topic", "serialTopic", "getMode", "subscribe", "Topic", "publish", "主题和订阅生命周期", "BusContext", "ConsumeStatus"]
---

## 运行开发版示例 {#example}

本例需要[开发版依赖](../index.md#development)。

保存为 `src/main/java/EventTopicsDemo.java`。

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

## 结果说明 {#result}

```text
PARALLEL
SERIAL
1
2
```

对照普通主题的派发模式，再等待两次发布完成，观察监听器收到的顺序。

## 主题和订阅生命周期 {#topic-lifetime}

在独立总线上检查主题名称、消息类型和订阅数量。全局总线只读取引用，清理操作限定在局部主题内。

保存为 `src/main/java/TopicLifetime.java`。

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

## 方法参考 {#api}

### 主题上下文 {#api-topic-context}

在同一个总线上查找或创建主题，名称和事件类型应保持一致。使用全局总线时要管理好订阅者的生命周期。

`net.hasor.cobble.bus.BusContext`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BusContext.containsTopic(String)`（仅开发版） | `name` | `boolean` |
| `BusContext.serialTopic(String, Class<T>, int)`（仅开发版） | `name, type, queueCapacity` | `Topic<T>` |
| `BusContext.topic(String, Class<T>)`（仅开发版） | `name, type` | `Topic<T>` |
| `BusContext.topic(String, Class<T>, TopicMode)`（仅开发版） | `name, type, mode` | `Topic<T>` |

`net.hasor.cobble.bus.EventBus`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EventBus.global()`（仅开发版） | — | `EventBus` |

### 主题模式 {#api-topic-modes}

选择普通或串行派发后，通过主题查看模式、名称和消息类型。串行主题还要设置队列容量。

`net.hasor.cobble.bus.EventBus`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EventBus.containsTopic(String)`（仅开发版） | `name` | `boolean` |
| `EventBus.serialTopic(String, Class<T>, int)`（仅开发版） | `name, type, queueCapacity` | `Topic<T>` |
| `EventBus.topic(String, Class<T>)`（仅开发版） | `name, type` | `Topic<T>` |
| `EventBus.topic(String, Class<T>, TopicMode)`（仅开发版） | `name, type, mode` | `Topic<T>` |

`net.hasor.cobble.bus.Topic`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Topic.getMode()`（仅开发版） | — | `TopicMode` |
| `Topic.getName()`（仅开发版） | — | `String` |
| `Topic.getType()`（仅开发版） | — | `Class<T>` |
| `Topic.publish(T)`（仅开发版） | `message` | `Future<Void>` |

## 延伸阅读 {#related}

- [发布事件](event-bus.md)
- [取消事件订阅](subscribe.md)
- [处理异步背压](event-backpressure.md)
