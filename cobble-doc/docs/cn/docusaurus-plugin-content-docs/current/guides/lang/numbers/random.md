---
slug: /guides/random
sidebar_position: 10
title: "生成随机数 · RandomUtils"
sidebar_label: "生成随机数"
description: "用 RandomUtils 生成整数、字节数组和十进制数。通过边界、数组长度和小数位上限验证随机结果，并说明尾零对 scale 的影响。"
keywords: ["Cobble", "Java 17", "基础工具", "数值", "生成随机数", "cobble-lang", "RandomUtils", "nextInt", "随机样本的约束", "nextBoolean", "nextLong"]
---

## 运行示例 {#example}

保存为 `src/main/java/RandomDemo.java`。

```java
import net.hasor.cobble.RandomUtils;

public class RandomDemo {
    public static void main(String[] args) throws Exception {
        int roll = RandomUtils.nextInt(1, 6);
        System.out.println(roll >= 1 && roll <= 6);
        System.out.println(RandomUtils.nextInt(4, 4));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RandomDemo
```

## 结果说明 {#result}

```text
true
4
```

测试时检查取值范围，避免断言某次随机结果。

## 随机样本的约束 {#sample-types}

随机值每次都可能变化。检查样本的类型、长度和数值边界，避免依赖某次抽样的具体值。调用 `nextDecimal(5, 2)` 后，末尾的零会被移除，因此只检查小数位不超过两位。

保存为 `src/main/java/SampleTypes.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.RandomUtils;

public class SampleTypes {
    public static void main(String[] args) throws Exception {
        Boolean enabled = RandomUtils.nextBoolean();
        Long id = RandomUtils.nextLong();
        System.out.println(Arrays.asList(enabled != null, id != null, RandomUtils.nextBytes(8).length));
        System.out.println(Arrays.asList(
                Double.isFinite(RandomUtils.nextDouble()), Float.isFinite(RandomUtils.nextFloat())));
        var n = RandomUtils.nextBigInteger(1, 10);
        System.out.println(n.signum() > 0 && n.intValue() <= 10);
        System.out.println(RandomUtils.nextDecimal(5, 2).scale() <= 2);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SampleTypes
```

```text
[true, true, 8]
[true, true]
true
true
```

## 方法参考 {#api}

### 区间和精度 {#api-range-and-precision}

按目标类型选择方法。整数边界可以命中，字节数组重载可新建或填充已有数组。生成十进制值时要区分有效位数和小数位数。

<details>
<summary>RandomUtils 的 14 个方法签名</summary>

`net.hasor.cobble.RandomUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `RandomUtils.nextBigInteger(Number, Number)` | `startInclusive, endInclusive` | `BigInteger` |
| `RandomUtils.nextBoolean()` | — | `boolean` |
| `RandomUtils.nextBytes(byte[])` | `b` | `void` |
| `RandomUtils.nextBytes(int)` | `count` | `byte[]` |
| `RandomUtils.nextDecimal(Integer, Integer)` | `precision, scale` | `BigDecimal` |
| `RandomUtils.nextDecimal(Number, Number, Integer)` | `startInclusive, endInclusive, scale` | `BigDecimal` |
| `RandomUtils.nextDouble()` | — | `double` |
| `RandomUtils.nextDouble(double, double)` | `startInclusive, endInclusive` | `double` |
| `RandomUtils.nextFloat()` | — | `float` |
| `RandomUtils.nextFloat(float, float)` | `startInclusive, endInclusive` | `float` |
| `RandomUtils.nextInt()` | — | `int` |
| `RandomUtils.nextInt(int, int)` | `startInclusive, endInclusive` | `int` |
| `RandomUtils.nextLong()` | — | `long` |
| `RandomUtils.nextLong(long, long)` | `startInclusive, endInclusive` | `long` |

</details>

## 延伸阅读 {#related}

- [按权重抽取](ratio.md)
- [判断数字文本](numcheck.md)
- [创建数值对象](numparse.md)
