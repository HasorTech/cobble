---
slug: /guides/int-map
sidebar_position: 11
title: "使用整数键 · IntHashMap"
sidebar_label: "使用整数键"
description: "IntHashMap 直接接受 int 键。读取结果是 Object，需要具体类型时先检查类型，也要处理移除后返回的 null。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "使用整数键", "cobble-lang", "IntHashMap", "remove", "整数键和值"]
---

## 运行示例 {#example}

保存为 `src/main/java/IntMapDemo.java`。

```java
import net.hasor.cobble.ref.IntHashMap;

public class IntMapDemo {
    public static void main(String[] args) throws Exception {
        var users = new IntHashMap();
        users.put(42, "Ada");
        System.out.println(users.get(42));
        users.remove(42);
        System.out.println(users.get(42));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=IntMapDemo
```

## 结果说明 {#result}

```text
Ada
null
```

读取结果是 Object，需要具体类型时先检查类型，也要处理移除后返回的 null。

## 整数键和值 {#integer-keys}

用不同的键和值检查 contains 的含义，再清空映射。

保存为 `src/main/java/IntegerKeys.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.ref.IntHashMap;

public class IntegerKeys {
    public static void main(String[] args) throws Exception {
        var map = new IntHashMap();
        map.put(7, "seven");
        System.out.println(Arrays.asList(
                map.size(), map.containsKey(7), map.containsValue("seven"), map.contains("seven")));
        map.clear();
        System.out.println(map.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=IntegerKeys
```

```text
[1, true, true, true]
true
```

## 方法参考 {#api}

### 检查键和值 {#api-keys-and-values}

整数键直接传入 containsKey。查询值时用 containsValue，避免把数值对象误当键。移除操作后应重新检查键是否存在。

`net.hasor.cobble.ref.IntHashMap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `IntHashMap.clear()` | — | `void` |
| `IntHashMap.contains(Object)` | `value` | `boolean` |
| `IntHashMap.containsKey(int)` | `key` | `boolean` |
| `IntHashMap.containsValue(Object)` | `value` | `boolean` |
| `IntHashMap.get(int)` | `key` | `Object` |
| `IntHashMap.isEmpty()` | — | `boolean` |
| `IntHashMap.put(int, Object)` | `key, value` | `Object` |
| `IntHashMap.remove(int)` | `key` | `Object` |
| `IntHashMap.size()` | — | `int` |

## 延伸阅读 {#related}

- [忽略键的大小写](maps.md)
- [使用命名空间](space-map.md)
- [列表分批](collections.md)
