---
slug: /guides/date-format
sidebar_position: 1
title: "按格式解析日期 · DateTimeFormat"
sidebar_label: "按格式解析日期"
description: "Cobble DateTimeFormat · 先按带连字符的 WKF_DATE10 解析日期，再用 WKF_DATE8 生成紧凑文件名。闰日可以检查月份和日期是否保留。"
keywords: ["Cobble", "Java 17", "基础工具", "时间", "按格式解析日期", "cobble-lang", "DateTimeFormat", "parse", "format", "按枚举名取格式", "valueOfCode", "toPattern"]
---

## 运行示例 {#example}

保存为 `src/main/java/DateFormatDemo.java`。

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

## 结果说明 {#result}

```text
20240229
```

闰日可以检查月份和日期是否保留。

## 按枚举名取格式 {#format-by-name}

配置中保存枚举名时先查格式，再将格式器用于日期输出。未知名称需单独处理。

保存为 `src/main/java/FormatByName.java`。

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

## 方法参考 {#api}

### 格式和时间对象 {#api-patterns-and-temporal-values}

valueOfCode 根据格式代码取得枚举项。parse 返回 TemporalAccessor，读取日期或时间之前确保输入模板包含对应字段。

`net.hasor.cobble.time.DateTimeFormat`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DateTimeFormat.format(Date)` | `date` | `String` |
| `DateTimeFormat.format(TemporalAccessor)` | `temporal` | `String` |
| `DateTimeFormat.parse(CharSequence)` | `text` | `TemporalAccessor` |
| `DateTimeFormat.toPattern()` | — | `DateTimeFormatter` |
| `DateTimeFormat.valueOfCode(String)` | `code` | `DateTimeFormat` |
| `DateTimeFormat.valueOfCode(String, int)` | `code, fraction` | `DateTimeFormat` |

## 延伸阅读 {#related}

- [提取时区](date-zone.md)
- [按日历单位偏移](date-time.md)
- [按时间单位偏移](time-offset.md)
