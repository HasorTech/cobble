---
slug: /guides/array-null
sidebar_position: 4
title: "空数组归一化 · ArrayUtils"
sidebar_label: "空数组归一化"
description: "可选数组参数进入业务逻辑时，可以用 nullToEmpty 统一成零长度数组。clearNull 则清除已有对象数组中的空元素，保留空字符串。"
keywords: ["Cobble", "Java 17", "cobble-lang", "数组", "空数组归一化", "ArrayUtils", "nullToEmpty", "clearNull"]
---

## 运行示例 {#example}

保存为 `src/main/java/ArrayNullGuide.java`。

```java
import net.hasor.cobble.ArrayUtils;

public class ArrayNullGuide {
    public static void main(String[] args) throws Exception {
        String[] names = null;
        System.out.println(ArrayUtils.nullToEmpty(names).length);
        String[] values = {"a", null, ""};
        System.out.println(ArrayUtils.clearNull(values).length);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArrayNullGuide
```

## 运行结果 {#result}

```text
0
2
```

## 方法参考 {#api}

### 过滤空引用 {#api-removing-null-references}

清除对象数组中的空引用时保留其他元素的相对顺序。空串和数值零仍会保留。

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ArrayUtils.clearNull(Object[])` | `arr` | `Object[]` |

### 保留数组类型 {#api-preserving-the-array-type}

选择与目标类型一致的重载。直接传入 null 可能产生重载歧义，使用声明好类型的数组变量。

<details>
<summary>ArrayUtils 的 18 个方法签名</summary>

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ArrayUtils.nullToEmpty(Boolean[])` | `array` | `Boolean[]` |
| `ArrayUtils.nullToEmpty(Byte[])` | `array` | `Byte[]` |
| `ArrayUtils.nullToEmpty(Character[])` | `array` | `Character[]` |
| `ArrayUtils.nullToEmpty(Double[])` | `array` | `Double[]` |
| `ArrayUtils.nullToEmpty(Float[])` | `array` | `Float[]` |
| `ArrayUtils.nullToEmpty(Integer[])` | `array` | `Integer[]` |
| `ArrayUtils.nullToEmpty(Long[])` | `array` | `Long[]` |
| `ArrayUtils.nullToEmpty(Object[])` | `array` | `Object[]` |
| `ArrayUtils.nullToEmpty(Short[])` | `array` | `Short[]` |
| `ArrayUtils.nullToEmpty(String[])` | `array` | `String[]` |
| `ArrayUtils.nullToEmpty(boolean[])` | `array` | `boolean[]` |
| `ArrayUtils.nullToEmpty(byte[])` | `array` | `byte[]` |
| `ArrayUtils.nullToEmpty(char[])` | `array` | `char[]` |
| `ArrayUtils.nullToEmpty(double[])` | `array` | `double[]` |
| `ArrayUtils.nullToEmpty(float[])` | `array` | `float[]` |
| `ArrayUtils.nullToEmpty(int[])` | `array` | `int[]` |
| `ArrayUtils.nullToEmpty(long[])` | `array` | `long[]` |
| `ArrayUtils.nullToEmpty(short[])` | `array` | `short[]` |

</details>

## 延伸阅读 {#related}

- [数组类型和长度](array-shape.md)
- [数组](index.md)
