---
slug: /guides/thread-pool
sidebar_position: 2
title: "创建固定线程池 · ThreadUtils"
sidebar_label: "创建固定线程池"
description: "Cobble ThreadUtils · 为后台任务创建固定大小的守护线程池。示例等待任务完成后显式关闭线程池，避免主线程提前退出。"
keywords: ["Cobble", "Java 17", "基础工具", "并发", "创建固定线程池", "cobble-lang", "ThreadUtils", "daemonFixedThreadPool", "isDaemon"]
---

## 运行示例 {#example}

保存为 `src/main/java/ThreadPoolDemo.java`。

```java
import net.hasor.cobble.concurrent.ThreadUtils;

public class ThreadPoolDemo {
    public static void main(String[] args) throws Exception {
        var pool = ThreadUtils.daemonFixedThreadPool(ThreadPoolDemo.class.getClassLoader(), 2);
        try {
            System.out.println(pool.submit(() -> Thread.currentThread().isDaemon()).get());
        } finally {
            pool.shutdown();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ThreadPoolDemo
```

## 结果说明 {#result}

```text
true
```

示例等待任务完成后显式关闭线程池，避免主线程提前退出。

## 方法参考 {#api}

### 线程池选择 {#api-choosing-a-pool}

固定大小控制可并行的工作线程数。守护线程不会单独保持 JVM 存活，应用需要等待关键任务并关闭池。

`net.hasor.cobble.concurrent.ThreadUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ThreadUtils.daemonFixedThreadPool(ClassLoader, int)` | `loader, nThreads` | `ExecutorService` |
| `ThreadUtils.frontFixedThreadPool(ClassLoader, int)` | `loader, nThreads` | `ExecutorService` |

## 延伸阅读 {#related}

- [等待异步结果](concurrency.md)
- [创建线程工厂](thread-factory.md)
- [注册完成回调](future-callbacks.md)
