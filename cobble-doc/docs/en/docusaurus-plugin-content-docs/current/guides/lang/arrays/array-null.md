---
slug: /guides/array-null
sidebar_position: 4
title: "Normalize null arrays · ArrayUtils"
sidebar_label: "Normalize null arrays"
description: "Normalize an absent argument with nullToEmpty. Remove null elements from an existing array with clearNull while retaining empty strings."
keywords: ["Cobble", "Java 17", "cobble-lang", "Arrays", "Normalize null arrays", "ArrayUtils", "nullToEmpty", "clearNull"]
---

## Run the example {#example}

Save as `src/main/java/ArrayNullGuide.java`.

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

## Output {#result}

```text
0
2
```

## Method reference {#api}

### Removing null references {#api-removing-null-references}

Remove null references while preserving order. Empty strings and numeric zeros remain present.

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ArrayUtils.clearNull(Object[])` | `arr` | `Object[]` |

### Preserving the array type {#api-preserving-the-array-type}

Select the overload matching the destination type. An untyped null can be ambiguous, so pass a typed array variable.

<details>
<summary>ArrayUtils · 18 signatures</summary>

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Compare array shapes](array-shape.md)
- [Arrays](index.md)
