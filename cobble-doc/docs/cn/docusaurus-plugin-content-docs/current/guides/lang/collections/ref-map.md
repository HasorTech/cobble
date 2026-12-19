---
slug: /guides/ref-map
sidebar_position: 13
title: "按引用保存映射 · ConcurrentReferenceHashMap"
sidebar_label: "按引用保存映射"
description: "Cobble ConcurrentReferenceHashMap · 使用弱引用条目时，读取方必须容忍缓存未命中。示例用确定缺失的键演示回退，避免依赖垃圾回收的具体时间。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "按引用保存映射", "cobble-lang", "ConcurrentReferenceHashMap", "clear", "isEmpty", "条件更新和清理", "putIfAbsent", "containsKey"]
---

## 运行示例 {#example}

保存为 `src/main/java/RefMapDemo.java`。

```java
import net.hasor.cobble.ref.ConcurrentReferenceHashMap;

public class RefMapDemo {
    public static void main(String[] args) throws Exception {
        var cache = new ConcurrentReferenceHashMap<String, String>(16, ConcurrentReferenceHashMap.ReferenceType.WEAK);
        cache.put("page", "cached");
        System.out.println(cache.getOrDefault("missing", "reload"));
        cache.clear();
        System.out.println(cache.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RefMapDemo
```

## 结果说明 {#result}

```text
reload
true
```

示例用确定缺失的键演示回退，避免依赖垃圾回收的具体时间。

## 条件更新和清理 {#reference-entries}

保留键和值的强引用，依次检查写入、替换和删除的返回值。最后清理失效引用。

保存为 `src/main/java/ReferenceEntries.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ref.ConcurrentReferenceHashMap;

public class ReferenceEntries {
    public static void main(String[] args) throws Exception {
        var m = new ConcurrentReferenceHashMap<String, String>();
        System.out.println(Arrays.asList(m.putIfAbsent("id", "a"), m.containsKey("id"), m.get("id")));
        System.out.println(Arrays.asList(m.replace("id", "b"), m.entrySet().size(), m.remove("id")));
        m.purgeUnreferencedEntries();
        System.out.println(m.size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReferenceEntries
```

```text
[null, true, a]
[a, 1, b]
0
```

## 方法参考 {#api}

### 并发条件更新 {#api-conditional-updates}

putIfAbsent 可以保留先写入的值。replace 或 remove 可附带预期旧值，避免覆盖其他线程刚完成的更新。回收后仍需处理缓存未命中。

<details>
<summary>ConcurrentReferenceHashMap 的 14 个方法签名</summary>

`net.hasor.cobble.ref.ConcurrentReferenceHashMap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ConcurrentReferenceHashMap.clear()` | — | `void` |
| `ConcurrentReferenceHashMap.containsKey(Object)` | `key` | `boolean` |
| `ConcurrentReferenceHashMap.entrySet()` | — | `Set<Map.Entry<K, V>>` |
| `ConcurrentReferenceHashMap.get(Object)` | `key` | `V` |
| `ConcurrentReferenceHashMap.getOrDefault(Object, V)` | `key, defaultValue` | `V` |
| `ConcurrentReferenceHashMap.isEmpty()` | — | `boolean` |
| `ConcurrentReferenceHashMap.purgeUnreferencedEntries()` | — | `void` |
| `ConcurrentReferenceHashMap.put(K, V)` | `key, value` | `V` |
| `ConcurrentReferenceHashMap.putIfAbsent(K, V)` | `key, value` | `V` |
| `ConcurrentReferenceHashMap.remove(Object)` | `key` | `V` |
| `ConcurrentReferenceHashMap.remove(Object, Object)` | `key, value` | `boolean` |
| `ConcurrentReferenceHashMap.replace(K, V)` | `key, value` | `V` |
| `ConcurrentReferenceHashMap.replace(K, V, V)` | `key, oldValue, newValue` | `boolean` |
| `ConcurrentReferenceHashMap.size()` | — | `int` |

</details>

## 延伸阅读 {#related}

- [弱引用集合](weak-set.md)
- [列表分批](collections.md)
- [按键分组](group.md)
