---
slug: /guides/date-format
sidebar_position: 1
title: "Parse a date pattern · DateTimeFormat"
sidebar_label: "Parse a date pattern"
description: "Cobble DateTimeFormat · Parse a hyphenated date with WKF_DATE10 and format it as a compact file name with WKF_DATE8. A leap day checks that the calendar date survives."
keywords: ["Cobble", "Java 17", "Basic utilities", "Date and time", "Parse a date pattern", "cobble-lang", "DateTimeFormat", "parse", "format", "Select a format by name", "valueOfCode", "toPattern"]
---

## Run the example {#example}

Save the class as `src/main/java/DateFormatDemo.java`.

```java
import java.time.LocalDate;
import net.hasor.cobble.time.DateTimeFormat;

public class DateFormatDemo {
    public static void main(String[] args) throws Exception {
        var format = DateTimeFormat.WKF_DATE10;
        LocalDate day = LocalDate.from(format.parse("2024-02-29"));
        System.out.println(DateTimeFormat.WKF_DATE8.format(day));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DateFormatDemo
```

## Reading the result {#result}

```text
20240229
```

A leap day checks that the calendar date survives.

## Select a format by name {#format-by-name}

Resolve a configured enum name before formatting a date. Handle unknown names separately.

Save as `src/main/java/FormatByName.java`.

```java
import java.time.LocalDate;
import net.hasor.cobble.time.DateTimeFormat;

public class FormatByName {
    public static void main(String[] args) throws Exception {
        var fmt = DateTimeFormat.valueOfCode("wkf_date10");
        System.out.println(fmt.toPattern().format(LocalDate.of(2024, 2, 29)));
        System.out.println(DateTimeFormat.valueOfCode("unknown") == null);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FormatByName
```

```text
2024-02-29
true
```

## Method reference {#api}

### Patterns and temporal values {#api-patterns-and-temporal-values}

Select an enum entry by code. parse returns a TemporalAccessor, so make sure the chosen pattern supplies the fields you intend to read.

`net.hasor.cobble.time.DateTimeFormat`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DateTimeFormat.format(Date)` | `date` | `String` |
| `DateTimeFormat.format(TemporalAccessor)` | `temporal` | `String` |
| `DateTimeFormat.parse(CharSequence)` | `text` | `TemporalAccessor` |
| `DateTimeFormat.toPattern()` | — | `DateTimeFormatter` |
| `DateTimeFormat.valueOfCode(String)` | `code` | `DateTimeFormat` |
| `DateTimeFormat.valueOfCode(String, int)` | `code, fraction` | `DateTimeFormat` |

## Related guides {#related}

- [Extract time zones](date-zone.md)
- [Shift calendar dates](date-time.md)
- [Shift clock time](time-offset.md)
