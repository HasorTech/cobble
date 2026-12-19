---
slug: /guides/time-offset
sidebar_position: 6
title: "按时间单位偏移 · DateTimeUtils"
sidebar_label: "按时间单位偏移"
description: "Cobble DateTimeUtils · 从午夜前的同一时刻计算两个偏移。plusMinuteDate 可以跨日，传负数给 plusSecDate 可以向前回退。"
keywords: ["Cobble", "Java 17", "基础工具", "时间", "按时间单位偏移", "cobble-lang", "DateTimeUtils", "parse", "plusMinuteDate", "plusSecDate", "按年和小时偏移", "plusHourDate", "after"]
---

## 运行示例 {#example}

保存为 `src/main/java/TimeOffsetDemo.java`。

```java
import java.time.Instant;
import java.util.Date;
import java.util.TimeZone;
import net.hasor.cobble.time.DateTimeUtils;

public class TimeOffsetDemo {
    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Date start = Date.from(Instant.parse("2024-01-01T23:59:30Z"));
        System.out.println(DateTimeUtils.plusMinuteDate(start, 1).toInstant());
        System.out.println(DateTimeUtils.plusSecDate(start, -30).toInstant());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TimeOffsetDemo
```

## 结果说明 {#result}

```text
2024-01-02T00:00:30Z
2024-01-01T23:59:00Z
```

plusMinuteDate 可以跨日，传负数给 plusSecDate 可以向前回退。

## 按年和小时偏移 {#calendar-steps}

以相同起点分别增加一年和一小时，用先后关系检验结果，避免把一年换算成固定天数。

保存为 `src/main/java/CalendarSteps.java`。

```java
import java.util.Arrays;
import java.util.Date;
import net.hasor.cobble.time.DateTimeUtils;

public class CalendarSteps {
    public static void main(String[] args) throws Exception {
        Date start = new Date(0);
        Date hour = DateTimeUtils.plusHourDate(start, 1);
        System.out.println(Arrays.asList(
                hour.after(start), DateTimeUtils.plusYearDate(start, 1).after(hour)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CalendarSteps
```

```text
[true, true]
```

## 方法参考 {#api}

### 钟表单位 {#api-clock-units}

按小时、分钟和秒选择方法。跨日时比较完整日期时间，避免仅凭小时数判断先后。

`net.hasor.cobble.time.DateTimeUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DateTimeUtils.plusHourDate(Date, int)` | `date, sec` | `Date` |
| `DateTimeUtils.plusMinuteDate(Date, int)` | `date, sec` | `Date` |
| `DateTimeUtils.plusSecDate(Date, int)` | `date, sec` | `Date` |

## 延伸阅读 {#related}

- [按日历单位偏移](date-time.md)
- [按格式解析日期](date-format.md)
- [提取时区](date-zone.md)
