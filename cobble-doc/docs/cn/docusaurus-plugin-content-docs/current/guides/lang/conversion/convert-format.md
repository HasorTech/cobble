---
slug: /guides/convert-format
sidebar_position: 3
title: "转换格式和默认值 · DateConverter"
sidebar_label: "转换格式和默认值"
description: "用日期转换器指定输入模板和时区。数字转换器可以配置错误回退值，区分输入失败和转换成功的做法是选取业务范围以外的值。"
keywords: ["Cobble", "Java 17", "cobble-lang", "类型转换", "转换格式和默认值", "DateConverter", "IntegerConverter", "setPattern", "setTimeZone", "getTimeZone", "convert", "区域格式和时区", "DateTimeConverter", "setLocale", "setUseLocaleFormat"]
---

## 运行示例 {#example}

保存为 `src/main/java/ConvertFormatGuide.java`。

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

## 运行结果 {#result}

```text
0
-1
```

## 区域格式和时区 {#local-patterns}

给日期和数字转换器显式设置区域。日期使用 UTC，数字按美国分组符解析，避免依赖运行机器的默认值。

保存为 `src/main/java/LocalPatterns.java`。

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

## 方法参考 {#api}

### 区域和模板 {#api-locales-and-patterns}

日期可按多个模板解析并指定时区。数字转换器的区域设置影响小数点和分组符。不同来源的格式不同，使用独立转换器可避免串用配置。

`net.hasor.cobble.convert.convert.DateTimeConverter`

| 方法签名 | 参数名 | 返回类型 |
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

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberConverter.getLocale()` | — | `Locale` |
| `NumberConverter.getPattern()` | — | `String` |
| `NumberConverter.isAllowDecimals()` | — | `boolean` |
| `NumberConverter.setLocale(Locale)` | `locale` | `void` |
| `NumberConverter.setPattern(String)` | `pattern` | `void` |
| `NumberConverter.setUseLocaleFormat(boolean)` | `useLocaleFormat` | `void` |
| `NumberConverter.toString()` | — | `String` |

## 延伸阅读 {#related}

- [转换分隔列表](convert-list.md)
- [类型转换](index.md)
