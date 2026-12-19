---
slug: /guides/convert-format
sidebar_position: 3
title: "Formats and conversion defaults · DateConverter"
sidebar_label: "Formats and conversion defaults"
description: "Set a date pattern and time zone locally. For numeric conversion, choose a fallback outside the valid range so failed input remains distinguishable."
keywords: ["Cobble", "Java 17", "cobble-lang", "Type conversion", "Formats and conversion defaults", "DateConverter", "IntegerConverter", "setPattern", "setTimeZone", "getTimeZone", "convert", "Locale patterns and time zones", "DateTimeConverter", "setLocale", "setUseLocaleFormat"]
---

## Run the example {#example}

Save as `src/main/java/ConvertFormatGuide.java`.

```java
import net.hasor.cobble.convert.convert.DateConverter;
import net.hasor.cobble.convert.convert.IntegerConverter;

public class ConvertFormatGuide {
    public static void main(String[] args) throws Exception {
        var date = new DateConverter();
        date.setPattern("yyyy-MM-dd");
        date.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        Object value = date.convert(java.util.Date.class, "1970-01-01");
        System.out.println(((java.util.Date) value).getTime());
        var number = new IntegerConverter(-1);
        System.out.println(number.convert(Integer.class, "bad"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ConvertFormatGuide
```

## Output {#result}

```text
0
-1
```

## Locale patterns and time zones {#local-patterns}

Set both locales explicitly. Parse dates in UTC and grouped numbers with US separators for consistent results.

Save as `src/main/java/LocalPatterns.java`.

```java
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import net.hasor.cobble.convert.convert.DateConverter;
import net.hasor.cobble.convert.convert.DateTimeConverter;
import net.hasor.cobble.convert.convert.IntegerConverter;
import net.hasor.cobble.convert.convert.NumberConverter;

public class LocalPatterns {
    public static void main(String[] args) throws Exception {
        DateTimeConverter date = new DateConverter();
        date.setLocale(Locale.US);
        date.setUseLocaleFormat(true);
        date.setTimeZone(TimeZone.getTimeZone("UTC"));
        date.setPatterns(new String[]{"yyyy-MM-dd", "yyyy/MM/dd"});
        System.out.println(Arrays.asList(
                date.getLocale(), date.getTimeZone().getID(), Arrays.toString(date.getPatterns())));
        System.out.println(Arrays.asList(
                ((Date) date.convert(Date.class, "1970/01/01")).getTime(), !date.toString().isEmpty()));
        NumberConverter num = new IntegerConverter();
        num.setLocale(Locale.US);
        num.setUseLocaleFormat(true);
        num.setPattern("#,##0");
        System.out.println(Arrays.asList(num.getLocale(), num.getPattern(), num.isAllowDecimals()));
        System.out.println(Arrays.asList(num.convert(Integer.class, "1,024"), !num.toString().isEmpty()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LocalPatterns
```

```text
[en_US, UTC, [yyyy-MM-dd, yyyy/MM/dd]]
[0, true]
[en_US, #,##0, false]
[1024, true]
```

## Method reference {#api}

### Locales and patterns {#api-locales-and-patterns}

Date converters can try several patterns in a chosen zone. Numeric locale affects separators. Keep converters separate when sources use different conventions.

`net.hasor.cobble.convert.convert.DateTimeConverter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DateTimeConverter.convert(Class<?>, Object)` | `type, value` | `Object` |
| `DateTimeConverter.getLocale()` | — | `Locale` |
| `DateTimeConverter.getPatterns()` | — | `String[]` |
| `DateTimeConverter.getTimeZone()` | — | `TimeZone` |
| `DateTimeConverter.setLocale(Locale)` | `locale` | `void` |
| `DateTimeConverter.setPattern(String)` | `pattern` | `void` |
| `DateTimeConverter.setPatterns(String[])` | `patterns` | `void` |
| `DateTimeConverter.setTimeZone(TimeZone)` | `timeZone` | `void` |
| `DateTimeConverter.setUseLocaleFormat(boolean)` | `useLocaleFormat` | `void` |
| `DateTimeConverter.toString()` | — | `String` |

`net.hasor.cobble.convert.convert.NumberConverter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberConverter.getLocale()` | — | `Locale` |
| `NumberConverter.getPattern()` | — | `String` |
| `NumberConverter.isAllowDecimals()` | — | `boolean` |
| `NumberConverter.setLocale(Locale)` | `locale` | `void` |
| `NumberConverter.setPattern(String)` | `pattern` | `void` |
| `NumberConverter.setUseLocaleFormat(boolean)` | `useLocaleFormat` | `void` |
| `NumberConverter.toString()` | — | `String` |

## Related guides {#related}

- [Convert delimited lists](convert-list.md)
- [Type conversion](index.md)
