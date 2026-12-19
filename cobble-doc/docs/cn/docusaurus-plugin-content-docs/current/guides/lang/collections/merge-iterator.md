---
slug: /guides/merge-iterator
sidebar_position: 6
title: "合并迭代器 · CollectionUtils"
sidebar_label: "合并迭代器"
description: "Cobble CollectionUtils · 用 mergeIterator 顺序消费两个来源。第一个遍历结束后进入第二个，调用方无需先复制为一张列表。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "合并迭代器", "cobble-lang", "CollectionUtils", "iterator", "mergeIterator", "forEachRemaining"]
---

## 运行示例 {#example}

保存为 `src/main/java/MergeIteratorDemo.java`。

```java
import java.util.List;
import net.hasor.cobble.CollectionUtils;

public class MergeIteratorDemo {
    public static void main(String[] args) throws Exception {
        var a = List.of(1, 2).iterator();
        var b = List.of(3).iterator();
        CollectionUtils.mergeIterator(a, b).forEachRemaining(System.out::println);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MergeIteratorDemo
```

## 结果说明 {#result}

```text
1
2
3
```

第一个遍历结束后进入第二个，调用方无需先复制为一张列表。

## 方法参考 {#api}

### 顺序和缓冲 {#api-order-and-buffering}

顺序合并时不需要把全部元素复制到新列表。需要回退时为迭代器增加有限的缓冲区。

`net.hasor.cobble.CollectionUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CollectionUtils.bufferedIterator(Iterator<T>, int)` | `oriIterator, bufferedSize` | `BufferedIterator<T>` |
| `CollectionUtils.mergeIterator(Iterator<T>, Iterator<T>)` | `iterator1, iterator2` | `Iterator<T>` |

## 延伸阅读 {#related}

- [转换遍历结果](convert-iterator.md)
- [列表分批](collections.md)
- [按键分组](group.md)
