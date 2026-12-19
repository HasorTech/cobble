---
slug: /guides/array-remove
sidebar_position: 6
title: "移除元素 · ArrayUtils"
sidebar_label: "移除元素"
description: "Cobble ArrayUtils · 整数数组里数字既可以表示下标也可以表示值。remove 删除下标 1 的元素，removeElement 删除第一个值为 1 的元素。"
keywords: ["Cobble", "Java 17", "基础工具", "数组", "移除元素", "cobble-lang", "ArrayUtils", "remove", "removeElement"]
---

## 运行示例 {#example}

保存为 `src/main/java/ArrayRemoveDemo.java`。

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

## 结果说明 {#result}

```text
[1, 1]
[9, 1]
```

remove 删除下标 1 的元素，removeElement 删除第一个值为 1 的元素。

## 方法参考 {#api}

### 下标和值 {#api-index-versus-value}

remove 按位置删除，removeElement 只删除首个匹配值。需要删除重复项时注意每次操作都会返回结果数组。

<details>
<summary>ArrayUtils 的 18 个方法签名</summary>

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [追加元素](array-add.md)
- [截取子数组](array-slice.md)
- [定位元素](arrays.md)
