---
slug: /guides/math
sidebar_position: 5
title: "混合类型运算 · NumberUtils"
sidebar_label: "混合类型运算"
description: "Cobble NumberUtils · 混合整数和小数时，用 Number 接收 add 的结果，先确认实际类型再做后续乘法，避免提前截断小数。"
keywords: ["Cobble", "Java 17", "基础工具", "数值", "混合类型运算", "cobble-lang", "NumberUtils", "add", "multiply", "gt", "maximum", "跨类型比较和限幅", "subtract", "negate"]
---

## 运行示例 {#example}

保存为 `src/main/java/MathDemo.java`。

```java
import net.hasor.cobble.NumberUtils;

public class MathDemo {
    public static void main(String[] args) throws Exception {
        Number sum = NumberUtils.add(3, 0.5D);
        System.out.println(sum);
        System.out.println(sum.getClass().getSimpleName());
        System.out.println(NumberUtils.multiply(sum, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MathDemo
```

## 结果说明 {#result}

```text
3.5
Double
7.0
```

## 比较数值和取最值 {#compare}

不同类型的数值可以用 gt 比较大小。三个整数取最大值时可以直接调用 maximum。

保存为 `src/main/java/MathCompareExample.java`。

```java
import net.hasor.cobble.NumberUtils;

public class MathCompareExample {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.gt(3.5, 3));
        System.out.println(NumberUtils.maximum(8, 15, 12));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MathCompareExample
```

```text
true
15
```

比较的是数值大小，三个候选值中的最大值为 15。

## 跨类型比较和限幅 {#bounds-check}

将库存扣减结果限制在零到上限之间。比较浮点数和包装数时，分别观察比较符号与等值判断。

保存为 `src/main/java/BoundsCheck.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.NumberUtils;

public class BoundsCheck {
    public static void main(String[] args) throws Exception {
        Number stock = NumberUtils.subtract(4L, 6);
        System.out.println(Arrays.asList(
                stock, NumberUtils.negate(stock), NumberUtils.between(stock.intValue(), 0, 10)));
        System.out.println(Arrays.asList(NumberUtils.minimum(4, 6, 10), NumberUtils.compare(4f, 6f)));
        System.out.println(Arrays.asList(
                NumberUtils.eq(4, 4L), NumberUtils.lt(stock, 0), NumberUtils.lteq(stock, -2),
                NumberUtils.gteq(stock, 0)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BoundsCheck
```

```text
[-2, 2, 0]
[4, -1]
[true, true, true, false]
```

## 方法参考 {#api}

### 基本运算 {#api-arithmetic}

混合数值输入可能导致结果类型变化。保留 Number，最后再转入目标类型，避免过早丢失小数。

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.add(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.multiply(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.negate(Number)` | `obj` | `Number` |
| `NumberUtils.subtract(Number, Number)` | `obj1, obj2` | `Number` |

### 比较和限制范围 {#api-comparison-and-bounds}

gt 等方法返回布尔值。minimum 和 maximum 接收三个候选值。between 返回限制到上下界的数值，若下限大于上限则返回原值。

<details>
<summary>NumberUtils 的 15 个方法签名</summary>

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.between(double, double, double)` | `value, min, max` | `double` |
| `NumberUtils.between(float, float, float)` | `value, min, max` | `float` |
| `NumberUtils.between(int, int, int)` | `value, min, max` | `int` |
| `NumberUtils.between(long, long, long)` | `value, min, max` | `long` |
| `NumberUtils.compare(double, double)` | `lhs, rhs` | `int` |
| `NumberUtils.compare(float, float)` | `lhs, rhs` | `int` |
| `NumberUtils.eq(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.gt(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.gteq(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.lt(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.lteq(Number, Number)` | `obj1, obj2` | `boolean` |
| `NumberUtils.maximum(int, int, int)` | `a, b, c` | `int` |
| `NumberUtils.maximum(long, long, long)` | `a, b, c` | `long` |
| `NumberUtils.minimum(int, int, int)` | `a, b, c` | `int` |
| `NumberUtils.minimum(long, long, long)` | `a, b, c` | `long` |

</details>

## 延伸阅读 {#related}

- [数值舍入](round.md)
- [判断区间交集](range-tuple.md)
- [判断数字文本](numcheck.md)
