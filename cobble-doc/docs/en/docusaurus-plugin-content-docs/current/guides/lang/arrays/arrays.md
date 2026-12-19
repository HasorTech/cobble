---
slug: /guides/arrays
sidebar_position: 1
title: "Locate an element · ArrayUtils"
sidebar_label: "Locate an element"
description: "Cobble ArrayUtils · Use indexOf for the first occurrence and lastIndexOf for the last. Check for -1 before using a missing index to access the array."
keywords: ["Cobble", "Java 17", "Basic utilities", "Arrays", "Locate an element", "cobble-lang", "ArrayUtils", "indexOf", "lastIndexOf", "Boxing array elements", "isNotEmpty", "contains"]
---

## Run the example {#example}

Save the class as `src/main/java/ArraysDemo.java`.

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

## Reading the result {#result}

```text
0
2
-1
```

Check for -1 before using a missing index to access the array.

## Boxing array elements {#box-elements}

Test for a nonempty array and a matching element before boxing.

Save as `src/main/java/BoxElements.java`.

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

## Method reference {#api}

### Direction and start position {#api-direction-and-start-position}

Use contains for a membership test. An explicit startIndex controls where the forward or reverse scan begins. Tolerance overloads accept an error margin.

<details>
<summary>ArrayUtils · 50 signatures</summary>

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Check for empty arrays](array-empty.md)
- [Append elements](array-add.md)
- [Remove elements](array-remove.md)
