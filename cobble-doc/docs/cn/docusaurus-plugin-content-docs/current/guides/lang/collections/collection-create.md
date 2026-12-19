---
slug: /guides/collection-create
sidebar_position: 2
title: "构造列表和映射 · CollectionUtils"
sidebar_label: "构造列表和映射"
description: "从一组候选值构造列表并检查集合是否有交集。构造小型映射时，asMap 按键和值交替接收参数。"
keywords: ["Cobble", "Java 17", "cobble-lang", "集合", "构造列表和映射", "CollectionUtils", "asList", "containsAny", "asMap"]
---

## 运行示例 {#example}

保存为 `src/main/java/CollectionCreateGuide.java`。

```java
import net.hasor.cobble.CollectionUtils;

public class CollectionCreateGuide {
    public static void main(String[] args) throws Exception {
        var roles = CollectionUtils.asList("reader", "editor");
        System.out.println(CollectionUtils.containsAny(roles, java.util.List.of("editor")));
        var ports = CollectionUtils.asMap("http", 80, "https", 443);
        System.out.println(ports.get("https"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CollectionCreateGuide
```

## 运行结果 {#result}

```text
true
443
```

## 方法参考 {#api}

### 输入形式 {#api-accepted-inputs}

asList 可以消费迭代器、枚举或参数序列。asMap 的参数两两成对，重复键只能对应一个最终值。containsAny 适合只需要判断交集是否为空的场合。

<details>
<summary>CollectionUtils 的 14 个方法签名</summary>

`net.hasor.cobble.CollectionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CollectionUtils.asList(Enumeration<T>)` | `enumeration` | `List<T>` |
| `CollectionUtils.asList(Iterator<T>)` | `iterator` | `List<T>` |
| `CollectionUtils.asList(T...)` | `arrays` | `List<T>` |
| `CollectionUtils.asMap(K, V)` | `key1, val1` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V)` | `key1, val1, key2, val2` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6, key7, val7` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6, key7, val7, key8, val8` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6, key7, val7, key8, val8, key9, val9` | `Map<K, V>` |
| `CollectionUtils.asMap(K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V, K, V)` | `key1, val1, key2, val2, key3, val3, key4, val4, key5, val5, key6, val6, key7, val7, key8, val8, key9, val9, key0, val0` | `Map<K, V>` |
| `CollectionUtils.containsAny(Collection<?>, Collection<?>)` | `coll1, coll2` | `boolean` |

</details>

## 延伸阅读 {#related}

- [列表分批](collections.md)
- [集合](index.md)
