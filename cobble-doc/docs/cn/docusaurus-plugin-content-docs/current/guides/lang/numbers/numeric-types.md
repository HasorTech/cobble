---
slug: /guides/numeric-types
sidebar_position: 2
title: "识别数值类型 · NumberUtils"
sidebar_label: "识别数值类型"
description: "反射读取字段时可以用 isIntType 检查类型声明。原始类型和包装类型都能识别，Long 和 Integer 需要分别判断。"
keywords: ["Cobble", "Java 17", "cobble-lang", "数值", "识别数值类型", "NumberUtils", "isIntType", "数值包装类型", "ByteUtils", "isByteType", "isByteNumber"]
---

## 运行示例 {#example}

保存为 `src/main/java/NumericTypesGuide.java`。

```java
import net.hasor.cobble.NumberUtils;

public class NumericTypesGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.isIntType(int.class));
        System.out.println(NumberUtils.isIntType(Integer.class));
        System.out.println(NumberUtils.isIntType(Long.class));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumericTypesGuide
```

## 运行结果 {#result}

```text
true
true
false
```

## 数值包装类型 {#numeric-kinds}

反射得到的字段类型交给 Type 系列，取出的值交给 Number 系列。最后一行区分布尔、字符和小数。

保存为 `src/main/java/NumericKinds.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ByteUtils;
import net.hasor.cobble.NumberUtils;

public class NumericKinds {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                NumberUtils.isByteType(byte.class), NumberUtils.isByteNumber((byte) 1),
                ByteUtils.isByteType(Byte.class)));
        System.out.println(Arrays.asList(
                NumberUtils.isShortType(Short.class), NumberUtils.isShortNumber((short) 1)));
        System.out.println(Arrays.asList(NumberUtils.isIntegerNumber(2), NumberUtils.getNumericType(2)));
        System.out.println(Arrays.asList(NumberUtils.isLongType(long.class), NumberUtils.isLongNumber(2L)));
        System.out.println(Arrays.asList(
                NumberUtils.isFloatType(Float.class), NumberUtils.isFloatNumber(2f)));
        System.out.println(Arrays.asList(
                NumberUtils.isDoubleType(double.class), NumberUtils.isDoubleNumber(2d)));
        System.out.println(Arrays.asList(
                NumberUtils.isBoolean(true), NumberUtils.isCharacter('2'), NumberUtils.isDecimal(2.5)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumericKinds
```

```text
[true, true, true]
[true, true]
[true, 5]
[true, true]
[true, true]
[true, true]
[true, true, true]
```

## 方法参考 {#api}

### 类型和值 {#api-classes-and-values}

Type 结尾的方法检查 Class，Number 结尾的判别方法检查实例。getNumericType 给出运算使用的类型标记，isDecimal 识别浮点数和 BigDecimal。

<details>
<summary>NumberUtils 的 16 个方法签名</summary>

`net.hasor.cobble.NumberUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumberUtils.getNumericType(Object)` | `value` | `int` |
| `NumberUtils.isBoolean(Object)` | `object` | `boolean` |
| `NumberUtils.isByteNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isByteType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isCharacter(Object)` | `number` | `boolean` |
| `NumberUtils.isDecimal(Number)` | `tester` | `boolean` |
| `NumberUtils.isDoubleNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isDoubleType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isFloatNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isFloatType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isIntegerNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isIntType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isLongNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isLongType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isShortNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isShortType(Class<?>)` | `targetType` | `boolean` |

</details>

## 延伸阅读 {#related}

- [判断数字文本](numcheck.md)
- [数值](index.md)
