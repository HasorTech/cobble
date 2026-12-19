---
slug: /guides/array-slice
sidebar_position: 7
title: "截取子数组 · ArrayUtils"
sidebar_label: "截取子数组"
description: "Cobble ArrayUtils · 使用 subarray 截取窗口时包含起点，排除终点。终点超过数组长度时，结果只包含剩余元素。"
keywords: ["Cobble", "Java 17", "基础工具", "数组", "截取子数组", "cobble-lang", "ArrayUtils", "subarray", "clone", "reverse", "toMap", "get"]
---

## 运行示例 {#example}

保存为 `src/main/java/ArraySliceDemo.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ArrayUtils;

public class ArraySliceDemo {
    public static void main(String[] args) throws Exception {
        int[] a = {0, 1, 2, 3};
        System.out.println(Arrays.toString(ArrayUtils.subarray(a, 1, 3)));
        System.out.println(Arrays.toString(ArrayUtils.subarray(a, 2, 9)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArraySliceDemo
```

## 结果说明 {#result}

```text
[1, 2]
[2, 3]
```

终点超过数组长度时，结果只包含剩余元素。

## 键值对转为映射 {#mapping}

二维数组的每一行都可以提供一个键和一个值。

保存为 `src/main/java/ArraySliceMappingExample.java`。

```java
import net.hasor.cobble.ArrayUtils;

public class ArraySliceMappingExample {
    public static void main(String[] args) throws Exception {
        String[][] rows = {{"port", "80"}, {"port", "8080"}};
        System.out.println(ArrayUtils.toMap(rows).get("port"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArraySliceMappingExample
```

```text
8080
```

toMap 取每行的前两项作为键和值。相同的键只保留最后写入的值。

## 原地反转和复制 {#reverse}

要保留原数组的顺序，先用 clone 复制，再对副本调用 reverse。

保存为 `src/main/java/ArraySliceReverseExample.java`。

```java
import net.hasor.cobble.ArrayUtils;

public class ArraySliceReverseExample {
    public static void main(String[] args) throws Exception {
        int[] a = {1, 2, 3};
        int[] b = ArrayUtils.clone(a);
        ArrayUtils.reverse(b);
        System.out.println(java.util.Arrays.toString(a));
        System.out.println(java.util.Arrays.toString(b));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArraySliceReverseExample
```

```text
[1, 2, 3]
[3, 2, 1]
```

reverse 直接改动传入的数组。对象数组的副本仍然引用原有元素。

## 方法参考 {#api}

### 范围和副本 {#api-slices-and-copies}

subarray 接受左闭右开的下标范围。clone 复制整个数组，reverse 改变传入数组本身。引用数组的副本仍共享元素。

<details>
<summary>ArrayUtils 的 28 个方法签名</summary>

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ArrayUtils.clone(Object[])` | `array` | `Object[]` |
| `ArrayUtils.clone(String[])` | `array` | `String[]` |
| `ArrayUtils.clone(boolean[])` | `array` | `boolean[]` |
| `ArrayUtils.clone(byte[])` | `array` | `byte[]` |
| `ArrayUtils.clone(char[])` | `array` | `char[]` |
| `ArrayUtils.clone(double[])` | `array` | `double[]` |
| `ArrayUtils.clone(float[])` | `array` | `float[]` |
| `ArrayUtils.clone(int[])` | `array` | `int[]` |
| `ArrayUtils.clone(long[])` | `array` | `long[]` |
| `ArrayUtils.clone(short[])` | `array` | `short[]` |
| `ArrayUtils.reverse(Object[])` | `array` | `void` |
| `ArrayUtils.reverse(boolean[])` | `array` | `void` |
| `ArrayUtils.reverse(byte[])` | `array` | `void` |
| `ArrayUtils.reverse(char[])` | `array` | `void` |
| `ArrayUtils.reverse(double[])` | `array` | `void` |
| `ArrayUtils.reverse(float[])` | `array` | `void` |
| `ArrayUtils.reverse(int[])` | `array` | `void` |
| `ArrayUtils.reverse(long[])` | `array` | `void` |
| `ArrayUtils.reverse(short[])` | `array` | `void` |
| `ArrayUtils.subarray(Object[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `Object[]` |
| `ArrayUtils.subarray(boolean[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `boolean[]` |
| `ArrayUtils.subarray(byte[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `byte[]` |
| `ArrayUtils.subarray(char[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `char[]` |
| `ArrayUtils.subarray(double[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `double[]` |
| `ArrayUtils.subarray(float[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `float[]` |
| `ArrayUtils.subarray(int[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `int[]` |
| `ArrayUtils.subarray(long[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `long[]` |
| `ArrayUtils.subarray(short[], int, int)` | `array, startIndexInclusive, endIndexExclusive` | `short[]` |

</details>

### 键值对 {#api-key-and-value-pairs}

每一项可以是 Map.Entry 或至少含两个元素的数组。数组前两项依次用作键和值。

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ArrayUtils.toMap(Object[])` | `array` | `Map` |

## 延伸阅读 {#related}

- [追加元素](array-add.md)
- [移除元素](array-remove.md)
- [定位元素](arrays.md)
