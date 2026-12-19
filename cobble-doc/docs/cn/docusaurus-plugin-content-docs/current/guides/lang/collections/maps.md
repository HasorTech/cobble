---
slug: /guides/maps
sidebar_position: 10
title: "忽略键的大小写 · LinkedCaseInsensitiveMap"
sidebar_label: "忽略键的大小写"
description: "HTTP 请求头的键忽略大小写。LinkedCaseInsensitiveMap 允许不同大小写读取同一项，小写查询会命中新值，但两种原始拼写都会计入 size。需要去重时先统一键名。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "忽略键的大小写", "cobble-lang", "LinkedCaseInsensitiveMap", "size", "忽略大小写更新", "putAll"]
---

## 运行示例 {#example}

保存为 `src/main/java/MapsDemo.java`。

```java
import net.hasor.cobble.ref.LinkedCaseInsensitiveMap;

public class MapsDemo {
    public static void main(String[] args) throws Exception {
        var headers = new LinkedCaseInsensitiveMap<String>();
        headers.put("Accept", "text/plain");
        headers.put("ACCEPT", "text/html");
        System.out.println(headers.get("accept"));
        System.out.println(headers.size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MapsDemo
```

## 结果说明 {#result}

```text
text/html
2
```

LinkedCaseInsensitiveMap 允许不同大小写读取同一项，小写查询会命中新值，但两种原始拼写都会计入 size。需要去重时先统一键名。

## 忽略大小写更新 {#header-updates}

使用不同拼写依次初始化、计算、合并和移除同一个请求头，观察每次返回的值。

保存为 `src/main/java/HeaderUpdates.java`。

```java
import java.util.Arrays;
import java.util.Map;
import net.hasor.cobble.ref.LinkedCaseInsensitiveMap;

public class HeaderUpdates {
    public static void main(String[] args) throws Exception {
        var m = new LinkedCaseInsensitiveMap<Integer>();
        m.putAll(Map.of("Count", 1));
        System.out.println(Arrays.asList(m.containsKey("COUNT"), m.getOrDefault("count", 0)));
        System.out.println(Arrays.asList(m.putIfAbsent("count", 10), m.computeIfAbsent("COUNT", k -> 20)));
        System.out.println(m.computeIfPresent("Count", (k, v) -> v + 1));
        System.out.println(m.compute("count", (k, v) -> v == null ? 1 : v + 1));
        System.out.println(Arrays.asList(m.merge("COUNT", 4, Integer::sum), m.remove("count")));
        m.clear();
        System.out.println(m.size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=HeaderUpdates
```

```text
[true, 1]
[1, 1]
2
3
[7, 7]
0
```

## 方法参考 {#api}

### 更新同名键 {#api-updating-equivalent-keys}

普通 put 和条件更新都受大小写匹配规则影响。只在缺少键时计算值用 computeIfAbsent，合并已有值用 merge。

`net.hasor.cobble.ref.LinkedCaseInsensitiveMap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `LinkedCaseInsensitiveMap.clear()` | — | `void` |
| `LinkedCaseInsensitiveMap.compute(String, BiFunction<? super String, ? super V, ? extends V>)` | `key, remappingFunction` | `V` |
| `LinkedCaseInsensitiveMap.computeIfAbsent(String, Function<? super String, ? extends V>)` | `key, mappingFunction` | `V` |
| `LinkedCaseInsensitiveMap.computeIfPresent(String, BiFunction<? super String, ? super V, ? extends V>)` | `key, remappingFunction` | `V` |
| `LinkedCaseInsensitiveMap.containsKey(Object)` | `key` | `boolean` |
| `LinkedCaseInsensitiveMap.get(Object)` | `key` | `V` |
| `LinkedCaseInsensitiveMap.getOrDefault(Object, V)` | `key, defaultValue` | `V` |
| `LinkedCaseInsensitiveMap.merge(String, V, BiFunction<? super V, ? super V, ? extends V>)` | `key, value, remappingFunction` | `V` |
| `LinkedCaseInsensitiveMap.put(String, V)` | `key, value` | `V` |
| `LinkedCaseInsensitiveMap.putAll(Map<? extends String, ? extends V>)` | `m` | `void` |
| `LinkedCaseInsensitiveMap.putIfAbsent(String, V)` | `key, value` | `V` |
| `LinkedCaseInsensitiveMap.remove(Object)` | `key` | `V` |

## 延伸阅读 {#related}

- [按键分组](group.md)
- [使用整数键](int-map.md)
- [使用命名空间](space-map.md)
