---
slug: /guides/tree
sidebar_position: 5
title: "Build a tree · CollectionUtils"
sidebar_label: "Build a tree"
description: "Cobble CollectionUtils · Build a menu tree by matching each parent value to a node ID. Use mutable maps because toTree writes the children field on the parent."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Build a tree", "cobble-lang", "CollectionUtils", "toTree", "size", "put", "get"]
---

## Run the example {#example}

Save the class as `src/main/java/TreeDemo.java`.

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

## Reading the result {#result}

```text
1
1
```

Use mutable maps because toTree writes the children field on the parent.

## Method reference {#api}

### Parent references {#api-parent-references}

Use matching ID and parent ID types. Check duplicate IDs and self references before populating child collections.

`net.hasor.cobble.CollectionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CollectionUtils.toTree(List<Map<String, Object>>, String, String)` | `dataList, children, pathCode` | `List<Map<String, Object>>` |
| `CollectionUtils.toTree(List<T>, SFunction<T>, SFunction<T>)` | `dataList, children, pathCode` | `List<T>` |
| `CollectionUtils.toTree(List<Map<String, Object>>, String, String, String)` | `dataList, children, treeID, parent` | `List<Map<String, Object>>` |
| `CollectionUtils.toTree(List<T>, SFunction<T>, SFunction<T>, SFunction<T>)` | `dataList, children, treeID, parent` | `List<T>` |

## Related guides {#related}

- [Partition a list](collections.md)
- [Group by key](group.md)
- [Merge iterators](merge-iterator.md)
