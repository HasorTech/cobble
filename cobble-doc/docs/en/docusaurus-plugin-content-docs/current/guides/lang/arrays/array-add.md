---
slug: /guides/array-add
sidebar_position: 5
title: "Append elements · ArrayUtils"
sidebar_label: "Append elements"
description: "Cobble ArrayUtils · Append one element with add or several with addAll. Keep the returned array because the original length stays fixed."
keywords: ["Cobble", "Java 17", "Basic utilities", "Arrays", "Append elements", "cobble-lang", "ArrayUtils", "add", "addAll"]
---

## Run the example {#example}

Save the class as `src/main/java/ArrayAddDemo.java`.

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

## Reading the result {#result}

```text
[1, 2, 3, 4]
1
```

Keep the returned array because the original length stays fixed.

## Method reference {#api}

### Insertion position {#api-insertion-position}

Omit the index to append or specify it to insert at a position. addAll concatenates the elements of a second array.

<details>
<summary>ArrayUtils · 28 signatures</summary>

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Remove elements](array-remove.md)
- [Slice an array](array-slice.md)
- [Locate an element](arrays.md)
