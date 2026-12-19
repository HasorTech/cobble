---
slug: /guides/date-time
sidebar_position: 5
title: "按日历单位偏移 · DateTimeUtils"
sidebar_label: "按日历单位偏移"
description: "Cobble DateTimeUtils · 从一月底计算到期日，加一个月和加三十天会得到不同日期。独立示例固定 JVM 默认时区为 UTC，便于复现闰年结果。"
keywords: ["Cobble", "Java 17", "基础工具", "时间", "按日历单位偏移", "cobble-lang", "DateTimeUtils", "parse", "plusMonthDate", "plusDayDate"]
---

## 运行示例 {#example}

保存为 `src/main/java/DateTimeDemo.java`。

```java
import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;
import net.hasor.cobble.time.DateTimeUtils;

public class DateTimeDemo {
    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Date start = Date.from(Instant.parse("2024-01-31T00:00:00Z"));
        System.out.println(DateTimeUtils.plusMonthDate(start, 1).toInstant());
        System.out.println(DateTimeUtils.plusDayDate(start, 30).toInstant());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DateTimeDemo
```

## 结果说明 {#result}

```text
2024-02-29T00:00:00Z
2024-03-01T00:00:00Z
```

独立示例固定 JVM 默认时区为 UTC，便于复现闰年结果。

## 方法参考 {#api}

### 日历偏移 {#api-calendar-shifts}

月份和年份按日历移动，月末结果可能落在目标月最后一天。用负数计算过去的日期。

`net.hasor.cobble.time.DateTimeUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DateTimeUtils.plusDayDate(Date, int)` | `date, sec` | `Date` |
| `DateTimeUtils.plusMonthDate(Date, int)` | `date, sec` | `Date` |
| `DateTimeUtils.plusYearDate(Date, int)` | `date, sec` | `Date` |

## 延伸阅读 {#related}

- [按时间单位偏移](time-offset.md)
- [按格式解析日期](date-format.md)
- [提取时区](date-zone.md)
