---
slug: /guides/time-offset
sidebar_position: 6
title: "Shift clock time · DateTimeUtils"
sidebar_label: "Shift clock time"
description: "Cobble DateTimeUtils · Compute two offsets from the same instant just before midnight. plusMinuteDate crosses the date boundary and a negative plusSecDate moves backward."
keywords: ["Cobble", "Java 17", "Basic utilities", "Date and time", "Shift clock time", "cobble-lang", "DateTimeUtils", "parse", "plusMinuteDate", "plusSecDate", "Year and hour offsets", "plusHourDate", "after"]
---

## Run the example {#example}

Save the class as `src/main/java/TimeOffsetDemo.java`.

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

## Reading the result {#result}

```text
2024-01-02T00:00:30Z
2024-01-01T23:59:00Z
```

plusMinuteDate crosses the date boundary and a negative plusSecDate moves backward.

## Year and hour offsets {#calendar-steps}

Add a year and an hour independently. Compare the dates without assuming a fixed number of days per year.

Save as `src/main/java/CalendarSteps.java`.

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

## Method reference {#api}

### Clock units {#api-clock-units}

Select the method matching hours, minutes or seconds. Compare the full timestamp when offsets cross midnight.

`net.hasor.cobble.time.DateTimeUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DateTimeUtils.plusHourDate(Date, int)` | `date, sec` | `Date` |
| `DateTimeUtils.plusMinuteDate(Date, int)` | `date, sec` | `Date` |
| `DateTimeUtils.plusSecDate(Date, int)` | `date, sec` | `Date` |

## Related guides {#related}

- [Shift calendar dates](date-time.md)
- [Parse a date pattern](date-format.md)
- [Extract time zones](date-zone.md)
