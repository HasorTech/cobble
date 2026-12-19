---
slug: /guides/object-hash
sidebar_position: 2
title: "比较对象和数组哈希 · ObjectUtils"
sidebar_label: "比较对象和数组哈希"
description: "比较可空对象时，equals 可以处理空引用。对内容相同但实例不同的数组，用 nullSafeHashCode 检查按内容计算的哈希。"
keywords: ["Cobble", "Java 17", "cobble-lang", "对象", "比较对象和数组哈希", "ObjectUtils", "equals", "compare", "nullSafeHashCode", "值和对象标识", "notEqual", "hashCode"]
---

## 运行示例 {#example}

保存为 `src/main/java/ObjectHashGuide.java`。

```java
import net.hasor.cobble.ObjectUtils;

public class ObjectHashGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(ObjectUtils.equals(null, null));
        System.out.println(ObjectUtils.compare(2, 3) < 0);
        int a = ObjectUtils.nullSafeHashCode(new int[]{1, 2});
        int b = ObjectUtils.nullSafeHashCode(new int[]{1, 2});
        System.out.println(a == b);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ObjectHashGuide
```

## 运行结果 {#result}

```text
true
true
true
```

## 值和对象标识 {#object-label}

同值字符串具有相同散列值。对象标识文本用于诊断，具体内容随实例变化。

保存为 `src/main/java/ObjectLabel.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ObjectUtils;

public class ObjectLabel {
    public static void main(String[] args) throws Exception {
        String a = new String("id");
        System.out.println(Arrays.asList(
                ObjectUtils.notEqual(a, "id"), ObjectUtils.hashCode(a) == ObjectUtils.hashCode("id")));
        System.out.println(Arrays.asList(
                ObjectUtils.toString(a), ObjectUtils.identityToString(a).contains("@")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ObjectLabel
```

```text
[false, true]
[id, true]
```

## 方法参考 {#api}

### 相等性和排序 {#api-equality-and-ordering}

compare 的布尔选项确定 null 排在前还是后。对不同基本类型数组使用匹配的哈希重载，哈希相同仍然需要检查相等性。

<details>
<summary>ObjectUtils 的 17 个方法签名</summary>

`net.hasor.cobble.ObjectUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ObjectUtils.compare(Comparable, Comparable)` | `c1, c2` | `int` |
| `ObjectUtils.compare(Comparable, Comparable, boolean)` | `c1, c2, nullGreater` | `int` |
| `ObjectUtils.equals(Object, Object)` | `object1, object2` | `boolean` |
| `ObjectUtils.hashCode(Object)` | `obj` | `int` |
| `ObjectUtils.max(Comparable, Comparable)` | `c1, c2` | `Object` |
| `ObjectUtils.min(Comparable, Comparable)` | `c1, c2` | `Object` |
| `ObjectUtils.notEqual(Object, Object)` | `object1, object2` | `boolean` |
| `ObjectUtils.nullSafeHashCode(Object)` | `obj` | `int` |
| `ObjectUtils.nullSafeHashCode(Object[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(boolean[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(byte[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(char[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(double[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(float[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(int[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(long[])` | `array` | `int` |
| `ObjectUtils.nullSafeHashCode(short[])` | `array` | `int` |

</details>

## 延伸阅读 {#related}

- [处理空对象](values.md)
- [对象](index.md)
