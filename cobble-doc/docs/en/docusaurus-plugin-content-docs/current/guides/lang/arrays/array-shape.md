---
slug: /guides/array-shape
sidebar_position: 3
title: "Compare array shapes · ArrayUtils"
sidebar_label: "Compare array shapes"
description: "Before combining two columns, check both their lengths and runtime array types. Two arrays of the same length can hold different element types."
keywords: ["Cobble", "Java 17", "cobble-lang", "Arrays", "Compare array shapes", "ArrayUtils", "getLength", "isSameLength", "isSameType"]
---

## Run the example {#example}

Save as `src/main/java/ArrayShapeGuide.java`.

```java
import net.hasor.cobble.ArrayUtils;

public class ArrayShapeGuide {
    public static void main(String[] args) throws Exception {
        Integer[] a = {1, 2};
        Long[] b = {1L, 2L};
        System.out.println(ArrayUtils.getLength(a));
        System.out.println(ArrayUtils.isSameLength(a, b));
        System.out.println(ArrayUtils.isSameType(a, b));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArrayShapeGuide
```

## Output {#result}

```text
2
true
false
```

## Method reference {#api}

### Length and runtime type {#api-length-and-runtime-type}

Use getLength across array types. Select matching primitive arrays or two reference arrays for isSameLength. Use isSameType to check the actual array classes.

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ArrayUtils.getLength(Object)` | `array` | `int` |
| `ArrayUtils.isSameLength(Object[], Object[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameLength(boolean[], boolean[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameLength(byte[], byte[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameLength(char[], char[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameLength(double[], double[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameLength(float[], float[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameLength(int[], int[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameLength(long[], long[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameLength(short[], short[])` | `array1, array2` | `boolean` |
| `ArrayUtils.isSameType(Object, Object)` | `array1, array2` | `boolean` |

## Related guides {#related}

- [Check for empty arrays](array-empty.md)
- [Arrays](index.md)
