---
slug: /guides/date-zone
sidebar_position: 2
title: "Extract time zones · DateTimeUtils"
sidebar_label: "Extract time zones"
description: "Use extractZone to inspect the zone suffix of a timestamp. Compare input with and without an offset. Extracting the suffix does not convert the instant."
keywords: ["Cobble", "Java 17", "Basic utilities", "Date and time", "Extract time zones", "cobble-lang", "DateTimeUtils", "extractZone"]
---

## Run the example {#example}

Save the class as `src/main/java/DateZoneDemo.java`.

```java
import net.hasor.cobble.time.DateTimeUtils;

public class DateZoneDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(DateTimeUtils.extractZone("2025-05-01T12:00:00+08:00"));
        System.out.println("[" + DateTimeUtils.extractZone("2025-05-01T12:00:00") + "]");
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DateZoneDemo
```

## Reading the result {#result}

```text
+08:00
[]
```

Compare input with and without an offset. Extracting the suffix does not convert the instant.

## Method reference {#api}

### Zone suffix {#api-zone-suffix}

Extraction returns a suffix. Parse the time and offset into a temporal value before displaying the instant in another zone.

`net.hasor.cobble.time.DateTimeUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DateTimeUtils.extractZone(String)` | `datetime` | `String` |

## Related guides {#related}

- [Parse a date pattern](date-format.md)
- [Shift calendar dates](date-time.md)
- [Shift clock time](time-offset.md)
