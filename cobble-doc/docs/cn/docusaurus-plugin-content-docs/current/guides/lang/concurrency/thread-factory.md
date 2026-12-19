---
slug: /guides/thread-factory
sidebar_position: 1
title: "创建线程工厂 · ThreadUtils"
sidebar_label: "创建线程工厂"
description: "Cobble ThreadUtils · 线程工厂可统一设置类加载器和守护标记。newThread 只创建线程，调用 start 才会执行任务，join 等待它结束。"
keywords: ["Cobble", "Java 17", "基础工具", "并发", "创建线程工厂", "cobble-lang", "ThreadUtils", "threadFactory", "newThread", "isDaemon", "start", "线程工厂和退出", "getClassLoader", "sleep"]
---

## 运行示例 {#example}

保存为 `src/main/java/ThreadFactoryDemo.java`。

```java
import net.hasor.cobble.concurrent.ThreadUtils;

public class ThreadFactoryDemo {
    public static void main(String[] args) throws Exception {
        var factory = ThreadUtils.threadFactory(ThreadFactoryDemo.class.getClassLoader(), "worker-%d", true);
        var thread = factory.newThread(() -> System.out.println("running"));
        System.out.println(thread.isDaemon());
        thread.start();
        thread.join();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ThreadFactoryDemo
```

## 结果说明 {#result}

```text
true
running
```

newThread 只创建线程，调用 start 才会执行任务，join 等待它结束。

## 线程工厂和退出 {#thread-kinds}

分别创建前台和守护线程。等待结束用 join，短暂休眠只模拟工作。线程池在 finally 中关闭。

保存为 `src/main/java/ThreadKinds.java`。

```java
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.concurrent.ThreadUtils;

public class ThreadKinds {
    public static void main(String[] args) throws Exception {
        var loader = ThreadKinds.class.getClassLoader();
        Runnable work = () -> ThreadUtils.sleep(1);
        var front = ThreadUtils.frontThread(false, work);
        var daemon = ThreadUtils.daemonThread(false, work);
        var factory = ThreadUtils.daemonThreadFactory(loader);
        for (Thread t : List.of(front, daemon, factory.newThread(work))) {
            t.start();
            t.join();
            System.out.println(Arrays.asList(t.isDaemon(), ThreadUtils.isTerminated(t)));
        }
        var pool = ThreadUtils.frontFixedThreadPool(loader, 1);
        try {
            System.out.println(pool.submit(() -> Thread.currentThread().isDaemon()).get());
        } finally {
            pool.shutdown();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ThreadKinds
```

```text
[false, true]
[true, true]
[true, true]
false
```

## 方法参考 {#api}

### 创建和启动 {#api-creation-and-startup}

工厂可统一名称和上下文类加载器。直接创建线程的重载含启动选项，避免对已启动的线程再次调用 start。sleep 的时间单位由所选重载决定。

<details>
<summary>ThreadUtils 的 14 个方法签名</summary>

`net.hasor.cobble.concurrent.ThreadUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ThreadUtils.daemonThread(boolean, Callable)` | `run, runnable` | `Thread` |
| `ThreadUtils.daemonThread(boolean, Runnable)` | `run, runnable` | `Thread` |
| `ThreadUtils.daemonThread(boolean, ClassLoader, Callable)` | `run, loader, runnable` | `Thread` |
| `ThreadUtils.daemonThread(boolean, ClassLoader, Runnable)` | `run, loader, runnable` | `Thread` |
| `ThreadUtils.daemonThreadFactory(ClassLoader)` | `loader` | `ThreadFactory` |
| `ThreadUtils.daemonThreadFactory(ClassLoader, String)` | `loader, nameTemplate` | `ThreadFactory` |
| `ThreadUtils.frontThread(boolean, Callable)` | `run, runnable` | `Thread` |
| `ThreadUtils.frontThread(boolean, Runnable)` | `run, runnable` | `Thread` |
| `ThreadUtils.frontThread(boolean, ClassLoader, Callable)` | `run, loader, runnable` | `Thread` |
| `ThreadUtils.frontThread(boolean, ClassLoader, Runnable)` | `run, loader, runnable` | `Thread` |
| `ThreadUtils.isTerminated(Thread)` | `thread` | `boolean` |
| `ThreadUtils.sleep(long)` | `intervalMillis` | `void` |
| `ThreadUtils.sleep(long, TimeUnit)` | `interval, timeUnit` | `void` |
| `ThreadUtils.threadFactory(ClassLoader, String, boolean)` | `loader, nameTemplate, isDaemon` | `ThreadFactory` |

</details>

## 延伸阅读 {#related}

- [创建固定线程池](thread-pool.md)
- [等待异步结果](concurrency.md)
- [注册完成回调](future-callbacks.md)
