---
slug: /guides/date-zone
sidebar_position: 2
title: "提取时区 · DateTimeUtils"
sidebar_label: "提取时区"
description: "Cobble DateTimeUtils · extractZone 用来提取时间文本中的时区后缀。比较带偏移量和无偏移量的输入，提取后缀不会换算时刻。"
keywords: ["Cobble", "Java 17", "基础工具", "时间", "提取时区", "cobble-lang", "DateTimeUtils", "extractZone"]
---

## 运行示例 {#example}

保存为 `src/main/java/DateZoneDemo.java`。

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

## 结果说明 {#result}

```text
+08:00
[]
```

比较带偏移量和无偏移量的输入，提取后缀不会换算时刻。

## 方法参考 {#api}

### 时区后缀 {#api-zone-suffix}

该方法提取文本后缀。按另一时区显示同一个时刻时，需要先把时间和偏移量解析成时间对象。

`net.hasor.cobble.time.DateTimeUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DateTimeUtils.extractZone(String)` | `datetime` | `String` |

## 延伸阅读 {#related}

- [按格式解析日期](date-format.md)
- [按日历单位偏移](date-time.md)
- [按时间单位偏移](time-offset.md)
