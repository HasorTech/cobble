---
slug: /guides/boxing
sidebar_position: 6
title: "Box array elements · ArrayUtils"
sidebar_label: "Box array elements"
description: "Cobble ArrayUtils · Box each int with toObject before passing the array to a collection of Integer values. Handle null elements before using toPrimitive."
keywords: ["Cobble", "Java 17", "Basic utilities", "Type conversion", "Box array elements", "cobble-lang", "ArrayUtils", "toObject", "toPrimitive", "Boxing parameter types", "BeanUtils", "ClassUtils", "toClass", "wrappersToPrimitives"]
---

## Run the example {#example}

Save the class as `src/main/java/BoxingDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ArrayUtils;

public class BoxingDemo {
    public static void main(String[] args) throws Exception {
        int[] ids = {2, 4};
        Integer[] boxed = ArrayUtils.toObject(ids);
        System.out.println(Arrays.asList(boxed));
        System.out.println(Arrays.toString(ArrayUtils.toPrimitive(boxed)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BoxingDemo
```

## Reading the result {#result}

```text
[2, 4]
[2, 4]
```

Handle null elements before using toPrimitive.

## Boxing parameter types {#parameter-types}

Arguments infer wrapper classes. Unbox them before looking up primitive parameters. Compare numeric, boolean and reference defaults.

Save as `src/main/java/ParameterTypes.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.ClassUtils;

public class ParameterTypes {
    public static void main(String[] args) throws Exception {
        var wrappers = ClassUtils.toClass(new Object[]{1, false});
        var primitives = ClassUtils.wrappersToPrimitives(wrappers);
        System.out.println(Arrays.toString(primitives));
        System.out.println(Arrays.toString(ClassUtils.primitivesToWrappers(primitives)));
        System.out.println(Arrays.asList(
                Arrays.toString(BeanUtils.getDefaultValues(primitives)),
                BeanUtils.getDefaultValue(String.class)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ParameterTypes
```

```text
[int, boolean]
[class java.lang.Integer, class java.lang.Boolean]
[[0, false], null]
```

## Method reference {#api}

### Boxing and unboxing {#api-boxing-and-unboxing}

Use toObject to box primitive elements. Handle nulls before unboxing or select an overload with a replacement value.

<details>
<summary>ArrayUtils · 25 signatures</summary>

`net.hasor.cobble.ArrayUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ArrayUtils.safeToObject(Object)` | `value` | `Object[]` |
| `ArrayUtils.toObject(boolean[])` | `array` | `Boolean[]` |
| `ArrayUtils.toObject(byte[])` | `array` | `Byte[]` |
| `ArrayUtils.toObject(char[])` | `array` | `Character[]` |
| `ArrayUtils.toObject(double[])` | `array` | `Double[]` |
| `ArrayUtils.toObject(float[])` | `array` | `Float[]` |
| `ArrayUtils.toObject(int[])` | `array` | `Integer[]` |
| `ArrayUtils.toObject(long[])` | `array` | `Long[]` |
| `ArrayUtils.toObject(short[])` | `array` | `Short[]` |
| `ArrayUtils.toPrimitive(Boolean[])` | `array` | `boolean[]` |
| `ArrayUtils.toPrimitive(Byte[])` | `array` | `byte[]` |
| `ArrayUtils.toPrimitive(Character[])` | `array` | `char[]` |
| `ArrayUtils.toPrimitive(Double[])` | `array` | `double[]` |
| `ArrayUtils.toPrimitive(Float[])` | `array` | `float[]` |
| `ArrayUtils.toPrimitive(Integer[])` | `array` | `int[]` |
| `ArrayUtils.toPrimitive(Long[])` | `array` | `long[]` |
| `ArrayUtils.toPrimitive(Short[])` | `array` | `short[]` |
| `ArrayUtils.toPrimitive(Boolean[], boolean)` | `array, valueForNull` | `boolean[]` |
| `ArrayUtils.toPrimitive(Byte[], byte)` | `array, valueForNull` | `byte[]` |
| `ArrayUtils.toPrimitive(Character[], char)` | `array, valueForNull` | `char[]` |
| `ArrayUtils.toPrimitive(Double[], double)` | `array, valueForNull` | `double[]` |
| `ArrayUtils.toPrimitive(Float[], float)` | `array, valueForNull` | `float[]` |
| `ArrayUtils.toPrimitive(Integer[], int)` | `array, valueForNull` | `int[]` |
| `ArrayUtils.toPrimitive(Long[], long)` | `array, valueForNull` | `long[]` |
| `ArrayUtils.toPrimitive(Short[], short)` | `array, valueForNull` | `short[]` |

</details>

## Related guides {#related}

- [Convert request parameters](type-conversion.md)
- [Convert booleans](bool.md)
- [Register a converter](custom-converter.md)
