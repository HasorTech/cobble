---
slug: /guides/time-convert
sidebar_position: 4
title: "转换 Java 时间类型 · DateTimeUtils"
sidebar_label: "转换 Java 时间类型"
description: "在 LocalDateTime 与 OffsetDateTime 之间转换时要区分本地钟面值和偏移量。示例保留原始带偏移时间，并对比去掉偏移后的字段。"
keywords: ["Cobble", "Java 17", "cobble-lang", "时间", "转换 Java 时间类型", "DateTimeUtils", "safeToOffsetDateTime", "safeToLocalDateTime"]
---

## 运行示例 {#example}

保存为 `src/main/java/TimeConvertGuide.java`。

```java
import net.hasor.cobble.time.DateTimeUtils;

public class TimeConvertGuide {
    public static void main(String[] args) throws Exception {
        var t = java.time.OffsetDateTime.parse("2024-01-01T12:00:00+08:00");
        System.out.println(DateTimeUtils.safeToOffsetDateTime(t));
        System.out.println(DateTimeUtils.safeToLocalDateTime(t));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TimeConvertGuide
```

## 运行结果 {#result}

```text
2024-01-01T12:00+08:00
2024-01-01T12:00
```

## 方法参考 {#api}

### 本地和偏移时间 {#api-local-and-offset-values}

本地日期时间不含偏移量。后续还要还原时刻时应保留原始偏移，避免依赖运行机器的默认时区。

`net.hasor.cobble.time.DateTimeUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DateTimeUtils.safeToLocalDateTime(Object)` | `value` | `LocalDateTime` |
| `DateTimeUtils.safeToOffsetDateTime(Object)` | `value` | `OffsetDateTime` |
| `DateTimeUtils.safeToOffsetDateTime(Object, String)` | `value, defaultZone` | `OffsetDateTime` |

## 延伸阅读 {#related}

- [拆分时间字段](time-parts.md)
- [时间](index.md)
