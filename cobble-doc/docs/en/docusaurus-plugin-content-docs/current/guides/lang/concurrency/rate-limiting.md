---
slug: /guides/rate-limiting
sidebar_position: 7
title: "Limit request rates · QoSBucket"
sidebar_label: "Limit request rates"
description: "Set a rate of two tokens per second, a peak of two and a one-second refresh window. Three immediate checks exhaust the initial allowance. Each success consumes a token."
keywords: ["Cobble", "Java 17", "Basic utilities", "Concurrency", "Limit request rates", "cobble-lang", "QoSBucket", "check", "Inspecting rate limits", "getRate", "getPeak"]
---

## Run the example {#example}

Save the class as `src/main/java/RateLimitingDemo.java`.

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

## Reading the result {#result}

```text
true
true
false
```

Three immediate checks exhaust the initial allowance. Each success consumes a token.

## Inspecting rate limits {#bucket-settings}

Read rate, peak and window before validating the configuration. This check does not depend on request timing.

Save as `src/main/java/BucketSettings.java`.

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

## Method reference {#api}

### Rate and peak {#api-rate-and-peak}

Inspect rate, peak and window together. A successful check spends capacity. Do not call it twice just to log the result.

`net.hasor.cobble.concurrent.QoSBucket`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `QoSBucket.check()` | — | `boolean` |
| `QoSBucket.getPeak()` | — | `int` |
| `QoSBucket.getRate()` | — | `int` |
| `QoSBucket.getTimeWindow()` | — | `int` |
| `QoSBucket.toString()` | — | `String` |
| `QoSBucket.tryAcquire()` | — | `long` |
| `QoSBucket.validate()` | — | `boolean` |

## Related guides {#related}

- [Handle backpressure](../event-bus/event-backpressure.md)
- [Schedule delayed tasks](timer.md)
- [Create a thread factory](thread-factory.md)
