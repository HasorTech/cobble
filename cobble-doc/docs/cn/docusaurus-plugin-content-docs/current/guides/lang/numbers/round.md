---
slug: /guides/round
sidebar_position: 7
title: "数值舍入 · NumberUtils"
sidebar_label: "数值舍入"
description: "Cobble NumberUtils · 保留零位小数时，roundDown 向零截断。roundHalfEven 在恰好居中时选择偶数，正负数都适用。"
keywords: ["Cobble", "Java 17", "基础工具", "数值", "数值舍入", "cobble-lang", "NumberUtils", "roundDown", "roundHalfEven", "数值和展示文本", "round", "toPlainString"]
---

## 运行示例 {#example}

保存为 `src/main/java/RoundDemo.java`。

```java
import net.hasor.cobble.NumberUtils;

public class RoundDemo {
    public static void main(String[] args) throws Exception {
        for (double n : new double[]{2.5, 3.5, -3.5}) {
            System.out.println(NumberUtils.roundDown(n, 0) + " / " + NumberUtils.roundHalfEven(n, 0));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RoundDemo
```

## 结果说明 {#result}

```text
2 / 2
4 / 4
-4 / -4
```

roundHalfEven 在恰好居中时选择偶数，正负数都适用。

## 数值和展示文本 {#rounded-price}

同一笔金额分别用于后续计算和页面展示。观察保留两位时末尾的零。

保存为 `src/main/java/RoundedPrice.java`。

```java
import net.hasor.cobble.NumberUtils;

public class RoundedPrice {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.round(3.1, 2).toPlainString());
        System.out.println(NumberUtils.roundStr(3.1, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RoundedPrice
```

```text
3.10
3.10
```

## 方法参考 {#api}

### 舍入方式 {#api-rounding-modes}

roundDown 向零截断，roundHalfEven 在两侧等距时保留偶数末位。用于进一步运算时保留数值结果，仅在需要文本输出时使用 roundStr。

<details>
<summary>NumberUtils 的 14 个方法签名</summary>

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.round(BigDecimal, int)` | `number, scale` | `BigDecimal` |
| `NumberUtils.round(String, int)` | `numberStr, scale` | `BigDecimal` |
| `NumberUtils.round(double, int)` | `v, scale` | `BigDecimal` |
| `NumberUtils.round(BigDecimal, int, RoundingMode)` | `number, scale, roundingMode` | `BigDecimal` |
| `NumberUtils.round(String, int, RoundingMode)` | `numberStr, scale, roundingMode` | `BigDecimal` |
| `NumberUtils.round(double, int, RoundingMode)` | `v, scale, roundingMode` | `BigDecimal` |
| `NumberUtils.roundDown(BigDecimal, int)` | `value, scale` | `BigDecimal` |
| `NumberUtils.roundDown(Number, int)` | `number, scale` | `BigDecimal` |
| `NumberUtils.roundHalfEven(BigDecimal, int)` | `value, scale` | `BigDecimal` |
| `NumberUtils.roundHalfEven(Number, int)` | `number, scale` | `BigDecimal` |
| `NumberUtils.roundStr(String, int)` | `numberStr, scale` | `String` |
| `NumberUtils.roundStr(double, int)` | `v, scale` | `String` |
| `NumberUtils.roundStr(String, int, RoundingMode)` | `numberStr, scale, roundingMode` | `String` |
| `NumberUtils.roundStr(double, int, RoundingMode)` | `v, scale, roundingMode` | `String` |

</details>

## 延伸阅读 {#related}

- [混合类型运算](math.md)
- [判断区间交集](range-tuple.md)
- [判断数字文本](numcheck.md)
