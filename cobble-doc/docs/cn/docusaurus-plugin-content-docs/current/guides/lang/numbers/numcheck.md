---
slug: /guides/numcheck
sidebar_position: 1
title: "判断数字文本 · NumberUtils"
sidebar_label: "判断数字文本"
description: "Cobble NumberUtils · 区分纯数字编号和允许符号的金额。每行依次输出原文、isDigits 和 isNumber 的判断结果。"
keywords: ["Cobble", "Java 17", "基础工具", "数值", "判断数字文本", "cobble-lang", "NumberUtils", "isDigits", "isNumber"]
---

## 运行示例 {#example}

保存为 `src/main/java/NumcheckDemo.java`。

```java
import java.util.List;
import net.hasor.cobble.NumberUtils;

public class NumcheckDemo {
    public static void main(String[] args) throws Exception {
        for (String s : List.of("12", "-12", "1.5")) {
            System.out.println(s + " " + NumberUtils.isDigits(s) + " " + NumberUtils.isNumber(s));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumcheckDemo
```

## 结果说明 {#result}

```text
12 true true
-12 false true
1.5 false true
```

每行依次输出原文、isDigits 和 isNumber 的判断结果。

## 方法参考 {#api}

### 数字语法 {#api-numeric-syntax}

编号通常只允许逐位数字，金额则可能含符号和小数点。isNumber 接受的写法比纯数字更广，业务格式仍需单独校验。

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.isDigits(String)` | `str` | `boolean` |
| `NumberUtils.isNumber(Object)` | `object` | `boolean` |
| `NumberUtils.isNumber(String)` | `str` | `boolean` |

## 延伸阅读 {#related}

- [创建数值对象](numparse.md)
- [混合类型运算](math.md)
- [数值舍入](round.md)
