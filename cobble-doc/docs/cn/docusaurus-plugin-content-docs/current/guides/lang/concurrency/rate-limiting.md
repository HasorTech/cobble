---
slug: /guides/rate-limiting
sidebar_position: 7
title: "限制请求速率"
description: "Cobble QoSBucket · 速率为每秒两个令牌、峰值为二、刷新窗口为一秒时，连续三次检查会耗尽初始令牌。每次成功检查都会消耗一个令牌。"
keywords: ["Cobble", "Java 17", "基础工具", "并发", "限制请求速率", "cobble-lang", "QoSBucket", "check", "限流参数检查", "getRate", "getPeak"]
---

## 运行示例 {#example}

保存为 `src/main/java/RateLimitingDemo.java`。

```java
import net.hasor.cobble.concurrent.QoSBucket;

public class RateLimitingDemo {
    public static void main(String[] args) throws Exception {
        var bucket = new QoSBucket(2, 2, 1000);
        System.out.println(bucket.check());
        System.out.println(bucket.check());
        System.out.println(bucket.check());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RateLimitingDemo
```

## 结果说明 {#result}

```text
true
true
false
```

每次成功检查都会消耗一个令牌。

## 限流参数检查 {#bucket-settings}

初始化后先检查速率、峰值和时间窗口，再读取校验结果。此处只检查配置，不依赖请求到达时间。

保存为 `src/main/java/BucketSettings.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.concurrent.QoSBucket;

public class BucketSettings {
    public static void main(String[] args) throws Exception {
        var bucket = new QoSBucket(2, 4, 1000);
        System.out.println(Arrays.asList(bucket.getRate(), bucket.getPeak(), bucket.getTimeWindow()));
        System.out.println(Arrays.asList(bucket.validate(), !bucket.toString().isEmpty()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BucketSettings
```

```text
[2, 4, 1000]
[true, true]
```

## 方法参考 {#api}

### 速率和峰值 {#api-rate-and-peak}

检查当前速率、峰值和时间窗口。成功的 check 会消耗可用额度，避免为了打印日志而重复检查。

`net.hasor.cobble.concurrent.QoSBucket`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `QoSBucket.check()` | — | `boolean` |
| `QoSBucket.getPeak()` | — | `int` |
| `QoSBucket.getRate()` | — | `int` |
| `QoSBucket.getTimeWindow()` | — | `int` |
| `QoSBucket.toString()` | — | `String` |
| `QoSBucket.tryAcquire()` | — | `long` |
| `QoSBucket.validate()` | — | `boolean` |

## 延伸阅读 {#related}

- [处理异步背压](../event-bus/event-backpressure.md)
- [调度延时任务](timer.md)
- [创建线程工厂](thread-factory.md)
