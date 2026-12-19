---
slug: /guides/weak-list
sidebar_position: 15
title: "弱引用列表 · WeakArrayList"
sidebar_label: "弱引用列表"
description: "需要通过下标访问对象又不希望集合延长对象寿命时，可以使用 WeakArrayList。示例显式保留强引用，避免把测试结果交给垃圾回收时机。"
keywords: ["Cobble", "Java 17", "cobble-lang", "集合", "弱引用列表", "WeakArrayList", "add", "get", "remove", "size", "容量和清理", "ensureCapacity"]
---

## 运行示例 {#example}

保存为 `src/main/java/WeakListGuide.java`。

```java
import net.hasor.cobble.ref.WeakArrayList;

public class WeakListGuide {
    public static void main(String[] args) throws Exception {
        Object key = new Object();
        var list = new WeakArrayList<Object>();
        list.add(key);
        System.out.println(list.get(0) == key);
        list.remove(0);
        System.out.println(list.size());
        java.lang.ref.Reference.reachabilityFence(key);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeakListGuide
```

## 运行结果 {#result}

```text
true
0
```

## 容量和清理 {#weak-capacity}

预留空间后插入并替换元素。示例使用字符串常量，避免依赖垃圾回收时机。

保存为 `src/main/java/WeakCapacity.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ref.WeakArrayList;

public class WeakCapacity {
    public static void main(String[] args) throws Exception {
        var list = new WeakArrayList<String>();
        list.ensureCapacity(8);
        list.add("a");
        System.out.println(list.set(0, "b"));
        list.trimToSize();
        System.out.println(Arrays.asList(list.expurge(), list.toString()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeakCapacity
```

```text
a
[1, {b}]
```

## 方法参考 {#api}

### 弱引用和容量 {#api-references-and-capacity}

ensureCapacity 和 trimToSize 调整内部存储，无法保证引用对象存活。expurge 清理失效引用，长期使用下标前重新检查范围。

`net.hasor.cobble.ref.WeakArrayList`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `WeakArrayList.add(int, T)` | `index, element` | `void` |
| `WeakArrayList.ensureCapacity(int)` | `minCapacity` | `void` |
| `WeakArrayList.expurge()` | — | `int` |
| `WeakArrayList.get(int)` | `index` | `T` |
| `WeakArrayList.remove(int)` | `index` | `T` |
| `WeakArrayList.set(int, T)` | `index, element` | `T` |
| `WeakArrayList.size()` | — | `int` |
| `WeakArrayList.toString()` | — | `String` |
| `WeakArrayList.trimToSize()` | — | `void` |

## 延伸阅读 {#related}

- [弱引用集合](weak-set.md)
- [集合](index.md)
