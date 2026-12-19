---
slug: /guides/space-map
sidebar_position: 12
title: "使用命名空间 · SpaceHashMap"
sidebar_label: "使用命名空间"
description: "Cobble SpaceHashMap · 用命名空间隔离不同环境的同名配置。传入空间名取得单个端口，只传键名则得到跨空间的结果列表。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "使用命名空间", "cobble-lang", "SpaceHashMap", "size", "跨空间操作", "putAll"]
---

## 运行示例 {#example}

保存为 `src/main/java/SpaceMapDemo.java`。

```java
import net.hasor.cobble.ref.SpaceHashMap;

public class SpaceMapDemo {
    public static void main(String[] args) throws Exception {
        var settings = new SpaceHashMap<String, Integer>();
        settings.put("dev", "port", 8080);
        settings.put("test", "port", 9090);
        System.out.println(settings.get("test", "port"));
        System.out.println(settings.get("port").size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SpaceMapDemo
```

## 结果说明 {#result}

```text
9090
2
```

传入空间名取得单个端口，只传键名则得到跨空间的结果列表。

## 跨空间操作 {#space-keys}

在两个空间中写入相同的键。对照删除单个值、跨空间删键和移除整个空间。

保存为 `src/main/java/SpaceKeys.java`。

```java
import java.util.Arrays;
import java.util.Map;
import net.hasor.cobble.ref.SpaceHashMap;

public class SpaceKeys {
    public static void main(String[] args) throws Exception {
        var m = new SpaceHashMap<String, Integer>();
        m.putAll("east", Map.of("port", 80));
        m.putAll("west", Map.of("port", 81));
        System.out.println(Arrays.asList(
                m.size(), m.spaceSet().size(), m.keySet().size(), m.valueSet().size()));
        System.out.println(Arrays.asList(m.iterator().hasNext(), m.cloneSpace("west").size()));
        System.out.println(m.remove("east", "port"));
        m.removeAll("port");
        m.deleteSpace("west");
        m.deleteAllSpace();
        System.out.println(m.spaceSet().size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SpaceKeys
```

```text
[1, 2, 1, 2]
[true, 1]
80
0
```

## 方法参考 {#api}

### 空间边界 {#api-namespace-boundaries}

单个空间的读取和跨空间查询返回的范围不同。区分移除一项、删除一个空间和清空所有空间，批量修改前先列出空间名。

<details>
<summary>SpaceHashMap 的 17 个方法签名</summary>

`net.hasor.cobble.ref.SpaceHashMap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SpaceHashMap.cloneSpace(String)` | `space` | `SpaceHashMap<K, T>` |
| `SpaceHashMap.deleteAllSpace()` | — | `void` |
| `SpaceHashMap.deleteSpace(String)` | `space` | `void` |
| `SpaceHashMap.get(K)` | `key` | `List<T>` |
| `SpaceHashMap.get(String, K)` | `space, key` | `T` |
| `SpaceHashMap.iterator()` | — | `Iterator<Map.Entry<K, T>>` |
| `SpaceHashMap.keySet()` | — | `Set<K>` |
| `SpaceHashMap.keySet(String)` | `space` | `Set<K>` |
| `SpaceHashMap.put(String, K, T)` | `space, key, value` | `T` |
| `SpaceHashMap.putAll(String, Map<K, T>)` | `space, newMap` | `void` |
| `SpaceHashMap.remove(String, K)` | `space, key` | `T` |
| `SpaceHashMap.removeAll(K)` | `key` | `void` |
| `SpaceHashMap.size()` | — | `int` |
| `SpaceHashMap.size(String)` | `space` | `int` |
| `SpaceHashMap.spaceSet()` | — | `Set<String>` |
| `SpaceHashMap.valueSet()` | — | `Set<T>` |
| `SpaceHashMap.valueSet(String)` | `space` | `Set<T>` |

</details>

## 延伸阅读 {#related}

- [忽略键的大小写](maps.md)
- [使用整数键](int-map.md)
- [列表分批](collections.md)
