---
slug: /guides/tree
sidebar_position: 5
title: "构建树形结构 · CollectionUtils"
sidebar_label: "构建树形结构"
description: "Cobble CollectionUtils · 从扁平菜单构建树时，子项的 parent 必须能匹配父项的 id。toTree 会写入 children 字段，因此节点使用可修改的 Map。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "构建树形结构", "cobble-lang", "CollectionUtils", "toTree", "size", "put", "get"]
---

## 运行示例 {#example}

保存为 `src/main/java/TreeDemo.java`。

```java
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.CollectionUtils;

public class TreeDemo {
    public static void main(String[] args) throws Exception {
        Map<String, Object> root = new HashMap<>();
        root.put("id", 1);
        Map<String, Object> child = new HashMap<>();
        child.put("id", 2);
        child.put("parent", 1);
        var tree = CollectionUtils.toTree(List.of(root, child), "children", "id", "parent");
        System.out.println(tree.size());
        System.out.println(((List<?>) root.get("children")).size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TreeDemo
```

## 结果说明 {#result}

```text
1
1
```

toTree 会写入 children 字段，因此节点使用可修改的 Map。

## 方法参考 {#api}

### 父子关联 {#api-parent-references}

节点标识与父标识的类型要一致。预先检查重复标识和自引用，再写入子节点集合。

`net.hasor.cobble.CollectionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CollectionUtils.toTree(List<Map<String, Object>>, String, String)` | `dataList, children, pathCode` | `List<Map<String, Object>>` |
| `CollectionUtils.toTree(List<T>, SFunction<T>, SFunction<T>)` | `dataList, children, pathCode` | `List<T>` |
| `CollectionUtils.toTree(List<Map<String, Object>>, String, String, String)` | `dataList, children, treeID, parent` | `List<Map<String, Object>>` |
| `CollectionUtils.toTree(List<T>, SFunction<T>, SFunction<T>, SFunction<T>)` | `dataList, children, treeID, parent` | `List<T>` |

## 延伸阅读 {#related}

- [列表分批](collections.md)
- [按键分组](group.md)
- [合并迭代器](merge-iterator.md)
