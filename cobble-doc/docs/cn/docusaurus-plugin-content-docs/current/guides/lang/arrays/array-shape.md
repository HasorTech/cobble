---
slug: /guides/array-shape
sidebar_position: 3
title: "数组类型和长度 · ArrayUtils"
sidebar_label: "数组类型和长度"
description: "比较两列数据之前，先确认列长和元素类型。isSameLength 只检查长度，isSameType 比较数组的运行时类型。"
keywords: ["Cobble", "Java 17", "cobble-lang", "数组", "数组类型和长度", "ArrayUtils", "getLength", "isSameLength", "isSameType"]
---

## 运行示例 {#example}

保存为 `src/main/java/ArrayShapeGuide.java`。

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

## 运行结果 {#result}

```text
2
true
false
```

## 方法参考 {#api}

### 长度和运行时类型 {#api-length-and-runtime-type}

getLength 可以统一读取不同数组的长度。isSameLength 选择相同基本类型或两个引用数组的重载，isSameType 则检查运行时类型。

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [判断空数组](array-empty.md)
- [数组](index.md)
