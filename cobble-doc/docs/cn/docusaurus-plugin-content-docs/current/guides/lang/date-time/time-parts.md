---
slug: /guides/time-parts
sidebar_position: 3
title: "拆分时间字段 · DateTimeUtils"
sidebar_label: "拆分时间字段"
description: "解析带小数秒的时间戳之前，可用 DateTimeUtils 分别检查日期、时分秒和小数部分。提取结果是文本，不能直接当作已经换算的时间。"
keywords: ["Cobble", "Java 17", "cobble-lang", "时间", "拆分时间字段", "DateTimeUtils", "extractDate", "extractTimeWithoutNano", "extractNano", "时间小数位", "extractTime"]
---

## 运行示例 {#example}

保存为 `src/main/java/TimePartsGuide.java`。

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

## 运行结果 {#result}

```text
2024-07-09
10:11:12
345
```

## 时间小数位 {#fraction-digits}

从同一时间戳中提取时间，比较秒和毫秒精度。

保存为 `src/main/java/FractionDigits.java`。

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

## 方法参考 {#api}

### 时间片段 {#api-timestamp-components}

按需保留小数秒，提取出的片段适合做格式检查。仅取时分秒时使用 extractTimeWithoutNano。

`net.hasor.cobble.time.DateTimeUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DateTimeUtils.extractDate(String)` | `datetime` | `String` |
| `DateTimeUtils.extractNano(String)` | `datetime` | `String` |
| `DateTimeUtils.extractTime(String, int)` | `datetime, digits` | `String` |
| `DateTimeUtils.extractTimeWithoutNano(String)` | `datetime` | `String` |

## 延伸阅读 {#related}

- [提取时区](date-zone.md)
- [时间](index.md)
