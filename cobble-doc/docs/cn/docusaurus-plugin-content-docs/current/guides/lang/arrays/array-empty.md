---
slug: /guides/array-empty
sidebar_position: 2
title: "判断空数组 · ArrayUtils"
sidebar_label: "判断空数组"
description: "Cobble ArrayUtils · isEmpty 只判断引用和长度。只有一个 null 元素的数组长度仍然是 1，校验内容需要另做检查。"
keywords: ["Cobble", "Java 17", "基础工具", "数组", "判断空数组", "cobble-lang", "ArrayUtils", "isEmpty"]
---

## 运行示例 {#example}

保存为 `src/main/java/ArrayEmptyDemo.java`。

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

## 结果说明 {#result}

```text
true
true
false
```

只有一个 null 元素的数组长度仍然是 1，校验内容需要另做检查。

## 方法参考 {#api}

### 空数组判断 {#api-empty-arrays}

空引用和长度为零都视为空。含有一个 null 的引用数组仍有一个位置，不能用空数组判断替代内容校验。

<details>
<summary>ArrayUtils 的 18 个方法签名</summary>

`net.hasor.cobble.ArrayUtils`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [定位元素](arrays.md)
- [追加元素](array-add.md)
- [移除元素](array-remove.md)
