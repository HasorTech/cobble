---
slug: /guides/time-convert
sidebar_position: 4
title: "Convert Java time types · DateTimeUtils"
sidebar_label: "Convert Java time types"
description: "Distinguish wall-clock fields from an offset when using LocalDateTime and OffsetDateTime. Compare the original timestamp with its local date and time."
keywords: ["Cobble", "Java 17", "cobble-lang", "Date and time", "Convert Java time types", "DateTimeUtils", "safeToOffsetDateTime", "safeToLocalDateTime"]
---

## Run the example {#example}

Save as `src/main/java/TimeConvertGuide.java`.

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

## Output {#result}

```text
2024-01-01T12:00+08:00
2024-01-01T12:00
```

## Method reference {#api}

### Local and offset values {#api-local-and-offset-values}

A local date-time carries no offset. Preserve the source offset when the original instant must be reconstructed.

`net.hasor.cobble.time.DateTimeUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DateTimeUtils.safeToLocalDateTime(Object)` | `value` | `LocalDateTime` |
| `DateTimeUtils.safeToOffsetDateTime(Object)` | `value` | `OffsetDateTime` |
| `DateTimeUtils.safeToOffsetDateTime(Object, String)` | `value, defaultZone` | `OffsetDateTime` |

## Related guides {#related}

- [Extract time fields](time-parts.md)
- [Date and time](index.md)
