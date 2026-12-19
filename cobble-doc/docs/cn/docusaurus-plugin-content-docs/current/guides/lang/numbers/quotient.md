---
slug: /guides/quotient
sidebar_position: 6
title: "除法和余数 · NumberUtils"
sidebar_label: "除法和余数"
description: "把十条数据每三条分一批，整除结果是满批数，余数是最后剩下的条数。两个整数调用 divide 仍然整除。要保留小数，至少传入一个小数并指定精度和舍入规则。"
keywords: ["Cobble", "Java 17", "cobble-lang", "数值", "除法和余数", "NumberUtils", "aliquot", "mod", "divide"]
---

## 运行示例 {#example}

保存为 `src/main/java/QuotientGuide.java`。

```java
import net.hasor.cobble.NumberUtils;

public class QuotientGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.aliquot(10, 3));
        System.out.println(NumberUtils.mod(10, 3));
        System.out.println(NumberUtils.divide(10, 3, 2, java.math.RoundingMode.HALF_UP));
        System.out.println(NumberUtils.divide(new java.math.BigDecimal("10"), 3, 2, java.math.RoundingMode.HALF_UP));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=QuotientGuide
```

## 运行结果 {#result}

```text
3
1
3
3.33
```

## 方法参考 {#api}

### 商和余数 {#api-quotient-and-remainder}

aliquot 用于整除，mod 取得余数。divide 对整数仍执行整数除法。小数分支才使用精度和舍入方式，除数应先检查是否为零。

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.aliquot(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.divide(Number, Number, int, RoundingMode)` | `obj1, obj2, precision, roundingEnum` | `Number` |
| `NumberUtils.mod(Number, Number)` | `obj1, obj2` | `Number` |

## 延伸阅读 {#related}

- [混合类型运算](math.md)
- [数值](index.md)
