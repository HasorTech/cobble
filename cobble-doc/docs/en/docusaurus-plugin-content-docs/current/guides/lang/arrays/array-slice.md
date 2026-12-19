---
slug: /guides/array-slice
sidebar_position: 7
title: "Slice an array · ArrayUtils"
sidebar_label: "Slice an array"
description: "Cobble ArrayUtils · subarray includes the start and excludes the end. If the requested end exceeds the array length, the slice contains only the remaining elements."
keywords: ["Cobble", "Java 17", "Basic utilities", "Arrays", "Slice an array", "cobble-lang", "ArrayUtils", "subarray", "clone", "reverse", "toMap", "get"]
---

## Run the example {#example}

Save the class as `src/main/java/ArraySliceDemo.java`.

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

## Reading the result {#result}

```text
[1, 2]
[2, 3]
```

If the requested end exceeds the array length, the slice contains only the remaining elements.

## Turn pairs into a map {#mapping}

Each row of a two-dimensional array can supply one key and one value.

Save as `src/main/java/ArraySliceMappingExample.java`.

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

toMap uses the first two entries of each row. Later rows replace earlier values for the same key.

## Reversal and copying {#reverse}

Use clone before reverse to preserve the original order.

Save as `src/main/java/ArraySliceReverseExample.java`.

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

The reversal changes the supplied array in place. Copies of object arrays still reference the original elements.

## Method reference {#api}

### Slices and copies {#api-slices-and-copies}

subarray uses a half-open range. clone copies the array and reverse changes it in place. Copies of reference arrays still share their elements.

<details>
<summary>ArrayUtils · 28 signatures</summary>

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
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

### Key and value pairs {#api-key-and-value-pairs}

Each entry can be a Map.Entry or an array of at least two elements. The first two elements supply the key and value.

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ArrayUtils.toMap(Object[])` | `array` | `Map` |

## Related guides {#related}

- [Append elements](array-add.md)
- [Remove elements](array-remove.md)
- [Locate an element](arrays.md)
