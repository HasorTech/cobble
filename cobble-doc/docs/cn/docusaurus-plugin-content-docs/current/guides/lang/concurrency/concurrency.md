---
slug: /guides/concurrency
sidebar_position: 3
title: "等待异步结果 · BasicFuture"
sidebar_label: "等待异步结果"
description: "通过 BasicFuture 在线程间传递结果或异常，给等待操作设置超时，区分工作线程执行失败和调用线程等待超时。"
keywords: ["Cobble", "Java 17", "基础工具", "并发", "等待异步结果", "cobble-lang", "BasicFuture", "completed", "failed", "TimeoutException", "start"]
---

工作线程负责解析输入，主线程最多等待两秒。`BasicFuture` 在两者之间传递结果，工作线程由应用创建和启动。

## 报告成功或失败 {#worker-result}

把代码保存为 `src/main/java/FutureDemo.java`。

```java
import java.util.concurrent.TimeUnit;
import net.hasor.cobble.concurrent.future.BasicFuture;

public class FutureDemo {
    public static void main(String[] args) throws Exception {
        var result = new BasicFuture<Integer>();
        Thread worker = new Thread(() -> {
            try {
                result.completed(Integer.parseInt("42"));
            } catch (NumberFormatException ex) {
                result.failed(ex);
            }
        });

        worker.start();
        System.out.println(result.get(2, TimeUnit.SECONDS));
    }
}
```

## 取得结果 {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=FutureDemo
```

```text
42
```

- 解析成功后，`completed` 保存结果，`get` 返回 `42`。
- 把输入改成 `"bad"` 时，工作线程调用 `failed`。主线程的 `get` 抛出 `ExecutionException`，通过 `getCause()` 可以取得原始的 `NumberFormatException`。
- 两秒内未收到结果时，`get` 抛出 `TimeoutException`。超时只结束这一次等待，工作线程仍可继续执行。

## 方法参考 {#api}

### 等待和读取 {#api-waiting-and-inspecting}

get 可以阻塞等待，带超时的重载限制等待时间。状态查询和结果查询应一起使用，避免把尚未完成误判成空结果。

`net.hasor.cobble.concurrent.future.BasicFuture`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicFuture.cancel()` | — | `boolean` |
| `BasicFuture.cancel(boolean)` | `mayInterruptIfRunning` | `boolean` |
| `BasicFuture.completed(T)` | `result` | `boolean` |
| `BasicFuture.failed(Throwable)` | `exception` | `boolean` |
| `BasicFuture.get()` | — | `T` |
| `BasicFuture.get(long, TimeUnit)` | `timeout, unit` | `T` |
| `BasicFuture.getCause()` | — | `Throwable` |
| `BasicFuture.getResult()` | — | `T` |
| `BasicFuture.isCancelled()` | — | `boolean` |
| `BasicFuture.isDone()` | — | `boolean` |

`net.hasor.cobble.concurrent.future.Future`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Future.await()` | — | `void` |
| `Future.cancel()` | — | `boolean` |
| `Future.cancel(boolean)` | `mayInterruptIfRunning` | `boolean` |
| `Future.completed(T)` | `result` | `boolean` |
| `Future.failed(Throwable)` | `exception` | `boolean` |
| `Future.getCause()` | — | `Throwable` |
| `Future.getResult()` | — | `T` |

`net.hasor.cobble.concurrent.future.Cancellable`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Cancellable.cancel()` | — | `boolean` |

## 延伸阅读 {#related}

- [注册完成回调](future-callbacks.md)
- [创建线程工厂](thread-factory.md)
- [创建固定线程池](thread-pool.md)
