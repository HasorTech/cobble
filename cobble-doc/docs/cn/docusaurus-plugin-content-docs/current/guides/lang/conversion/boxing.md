---
slug: /guides/boxing
sidebar_position: 6
title: "数组装箱 · ArrayUtils"
sidebar_label: "数组装箱"
description: "Cobble ArrayUtils · 将 int 数组传给接收 Integer 的集合前，用 toObject 逐个装箱。反向调用 toPrimitive 前要处理元素中的 null。"
keywords: ["Cobble", "Java 17", "基础工具", "类型转换", "数组装箱", "cobble-lang", "ArrayUtils", "toObject", "toPrimitive", "反射参数装箱", "BeanUtils", "ClassUtils", "toClass", "wrappersToPrimitives"]
---

## 运行示例 {#example}

保存为 `src/main/java/BoxingDemo.java`。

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

## 结果说明 {#result}

```text
[2, 4]
[2, 4]
```

反向调用 toPrimitive 前要处理元素中的 null。

## 反射参数装箱 {#parameter-types}

实参推导出包装类，查找基本类型形参前可批量拆箱。检查默认实参中数字、布尔和引用的差异。

保存为 `src/main/java/ParameterTypes.java`。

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

## 方法参考 {#api}

### 装箱和拆箱 {#api-boxing-and-unboxing}

基本类型数组使用 toObject 逐项包装。拆箱前处理空元素，带默认值的重载允许指定替代值。

<details>
<summary>ArrayUtils 的 25 个方法签名</summary>

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [转换请求参数](type-conversion.md)
- [转换布尔值](bool.md)
- [注册自定义转换器](custom-converter.md)
