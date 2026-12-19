---
slug: /guides/event-backpressure
sidebar_position: 4
title: "处理异步背压 · ConsumeStatus"
sidebar_label: "处理异步背压"
description: "开发版示例。Cobble ConsumeStatus · 用手动执行的队列复现背压。PENDING 保留队首，容量为一时下一次发布会被拒绝。调用 resume 重试成功后收到可写通知。"
keywords: ["Cobble", "Java 17", "事件总线", "订阅控制", "处理异步背压", "cobble-lang", "ConsumeStatus", "EventBus", "topic", "subscribeAsync", "publish"]
---

## 运行开发版示例 {#example}

本例需要[开发版依赖](../index.md#development)。

保存为 `src/main/java/EventBackpressureDemo.java`。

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

## 结果说明 {#result}

```text
true
RejectedExecutionException
writable
```

PENDING 保留队首，容量为一时下一次发布会被拒绝。调用 resume 重试成功后收到可写通知。

## 方法参考 {#api}

### 恢复消费 {#api-resuming-delivery}

检查待处理状态和队列长度，等下游恢复后再 resume。不要在下游持续拒绝时反复重试。

`net.hasor.cobble.bus.AsyncSubscription`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AsyncSubscription.isPending()`（仅开发版） | — | `boolean` |
| `AsyncSubscription.resume()`（仅开发版） | — | `void` |
| `AsyncSubscription.size()`（仅开发版） | — | `int` |

### 背压通知 {#api-backpressure-notifications}

异步监听器返回消费状态，待处理时保留队首。生产端可通过可写通知决定何时再次尝试发布。

`net.hasor.cobble.bus.AsyncBusListener`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AsyncBusListener.onEvent(T)`（仅开发版） | `message` | `ConsumeStatus` |

`net.hasor.cobble.bus.Topic`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Topic.onWritable(Runnable)`（仅开发版） | `notification` | `boolean` |

## 延伸阅读 {#related}

- [取消事件订阅](subscribe.md)
- [发布事件](event-bus.md)
- [选择主题派发模式](event-topics.md)
