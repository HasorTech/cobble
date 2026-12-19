---
slug: /guides/time-parts
sidebar_position: 3
title: "Extract time fields · DateTimeUtils"
sidebar_label: "Extract time fields"
description: "Inspect date, clock time and fractional seconds separately with DateTimeUtils. The extracted fields are text and do not convert the timestamp to another zone."
keywords: ["Cobble", "Java 17", "cobble-lang", "Date and time", "Extract time fields", "DateTimeUtils", "extractDate", "extractTimeWithoutNano", "extractNano", "Fractional time digits", "extractTime"]
---

## Run the example {#example}

Save as `src/main/java/TimePartsGuide.java`.

```java
import net.hasor.cobble.time.DateTimeUtils;

public class TimePartsGuide {
    public static void main(String[] args) throws Exception {
        String input = "2024-07-09T10:11:12.345";
        System.out.println(DateTimeUtils.extractDate(input));
        System.out.println(DateTimeUtils.extractTimeWithoutNano(input));
        System.out.println(DateTimeUtils.extractNano(input));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TimePartsGuide
```

## Output {#result}

```text
2024-07-09
10:11:12
345
```

## Fractional time digits {#fraction-digits}

Extract the time at second and millisecond precision from one timestamp.

Save as `src/main/java/FractionDigits.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.time.DateTimeUtils;

public class FractionDigits {
    public static void main(String[] args) throws Exception {
        String stamp = "2025-09-08 12:34:56.789";
        System.out.println(Arrays.asList(
                DateTimeUtils.extractTime(stamp, 0), DateTimeUtils.extractTime(stamp, 3)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FractionDigits
```

```text
[12:34:56, 12:34:56.789]
```

## Method reference {#api}

### Timestamp components {#api-timestamp-components}

Choose the required fractional precision. For clock fields without fractional seconds use extractTimeWithoutNano.

`net.hasor.cobble.time.DateTimeUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DateTimeUtils.extractDate(String)` | `datetime` | `String` |
| `DateTimeUtils.extractNano(String)` | `datetime` | `String` |
| `DateTimeUtils.extractTime(String, int)` | `datetime, digits` | `String` |
| `DateTimeUtils.extractTimeWithoutNano(String)` | `datetime` | `String` |

## Related guides {#related}

- [Extract time zones](date-zone.md)
- [Date and time](index.md)
