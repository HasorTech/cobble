---
slug: /guides/collections
sidebar_position: 1
title: "列表分批 · CollectionUtils"
sidebar_label: "列表分批"
description: "Cobble CollectionUtils · 批量提交前用 splitList 指定每批最多两条。五条记录会分为三批，最后一批保留剩余的一条。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "列表分批", "cobble-lang", "CollectionUtils", "splitList"]
---

## 运行示例 {#example}

保存为 `src/main/java/CollectionsDemo.java`。

```java
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class CollectionsDemo {
    public static void main(String[] args) throws Exception {
        var rows = List.of(1, 2, 3, 4, 5);
        System.out.println(CollectionUtils.splitList(rows, 2));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CollectionsDemo
```

## 结果说明 {#result}

```text
[[1, 2], [3, 4], [5]]
```

五条记录会分为三批，最后一批保留剩余的一条。

## 方法参考 {#api}

### 空集合和分批 {#api-empty-inputs-and-partitions}

先确认集合大小，再传入正数批量上限。最后一批可能少于上限，不要按固定下标读取。

`net.hasor.cobble.CollectionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CollectionUtils.isEmpty(Collection<?>)` | `tables` | `boolean` |
| `CollectionUtils.isEmpty(Map<?, ?>)` | `maps` | `boolean` |
| `CollectionUtils.isEmpty(Object[])` | `args` | `boolean` |
| `CollectionUtils.isNotEmpty(Collection<?>)` | `tables` | `boolean` |
| `CollectionUtils.isNotEmpty(Map<?, ?>)` | `maps` | `boolean` |
| `CollectionUtils.size(Collection<?>)` | `list` | `int` |
| `CollectionUtils.size(Map<?, ?>)` | `map` | `int` |
| `CollectionUtils.splitList(List<T>, int)` | `sourceList, groupSize` | `List<List<T>>` |

## 延伸阅读 {#related}

- [分批处理订单号](strings-collections.md)
- [按键分组](group.md)
- [构建树形结构](tree.md)
