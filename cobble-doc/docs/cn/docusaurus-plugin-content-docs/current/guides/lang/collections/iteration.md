---
slug: /guides/iteration
sidebar_position: 9
title: "回退读取和队首消费 · BufferedIterator"
sidebar_label: "回退读取和队首消费"
description: "BufferedIterator 可以在有限缓冲区内回退重读。CursorArrayList 适合反复从列表头部移除已消费的元素。"
keywords: ["Cobble", "Java 17", "基础工具", "集合", "回退读取和队首消费", "cobble-lang", "BufferedIterator", "CursorArrayList", "of", "mark", "分批遍历和释放", "CollectionUtils", "Release"]
---

## 运行示例 {#example}

保存为 `src/main/java/IterationExample.java`。

```java
import net.hasor.cobble.ref.BufferedIterator;
import net.hasor.cobble.ref.CursorArrayList;

public class IterationExample {
    public static void main(String[] args) throws Exception {
        var it = new BufferedIterator<>(java.util.List.of("A", "B").iterator(), 2);
        it.mark();
        System.out.println(it.next());
        it.reset();
        System.out.println(it.next());
        var queue = new CursorArrayList<String>();
        queue.add("A");
        queue.add("B");
        queue.remove(0);
        System.out.println(queue.get(0));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=IterationExample
```

## 结果说明 {#result}

```text
A
A
B
```

mark 记录起点，reset 让下一次读取重放已缓存的元素。示例缓冲区容纳两项。remove(0) 则从列表中删除首项，后面的元素成为新的首项。

## 分批遍历和释放 {#batch-rows}

先检查容器大小，再以两项为一批读取。提前结束也要释放迭代器。

保存为 `src/main/java/BatchRows.java`。

```java
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.CollectionUtils;
import net.hasor.cobble.function.Release;

public class BatchRows {
    public static void main(String[] args) throws Exception {
        var data = Map.of("id", 1);
        System.out.println(Arrays.asList(
                CollectionUtils.isEmpty(new Object[0]), CollectionUtils.isNotEmpty(data),
                CollectionUtils.size(data)));
        var rows = CollectionUtils.bufferedIterator(List.of(1, 2, 3).iterator(), 2);
        try {
            while (rows.hasNext()) {
                System.out.println(rows.next());
            }
        } finally {
            Release handle = () -> rows.release();
            handle.release();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BatchRows
```

```text
[true, true, 1]
1
2
3
```

## 方法参考 {#api}

### 游标和回放 {#api-cursor-and-replay}

BufferedIterator 在 mark 后保存有限的历史，reset 重放，release 释放回放状态。CursorArrayList 面向队首移除，删除后后续下标会改变。

`net.hasor.cobble.ref.CursorArrayList`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CursorArrayList.add(E)` | `element` | `boolean` |
| `CursorArrayList.add(int, E)` | `index, element` | `void` |
| `CursorArrayList.addAll(Collection<? extends E>)` | `source` | `boolean` |
| `CursorArrayList.addAll(int, Collection<? extends E>)` | `index, source` | `boolean` |
| `CursorArrayList.clear()` | — | `void` |
| `CursorArrayList.forEach(Consumer<? super E>)` | `action` | `void` |
| `CursorArrayList.get(int)` | `index` | `E` |
| `CursorArrayList.remove(int)` | `index` | `E` |
| `CursorArrayList.set(int, E)` | `index, element` | `E` |
| `CursorArrayList.size()` | — | `int` |
| `CursorArrayList.toArray()` | — | `Object[]` |
| `CursorArrayList.toArray(T[])` | `target` | `T[]` |

`net.hasor.cobble.ref.BufferedIterator`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BufferedIterator.hasNext()` | — | `boolean` |
| `BufferedIterator.mark()` | — | `void` |
| `BufferedIterator.next()` | — | `T` |
| `BufferedIterator.release()` | — | `void` |
| `BufferedIterator.reset()` | — | `void` |

## 延伸阅读 {#related}

- [转换遍历结果](convert-iterator.md)
- [合并迭代器](merge-iterator.md)
