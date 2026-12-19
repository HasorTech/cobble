---
slug: /guides/date-time
sidebar_position: 5
title: "Shift calendar dates · DateTimeUtils"
sidebar_label: "Shift calendar dates"
description: "Starting at the end of January, one calendar month differs from thirty days. The standalone example fixes the JVM default zone to UTC to reproduce the leap-year result."
keywords: ["Cobble", "Java 17", "Basic utilities", "Date and time", "Shift calendar dates", "cobble-lang", "DateTimeUtils", "parse", "plusMonthDate", "plusDayDate"]
---

## Run the example {#example}

Save the class as `src/main/java/DateTimeDemo.java`.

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

## Reading the result {#result}

```text
2024-02-29T00:00:00Z
2024-03-01T00:00:00Z
```

The standalone example fixes the JVM default zone to UTC to reproduce the leap-year result.

## Method reference {#api}

### Calendar shifts {#api-calendar-shifts}

Month and year shifts follow the calendar and may land on the target month’s last day. Use negative offsets for earlier dates.

`net.hasor.cobble.time.DateTimeUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DateTimeUtils.plusDayDate(Date, int)` | `date, sec` | `Date` |
| `DateTimeUtils.plusMonthDate(Date, int)` | `date, sec` | `Date` |
| `DateTimeUtils.plusYearDate(Date, int)` | `date, sec` | `Date` |

## Related guides {#related}

- [Shift clock time](time-offset.md)
- [Parse a date pattern](date-format.md)
- [Extract time zones](date-zone.md)
