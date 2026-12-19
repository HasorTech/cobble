---
slug: /guides/timer
sidebar_position: 6
title: "Schedule delayed tasks · HashedWheelTimer"
sidebar_label: "Schedule delayed tasks"
description: "Cobble HashedWheelTimer · newTimeout returns a cancellable handle. Cancel the distant task, await the shorter task with a latch and stop the timer to release its worker."
keywords: ["Cobble", "Java 17", "Basic utilities", "Concurrency", "Schedule delayed tasks", "cobble-lang", "HashedWheelTimer", "newTimeout", "cancel", "countDown", "await", "Timeout states", "Timer", "start"]
---

## Run the example {#example}

Save the class as `src/main/java/TimerDemo.java`.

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

## Reading the result {#result}

```text
true
true
```

Cancel the distant task, await the shorter task with a latch and stop the timer to release its worker.

## Timeout states {#timeout-state}

Check ownership and cancellation of a distant task. Wait for a short task to expire and stop the wheel before exiting.

Save as `src/main/java/TimeoutState.java`.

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

## Method reference {#api}

### Task handles {#api-task-handles}

Pass delay and unit together. Keep the Timeout for cancellation and state checks. Account for pending work when stopping the timer.

`net.hasor.cobble.concurrent.timer.Timeout`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Timeout.cancel()` | — | `boolean` |
| `Timeout.isCancelled()` | — | `boolean` |
| `Timeout.isExpired()` | — | `boolean` |
| `Timeout.task()` | — | `TimerTask` |
| `Timeout.timer()` | — | `Timer` |

`net.hasor.cobble.concurrent.timer.HashedWheelTimer`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `HashedWheelTimer.newTimeout(TimerTask, long, TimeUnit)` | `task, delay, unit` | `Timeout` |
| `HashedWheelTimer.pendingTimeouts()` | — | `long` |
| `HashedWheelTimer.start()` | — | `void` |
| `HashedWheelTimer.stop()` | — | `Set<Timeout>` |

`net.hasor.cobble.concurrent.timer.Timer`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Timer.newTimeout(TimerTask, long, TimeUnit)` | `task, delay, unit` | `Timeout` |
| `Timer.stop()` | — | `Set<Timeout>` |

`net.hasor.cobble.concurrent.timer.TimerTask`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TimerTask.run(Timeout)` | `timeout` | `void` |

## Related guides {#related}

- [Limit request rates](rate-limiting.md)
- [Create a thread factory](thread-factory.md)
- [Create a fixed thread pool](thread-pool.md)
