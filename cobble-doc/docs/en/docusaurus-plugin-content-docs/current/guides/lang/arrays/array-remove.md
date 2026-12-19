---
slug: /guides/array-remove
sidebar_position: 6
title: "Remove elements · ArrayUtils"
sidebar_label: "Remove elements"
description: "Cobble ArrayUtils · An integer may denote a position or a value. remove deletes index one while removeElement removes the first occurrence of the value one."
keywords: ["Cobble", "Java 17", "Basic utilities", "Arrays", "Remove elements", "cobble-lang", "ArrayUtils", "remove", "removeElement"]
---

## Run the example {#example}

Save the class as `src/main/java/ArrayRemoveDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ArrayUtils;

public class ArrayRemoveDemo {
    public static void main(String[] args) throws Exception {
        int[] ids = {1, 9, 1};
        System.out.println(Arrays.toString(ArrayUtils.remove(ids, 1)));
        System.out.println(Arrays.toString(ArrayUtils.removeElement(ids, 1)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArrayRemoveDemo
```

## Reading the result {#result}

```text
[1, 1]
[9, 1]
```

remove deletes index one while removeElement removes the first occurrence of the value one.

## Method reference {#api}

### Index versus value {#api-index-versus-value}

remove takes an index and removeElement selects the first matching value. Keep the returned array after each removal.

<details>
<summary>ArrayUtils · 18 signatures</summary>

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ArrayUtils.remove(Object[], int)` | `array, index` | `Object[]` |
| `ArrayUtils.remove(boolean[], int)` | `array, index` | `boolean[]` |
| `ArrayUtils.remove(byte[], int)` | `array, index` | `byte[]` |
| `ArrayUtils.remove(char[], int)` | `array, index` | `char[]` |
| `ArrayUtils.remove(double[], int)` | `array, index` | `double[]` |
| `ArrayUtils.remove(float[], int)` | `array, index` | `float[]` |
| `ArrayUtils.remove(int[], int)` | `array, index` | `int[]` |
| `ArrayUtils.remove(long[], int)` | `array, index` | `long[]` |
| `ArrayUtils.remove(short[], int)` | `array, index` | `short[]` |
| `ArrayUtils.removeElement(Object[], Object)` | `array, element` | `Object[]` |
| `ArrayUtils.removeElement(boolean[], boolean)` | `array, element` | `boolean[]` |
| `ArrayUtils.removeElement(byte[], byte)` | `array, element` | `byte[]` |
| `ArrayUtils.removeElement(char[], char)` | `array, element` | `char[]` |
| `ArrayUtils.removeElement(double[], double)` | `array, element` | `double[]` |
| `ArrayUtils.removeElement(float[], float)` | `array, element` | `float[]` |
| `ArrayUtils.removeElement(int[], int)` | `array, element` | `int[]` |
| `ArrayUtils.removeElement(long[], long)` | `array, element` | `long[]` |
| `ArrayUtils.removeElement(short[], short)` | `array, element` | `short[]` |

</details>

## Related guides {#related}

- [Append elements](array-add.md)
- [Slice an array](array-slice.md)
- [Locate an element](arrays.md)
