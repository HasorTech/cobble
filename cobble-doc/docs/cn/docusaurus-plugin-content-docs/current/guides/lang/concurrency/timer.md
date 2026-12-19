---
slug: /guides/timer
sidebar_position: 6
title: "调度延时任务 · HashedWheelTimer"
sidebar_label: "调度延时任务"
description: "Cobble HashedWheelTimer · newTimeout 返回可取消的任务句柄。先取消长延时任务，再用计数器等待短任务完成，最后停止时间轮释放工作线程。"
keywords: ["Cobble", "Java 17", "基础工具", "并发", "调度延时任务", "cobble-lang", "HashedWheelTimer", "newTimeout", "cancel", "countDown", "await", "定时任务状态", "Timer", "start"]
---

## 运行示例 {#example}

保存为 `src/main/java/TimerDemo.java`。

```java
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.hasor.cobble.concurrent.timer.HashedWheelTimer;

public class TimerDemo {
    public static void main(String[] args) throws Exception {
        var timer = new HashedWheelTimer(10, TimeUnit.MILLISECONDS);
        var done = new CountDownLatch(1);
        try {
            var later = timer.newTimeout(t -> System.out.println("late"), 1, TimeUnit.MINUTES);
            System.out.println(later.cancel());
            timer.newTimeout(t -> done.countDown(), 20, TimeUnit.MILLISECONDS);
            System.out.println(done.await(5, TimeUnit.SECONDS));
        } finally {
            timer.stop();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TimerDemo
```

## 结果说明 {#result}

```text
true
true
```

先取消长延时任务，再用计数器等待短任务完成，最后停止时间轮释放工作线程。

## 定时任务状态 {#timeout-state}

保留一个远期任务检查归属和取消状态，再等待另一个短期任务到期。退出前停止时间轮。

保存为 `src/main/java/TimeoutState.java`。

```java
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.hasor.cobble.concurrent.timer.HashedWheelTimer;
import net.hasor.cobble.concurrent.timer.Timer;
import net.hasor.cobble.concurrent.timer.TimerTask;

public class TimeoutState {
    public static void main(String[] args) throws Exception {
        var wheel = new HashedWheelTimer(10, TimeUnit.MILLISECONDS);
        Timer timer = wheel;
        try {
            wheel.start();
            TimerTask job = t -> System.out.println("late");
            var later = timer.newTimeout(job, 1, TimeUnit.MINUTES);
            System.out.println(Arrays.asList(
                    later.timer() == timer, later.task() == job, wheel.pendingTimeouts() > 0));
            later.cancel();
            System.out.println(Arrays.asList(later.isCancelled(), later.isExpired()));
            var latch = new CountDownLatch(1);
            var soon = timer.newTimeout(t -> latch.countDown(), 20, TimeUnit.MILLISECONDS);
            System.out.println(Arrays.asList(latch.await(3, TimeUnit.SECONDS), soon.isExpired()));
        } finally {
            timer.stop();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TimeoutState
```

```text
[true, true, true]
[true, false]
[true, true]
```

## 方法参考 {#api}

### 任务句柄 {#api-task-handles}

newTimeout 的时间单位和延迟需要成对给出。保存返回的 Timeout 供撤销和状态查询。停止定时器时处理尚未执行的任务。

`net.hasor.cobble.concurrent.timer.Timeout`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Timeout.cancel()` | — | `boolean` |
| `Timeout.isCancelled()` | — | `boolean` |
| `Timeout.isExpired()` | — | `boolean` |
| `Timeout.task()` | — | `TimerTask` |
| `Timeout.timer()` | — | `Timer` |

`net.hasor.cobble.concurrent.timer.HashedWheelTimer`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `HashedWheelTimer.newTimeout(TimerTask, long, TimeUnit)` | `task, delay, unit` | `Timeout` |
| `HashedWheelTimer.pendingTimeouts()` | — | `long` |
| `HashedWheelTimer.start()` | — | `void` |
| `HashedWheelTimer.stop()` | — | `Set<Timeout>` |

`net.hasor.cobble.concurrent.timer.Timer`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Timer.newTimeout(TimerTask, long, TimeUnit)` | `task, delay, unit` | `Timeout` |
| `Timer.stop()` | — | `Set<Timeout>` |

`net.hasor.cobble.concurrent.timer.TimerTask`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TimerTask.run(Timeout)` | `timeout` | `void` |

## 延伸阅读 {#related}

- [限制请求速率](rate-limiting.md)
- [创建线程工厂](thread-factory.md)
- [创建固定线程池](thread-pool.md)
