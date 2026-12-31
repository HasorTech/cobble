---
slug: /guides/tree
sidebar_position: 5
title: "构建树形结构"
description: "用 CollectionUtils.toTree 按父子 ID 或路径前缀构建菜单树，将子节点写入父节点的 children 字段。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "构建树形结构", "cobble-lang", "CollectionUtils", "toTree", "size", "put", "get"]
---

## 按父子 ID 构建树 {#example}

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

## 按路径生成菜单树 {#paths}

菜单项只有路径时，指定子节点字段和路径字段即可。`toTree` 按路径前缀匹配父节点，把 `/docs/api` 放入 `/docs` 的 `children` 列表。

保存为 `src/main/java/MenuTree.java`。

```java
import java.util.LinkedHashMap;
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class MenuTree {
    public static void main(String[] args) throws Exception {
        var docs = new LinkedHashMap<String, Object>();
        docs.put("path", "/docs");
        var api = new LinkedHashMap<String, Object>();
        api.put("path", "/docs/api");

        var menu = CollectionUtils.toTree(
            List.of(docs, api), "children", "path");
        System.out.println(menu);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MenuTree
```

```text
[{path=/docs, children=[{path=/docs/api}]}]
```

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
