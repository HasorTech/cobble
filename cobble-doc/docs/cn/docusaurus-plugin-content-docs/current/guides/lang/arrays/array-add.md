---
slug: /guides/array-add
sidebar_position: 5
title: "追加元素 · ArrayUtils"
sidebar_label: "追加元素"
description: "Cobble ArrayUtils · 用 add 追加单个元素，用 addAll 追加一批。接收返回的新数组，原数组长度不会随调用改变。"
keywords: ["Cobble", "Java 17", "基础工具", "数组", "追加元素", "cobble-lang", "ArrayUtils", "add", "addAll"]
---

## 运行示例 {#example}

保存为 `src/main/java/ArrayAddDemo.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ArrayUtils;

public class ArrayAddDemo {
    public static void main(String[] args) throws Exception {
        int[] a = {1};
        int[] b = ArrayUtils.add(a, 2);
        System.out.println(Arrays.toString(ArrayUtils.addAll(b, new int[]{3, 4})));
        System.out.println(a.length);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArrayAddDemo
```

## 结果说明 {#result}

```text
[1, 2, 3, 4]
1
```

接收返回的新数组，原数组长度不会随调用改变。

## 方法参考 {#api}

### 插入位置 {#api-insertion-position}

省略下标时追加到末尾，传入 index 时在该位置插入。addAll 把第二个数组作为一批元素接在第一个数组后面。

<details>
<summary>ArrayUtils 的 28 个方法签名</summary>

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ArrayUtils.add(T[], T)` | `array, element` | `T[]` |
| `ArrayUtils.add(boolean[], boolean)` | `array, element` | `boolean[]` |
| `ArrayUtils.add(byte[], byte)` | `array, element` | `byte[]` |
| `ArrayUtils.add(char[], char)` | `array, element` | `char[]` |
| `ArrayUtils.add(double[], double)` | `array, element` | `double[]` |
| `ArrayUtils.add(float[], float)` | `array, element` | `float[]` |
| `ArrayUtils.add(int[], int)` | `array, element` | `int[]` |
| `ArrayUtils.add(long[], long)` | `array, element` | `long[]` |
| `ArrayUtils.add(short[], short)` | `array, element` | `short[]` |
| `ArrayUtils.add(Object[], int, Object)` | `array, index, element` | `Object[]` |
| `ArrayUtils.add(boolean[], int, boolean)` | `array, index, element` | `boolean[]` |
| `ArrayUtils.add(byte[], int, byte)` | `array, index, element` | `byte[]` |
| `ArrayUtils.add(char[], int, char)` | `array, index, element` | `char[]` |
| `ArrayUtils.add(double[], int, double)` | `array, index, element` | `double[]` |
| `ArrayUtils.add(float[], int, float)` | `array, index, element` | `float[]` |
| `ArrayUtils.add(int[], int, int)` | `array, index, element` | `int[]` |
| `ArrayUtils.add(long[], int, long)` | `array, index, element` | `long[]` |
| `ArrayUtils.add(short[], int, short)` | `array, index, element` | `short[]` |
| `ArrayUtils.addAll(Object[], Object[])` | `array1, array2` | `Object[]` |
| `ArrayUtils.addAll(String[], String[])` | `array1, array2` | `String[]` |
| `ArrayUtils.addAll(boolean[], boolean[])` | `array1, array2` | `boolean[]` |
| `ArrayUtils.addAll(byte[], byte[])` | `array1, array2` | `byte[]` |
| `ArrayUtils.addAll(char[], char[])` | `array1, array2` | `char[]` |
| `ArrayUtils.addAll(double[], double[])` | `array1, array2` | `double[]` |
| `ArrayUtils.addAll(float[], float[])` | `array1, array2` | `float[]` |
| `ArrayUtils.addAll(int[], int[])` | `array1, array2` | `int[]` |
| `ArrayUtils.addAll(long[], long[])` | `array1, array2` | `long[]` |
| `ArrayUtils.addAll(short[], short[])` | `array1, array2` | `short[]` |

</details>

## 延伸阅读 {#related}

- [移除元素](array-remove.md)
- [截取子数组](array-slice.md)
- [定位元素](arrays.md)
