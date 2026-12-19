---
slug: /guides/arrays
sidebar_position: 1
title: "定位元素 · ArrayUtils"
sidebar_label: "定位元素"
description: "Cobble ArrayUtils · 定位重复编号时，indexOf 从头查找，lastIndexOf 从尾部查找。未找到时返回 -1，不能直接用于访问数组。"
keywords: ["Cobble", "Java 17", "基础工具", "数组", "定位元素", "cobble-lang", "ArrayUtils", "indexOf", "lastIndexOf", "基本类型数组装箱", "isNotEmpty", "contains"]
---

## 运行示例 {#example}

保存为 `src/main/java/ArraysDemo.java`。

```java
import net.hasor.cobble.ArrayUtils;

public class ArraysDemo {
    public static void main(String[] args) throws Exception {
        int[] ids = {4, 2, 4};
        System.out.println(ArrayUtils.indexOf(ids, 4));
        System.out.println(ArrayUtils.lastIndexOf(ids, 4));
        System.out.println(ArrayUtils.indexOf(ids, 9));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArraysDemo
```

## 结果说明 {#result}

```text
0
2
-1
```

未找到时返回 -1，不能直接用于访问数组。

## 基本类型数组装箱 {#box-elements}

检查数组非空和目标值后，再转换为对象数组。

保存为 `src/main/java/BoxElements.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ArrayUtils;

public class BoxElements {
    public static void main(String[] args) throws Exception {
        int[] a = {1, 2};
        System.out.println(Arrays.asList(
                ArrayUtils.isNotEmpty(a), ArrayUtils.contains(a, 2),
                Arrays.toString(ArrayUtils.safeToObject(a))));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BoxElements
```

```text
[true, true, [1, 2]]
```

## 方法参考 {#api}

### 查找方向和起点 {#api-direction-and-start-position}

只判断存在性用 contains。带 startIndex 的重载从指定位置向前或向后找。浮点容差重载还接受允许的误差范围。

<details>
<summary>ArrayUtils 的 50 个方法签名</summary>

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ArrayUtils.contains(Object[], Object)` | `array, objectToFind` | `boolean` |
| `ArrayUtils.contains(boolean[], boolean)` | `array, valueToFind` | `boolean` |
| `ArrayUtils.contains(byte[], byte)` | `array, valueToFind` | `boolean` |
| `ArrayUtils.contains(char[], char)` | `array, valueToFind` | `boolean` |
| `ArrayUtils.contains(double[], double)` | `array, valueToFind` | `boolean` |
| `ArrayUtils.contains(float[], float)` | `array, valueToFind` | `boolean` |
| `ArrayUtils.contains(int[], int)` | `array, valueToFind` | `boolean` |
| `ArrayUtils.contains(long[], long)` | `array, valueToFind` | `boolean` |
| `ArrayUtils.contains(short[], short)` | `array, valueToFind` | `boolean` |
| `ArrayUtils.contains(double[], double, double)` | `array, valueToFind, tolerance` | `boolean` |
| `ArrayUtils.indexOf(Object[], Object)` | `array, objectToFind` | `int` |
| `ArrayUtils.indexOf(boolean[], boolean)` | `array, valueToFind` | `int` |
| `ArrayUtils.indexOf(byte[], byte)` | `array, valueToFind` | `int` |
| `ArrayUtils.indexOf(char[], char)` | `array, valueToFind` | `int` |
| `ArrayUtils.indexOf(double[], double)` | `array, valueToFind` | `int` |
| `ArrayUtils.indexOf(float[], float)` | `array, valueToFind` | `int` |
| `ArrayUtils.indexOf(int[], int)` | `array, valueToFind` | `int` |
| `ArrayUtils.indexOf(long[], long)` | `array, valueToFind` | `int` |
| `ArrayUtils.indexOf(short[], short)` | `array, valueToFind` | `int` |
| `ArrayUtils.indexOf(Object[], Object, int)` | `array, objectToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(boolean[], boolean, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(byte[], byte, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(char[], char, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(double[], double, double)` | `array, valueToFind, tolerance` | `int` |
| `ArrayUtils.indexOf(double[], double, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(float[], float, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(int[], int, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(long[], long, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(short[], short, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.indexOf(double[], double, int, double)` | `array, valueToFind, startIndex, tolerance` | `int` |
| `ArrayUtils.lastIndexOf(Object[], Object)` | `array, objectToFind` | `int` |
| `ArrayUtils.lastIndexOf(boolean[], boolean)` | `array, valueToFind` | `int` |
| `ArrayUtils.lastIndexOf(byte[], byte)` | `array, valueToFind` | `int` |
| `ArrayUtils.lastIndexOf(char[], char)` | `array, valueToFind` | `int` |
| `ArrayUtils.lastIndexOf(double[], double)` | `array, valueToFind` | `int` |
| `ArrayUtils.lastIndexOf(float[], float)` | `array, valueToFind` | `int` |
| `ArrayUtils.lastIndexOf(int[], int)` | `array, valueToFind` | `int` |
| `ArrayUtils.lastIndexOf(long[], long)` | `array, valueToFind` | `int` |
| `ArrayUtils.lastIndexOf(short[], short)` | `array, valueToFind` | `int` |
| `ArrayUtils.lastIndexOf(Object[], Object, int)` | `array, objectToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(boolean[], boolean, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(byte[], byte, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(char[], char, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(double[], double, double)` | `array, valueToFind, tolerance` | `int` |
| `ArrayUtils.lastIndexOf(double[], double, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(float[], float, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(int[], int, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(long[], long, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(short[], short, int)` | `array, valueToFind, startIndex` | `int` |
| `ArrayUtils.lastIndexOf(double[], double, int, double)` | `array, valueToFind, startIndex, tolerance` | `int` |

</details>

## 延伸阅读 {#related}

- [判断空数组](array-empty.md)
- [追加元素](array-add.md)
- [移除元素](array-remove.md)
