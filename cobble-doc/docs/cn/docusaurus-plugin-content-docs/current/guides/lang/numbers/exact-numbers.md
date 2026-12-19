---
slug: /guides/exact-numbers
sidebar_position: 4
title: "高精度数值 · NumberUtils"
sidebar_label: "高精度数值"
description: "金额和大整数可直接从原始文本构造，避免先转成 double。createUnsignedLong 还能把带符号 long 的位模式解释成无符号整数。"
keywords: ["Cobble", "Java 17", "cobble-lang", "数值", "高精度数值", "NumberUtils", "createBigDecimal", "createBigInteger", "createUnsignedLong"]
---

## 运行示例 {#example}

保存为 `src/main/java/ExactNumbersGuide.java`。

```java
import net.hasor.cobble.NumberUtils;

public class ExactNumbersGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.createBigDecimal("19.90").toPlainString());
        System.out.println(NumberUtils.createBigInteger("9223372036854775808"));
        System.out.println(NumberUtils.createUnsignedLong(-1L));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ExactNumbersGuide
```

## 运行结果 {#result}

```text
19.90
9223372036854775808
18446744073709551615
```

## 方法参考 {#api}

### 大数和无符号数 {#api-large-and-unsigned-values}

BigInteger 表示任意精度整数，BigDecimal 保留十进制精度。传给 createUnsignedLong 的负数会按无符号位模式解释。

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.createBigDecimal(String)` | `val` | `BigDecimal` |
| `NumberUtils.createBigInteger(String)` | `val` | `BigInteger` |
| `NumberUtils.createUnsignedLong(long)` | `value` | `BigInteger` |

## 延伸阅读 {#related}

- [创建数值对象](numparse.md)
- [数值](index.md)
