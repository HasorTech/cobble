---
slug: /guides/group
sidebar_position: 4
title: "按键分组 · CollectionUtils"
sidebar_label: "按键分组"
description: "Cobble CollectionUtils · 将订单号首字符作为分组键。groupBy 把同键元素放进同一列表，按键取组可以避开 Map 遍历顺序的影响。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "按键分组", "cobble-lang", "CollectionUtils", "groupBy", "charAt", "get"]
---

## 运行示例 {#example}

保存为 `src/main/java/GroupDemo.java`。

```java
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class GroupDemo {
    public static void main(String[] args) throws Exception {
        var groups = CollectionUtils.groupBy(List.of("A1", "B1", "A2"), s -> s.charAt(0));
        System.out.println(groups.get('A'));
        System.out.println(groups.get('B'));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=GroupDemo
```

## 结果说明 {#result}

```text
[A1, A2]
[B1]
```

groupBy 把同键元素放进同一列表，按键取组可以避开 Map 遍历顺序的影响。

## 方法参考 {#api}

### 分组键 {#api-grouping-key}

用取键函数从每条记录中得到分组依据。按业务规则统一大小写或空值后再返回键。

`net.hasor.cobble.CollectionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CollectionUtils.groupBy(List<T>, Function<T, G>)` | `list, groupBy` | `Map<G, List<T>>` |
| `CollectionUtils.groupBy(List<T>, Function<T, G>, Function<T, V>)` | `list, groupBy, convert` | `Map<G, List<V>>` |

## 延伸阅读 {#related}

- [列表分批](collections.md)
- [构建树形结构](tree.md)
- [合并迭代器](merge-iterator.md)
