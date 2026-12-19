---
slug: /guides/weak-set
sidebar_position: 14
title: "弱引用集合 · WeakHashSet"
sidebar_label: "弱引用集合"
description: "跟踪对象时，用 WeakHashSet 避免仅因登记就延长对象寿命。示例让强引用保持到最后一次查询，便于检验重复添加。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "弱引用集合", "cobble-lang", "WeakHashSet", "add", "reachabilityFence", "弱集合成员"]
---

## 运行示例 {#example}

保存为 `src/main/java/WeakSetDemo.java`。

```java
import java.lang.ref.Reference;
import net.hasor.cobble.ref.WeakHashSet;

public class WeakSetDemo {
    public static void main(String[] args) throws Exception {
        var seen = new WeakHashSet<Object>();
        Object key = new Object();
        System.out.println(seen.add(key));
        System.out.println(seen.add(key));
        System.out.println(seen.contains(key));
        Reference.reachabilityFence(key);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeakSetDemo
```

## 结果说明 {#result}

```text
true
false
true
```

示例让强引用保持到最后一次查询，便于检验重复添加。

## 弱集合成员 {#weak-membership}

保留一个成员，遍历后显式移除，最后检查集合是否为空。

保存为 `src/main/java/WeakMembership.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ref.WeakHashSet;

public class WeakMembership {
    public static void main(String[] args) throws Exception {
        var set = new WeakHashSet<String>();
        set.add("item");
        System.out.println(Arrays.asList(set.size(), set.iterator().next(), set.remove("item")));
        set.clear();
        System.out.println(set.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WeakMembership
```

```text
[1, item, true]
true
```

## 方法参考 {#api}

### 弱集合遍历 {#api-weak-set-traversal}

元素可能随回收而消失。需要在一段操作中稳定使用某个对象时，调用方应保留强引用。

`net.hasor.cobble.ref.WeakHashSet`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `WeakHashSet.add(E)` | `o` | `boolean` |
| `WeakHashSet.clear()` | — | `void` |
| `WeakHashSet.contains(Object)` | `o` | `boolean` |
| `WeakHashSet.isEmpty()` | — | `boolean` |
| `WeakHashSet.iterator()` | — | `Iterator<E>` |
| `WeakHashSet.remove(Object)` | `o` | `boolean` |
| `WeakHashSet.size()` | — | `int` |

## 延伸阅读 {#related}

- [按引用保存映射](ref-map.md)
- [列表分批](collections.md)
- [按键分组](group.md)
