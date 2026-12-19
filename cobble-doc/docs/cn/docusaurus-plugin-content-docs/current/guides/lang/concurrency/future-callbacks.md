---
slug: /guides/future-callbacks
sidebar_position: 5
title: "注册完成回调 · BasicFuture"
sidebar_label: "注册完成回调"
description: "用 BasicFuture 演示成功、失败和取消，观察 FutureCallback、分类监听器和最终监听器的执行顺序，读取结果、异常和取消标志。"
keywords: ["Cobble", "Java 17", "基础工具", "并发", "注册完成回调", "cobble-lang", "BasicFuture", "onCompleted", "getResult", "onFinal", "completed", "三种终态和回调", "CancelFutureCallback", "getMessage"]
---

## 运行示例 {#example}

保存为 `src/main/java/FutureCallbacksDemo.java`。

```java
import net.hasor.cobble.concurrent.future.BasicFuture;

public class FutureCallbacksDemo {
    public static void main(String[] args) throws Exception {
        var task = new BasicFuture<String>();
        task.onCompleted(f -> System.out.println(f.getResult()));
        task.onFinal(f -> System.out.println("done"));
        task.completed("ready");
        System.out.println(task.completed("again"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FutureCallbacksDemo
```

## 结果说明 {#result}

```text
ready
done
false
```

第二次提交结果会返回 false，原来的结果保持不变。

## 三种终态和回调 {#completion-paths}

为三次独立操作分别触发成功、失败和取消。观察构造回调、分类监听器和最终监听器的执行顺序。

保存为 `src/main/java/CompletionPaths.java`。

```java
import java.io.IOException;
import java.util.Arrays;
import net.hasor.cobble.concurrent.future.BasicFuture;
import net.hasor.cobble.concurrent.future.CancelFutureCallback;
import net.hasor.cobble.concurrent.future.Cancellable;
import net.hasor.cobble.concurrent.future.Future;
import net.hasor.cobble.concurrent.future.Futures;

public class CompletionPaths {
    public static void main(String[] args) throws Exception {
        var callback = new CancelFutureCallback<String>() {
            public void completed(String value) { System.out.println(value); }
            public void failed(Throwable ex) { System.out.println(ex.getMessage()); }
            public void cancelled() { System.out.println("cancelled"); }
        };
        for (int i = 0; i < 3; i++) {
            var state = new BasicFuture<String>(callback);
            Future<String> task = state;
            task.onCompleted(f -> System.out.println("success"));
            task.onFailed(f -> System.out.println("failure"));
            task.onCancel(f -> System.out.println("cancel"));
            task.onFinal(f -> System.out.println("final"));
            if (i == 0) task.completed("ok");
            if (i == 1) task.failed(new IOException("disk"));
            if (i == 2) {
                Cancellable cancel = () -> task.cancel();
                cancel.cancel();
            }
            task.await();
            System.out.println(Arrays.asList(
                    state.isDone(), state.isCancelled(), state.getResult(), state.getCause() != null));
        }
        System.out.println(Arrays.asList(
                Futures.buildCancel().isCancelled(), Futures.buildNoop().isDone()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CompletionPaths
```

```text
ok
success
final
[true, false, ok, false]
disk
failure
final
[true, false, null, true]
cancelled
cancel
final
[true, true, null, false]
[true, true]
```

## 方法参考 {#api}

### 注册完成通知 {#api-completion-notifications}

在任务提交前注册回调，明确成功、失败、取消和最终清理分别由谁负责。

`net.hasor.cobble.concurrent.future.Future`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Future.onCancel(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `Future.onCompleted(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `Future.onFailed(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `Future.onFinal(FutureListener<Future<T>>)` | `listener` | `Future<T>` |

### 回调职责 {#api-callback-roles}

成功回调接收结果，失败回调接收原因。取消和最终回调独立注册，清理工作放在最终回调可覆盖不同结局。

`net.hasor.cobble.concurrent.future.BasicFuture`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicFuture.onCancel(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `BasicFuture.onCompleted(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `BasicFuture.onFailed(FutureListener<Future<T>>)` | `listener` | `Future<T>` |
| `BasicFuture.onFinal(FutureListener<Future<T>>)` | `listener` | `Future<T>` |

`net.hasor.cobble.concurrent.future.FutureCallback`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FutureCallback.completed(T)` | `result` | `void` |
| `FutureCallback.failed(Throwable)` | `ex` | `void` |

`net.hasor.cobble.concurrent.future.CancelFutureCallback`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CancelFutureCallback.cancelled()` | — | `void` |

`net.hasor.cobble.concurrent.future.FutureListener`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FutureListener.operationComplete(F)` | `future` | `void` |

## 延伸阅读 {#related}

- [等待异步结果](concurrency.md)
- [创建线程工厂](thread-factory.md)
- [创建固定线程池](thread-pool.md)
