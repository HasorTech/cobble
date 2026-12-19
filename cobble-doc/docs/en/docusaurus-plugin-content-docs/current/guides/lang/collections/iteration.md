---
slug: /guides/iteration
sidebar_position: 9
title: "Replay and consume elements · BufferedIterator"
sidebar_label: "Replay and consume elements"
description: "BufferedIterator supports replay within a bounded buffer. CursorArrayList supports repeated removal of consumed elements from the head of a list."
keywords: ["Cobble", "Java 17", "Basic utilities", "Collections", "Replay and consume elements", "cobble-lang", "BufferedIterator", "CursorArrayList", "of", "mark", "Buffered iteration and release", "CollectionUtils", "Release"]
---

## Run the example {#example}

Save as `src/main/java/IterationExample.java`.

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

## Result {#result}

```text
A
A
B
```

mark saves a position and reset replays buffered items. Here the buffer holds two items. Removing index zero consumes the first list item so the next one becomes the head.

## Buffered iteration and release {#batch-rows}

Inspect container sizes and read in batches of two. Release the iterator even on early exit.

Save as `src/main/java/BatchRows.java`.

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

## Method reference {#api}

### Cursor and replay {#api-cursor-and-replay}

BufferedIterator marks a bounded history for reset and releases replay state with release. CursorArrayList supports head removal, which shifts later logical indices.

`net.hasor.cobble.ref.CursorArrayList`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BufferedIterator.hasNext()` | — | `boolean` |
| `BufferedIterator.mark()` | — | `void` |
| `BufferedIterator.next()` | — | `T` |
| `BufferedIterator.release()` | — | `void` |
| `BufferedIterator.reset()` | — | `void` |

## Related guides {#related}

- [Transform an iterator](convert-iterator.md)
- [Merge iterators](merge-iterator.md)
