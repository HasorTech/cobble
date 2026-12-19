---
slug: /guides/array-empty
sidebar_position: 2
title: "Check for empty arrays · ArrayUtils"
sidebar_label: "Check for empty arrays"
description: "Cobble ArrayUtils · isEmpty checks the reference and length. An array containing one null still has length one. Validate element contents separately."
keywords: ["Cobble", "Java 17", "Basic utilities", "Arrays", "Check for empty arrays", "cobble-lang", "ArrayUtils", "isEmpty"]
---

## Run the example {#example}

Save the class as `src/main/java/ArrayEmptyDemo.java`.

```java
import net.hasor.cobble.ArrayUtils;

public class ArrayEmptyDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(ArrayUtils.isEmpty((String[]) null));
        System.out.println(ArrayUtils.isEmpty(new int[0]));
        System.out.println(ArrayUtils.isEmpty(new String[]{null}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArrayEmptyDemo
```

## Reading the result {#result}

```text
true
true
false
```

An array containing one null still has length one. Validate element contents separately.

## Method reference {#api}

### Empty arrays {#api-empty-arrays}

Both null and zero length count as empty. A reference array containing one null still has a slot, so validate its contents separately.

<details>
<summary>ArrayUtils · 18 signatures</summary>

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ArrayUtils.isEmpty(Object[])` | `array` | `boolean` |
| `ArrayUtils.isEmpty(boolean[])` | `array` | `boolean` |
| `ArrayUtils.isEmpty(byte[])` | `array` | `boolean` |
| `ArrayUtils.isEmpty(char[])` | `array` | `boolean` |
| `ArrayUtils.isEmpty(double[])` | `array` | `boolean` |
| `ArrayUtils.isEmpty(float[])` | `array` | `boolean` |
| `ArrayUtils.isEmpty(int[])` | `array` | `boolean` |
| `ArrayUtils.isEmpty(long[])` | `array` | `boolean` |
| `ArrayUtils.isEmpty(short[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(Object[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(boolean[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(byte[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(char[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(double[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(float[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(int[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(long[])` | `array` | `boolean` |
| `ArrayUtils.isNotEmpty(short[])` | `array` | `boolean` |

</details>

## Related guides {#related}

- [Locate an element](arrays.md)
- [Append elements](array-add.md)
- [Remove elements](array-remove.md)
