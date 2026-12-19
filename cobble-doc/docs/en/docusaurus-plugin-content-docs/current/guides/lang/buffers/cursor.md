---
slug: /guides/cursor
sidebar_position: 3
title: "Mark buffer positions · BytesIO"
sidebar_label: "Mark buffer positions"
description: "Cobble BytesIO · Mark the reader position before inspecting a header. resetReader lets a second parser consume the same bytes without rewriting the buffer."
keywords: ["Cobble", "Java 17", "Basic utilities", "Buffers", "Mark buffer positions", "cobble-lang", "BytesIO", "wrap", "markReader", "readByte", "resetReader", "fixed", "writeInt16", "Batch insertion and replacement", "CursorArrayList", "addAll"]
---

## Run the example {#example}

Save the class as `src/main/java/CursorDemo.java`.

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class CursorDemo {
    public static void main(String[] args) throws Exception {
        try (var buf = BytesIO.wrap(new byte[]{7, 8})) {
            buf.markReader();
            System.out.println(buf.readByte());
            buf.resetReader();
            System.out.println(buf.readByte());
            System.out.println(buf.readableBytes());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CursorDemo
```

## Reading the result {#result}

```text
7
7
1
```

resetReader lets a second parser consume the same bytes without rewriting the buffer.

## Read integers by position {#binary}

Compare how getInt16 and readInt16 affect the reader position.

Save as `src/main/java/CursorBinaryExample.java`.

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class CursorBinaryExample {
    public static void main(String[] args) throws Exception {
        try (var buf = BytesIO.fixed(8)) {
            buf.writeInt16((short) 258);
            buf.markWriter();
            System.out.println(buf.getInt16(0));
            System.out.println(buf.readableBytes());
            System.out.println(buf.readInt16());
            System.out.println(buf.readableBytes());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CursorBinaryExample
```

```text
258
2
258
0
```

Indexed access leaves two bytes available. Reading a 16-bit integer sequentially advances the cursor by two bytes.

## Batch insertion and replacement {#list-edits}

Replace the second item and inspect its previous value. Compare iteration order with an array snapshot.

Save as `src/main/java/ListEdits.java`.

```java
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.ref.CursorArrayList;

public class ListEdits {
    public static void main(String[] args) throws Exception {
        var list = new CursorArrayList<String>();
        list.addAll(List.of("a", "b"));
        System.out.println(list.set(1, "c"));
        list.forEach(System.out::println);
        System.out.println(Arrays.toString(list.toArray()));
        list.clear();
        System.out.println(list.size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ListEdits
```

```text
b
a
c
[a, c]
0
```

## Method reference {#api}

### Positions and space {#api-positions-and-space}

Indices are positions while readable and writable byte counts are lengths. Mark before a speculative read and reset the same cursor. Check remaining space before skipping.

`net.hasor.cobble.io.bytes.BytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BytesIO.markReader()` | — | `BytesIO` |
| `BytesIO.markWriter()` | — | `BytesIO` |
| `BytesIO.readableBytes()` | — | `int` |
| `BytesIO.readerIndex()` | — | `int` |
| `BytesIO.resetReader()` | — | `BytesIO` |
| `BytesIO.resetWriter()` | — | `BytesIO` |
| `BytesIO.skipReadableBytes(int)` | `length` | `BytesIO` |
| `BytesIO.skipWritableBytes(int)` | `length` | `BytesIO` |
| `BytesIO.writableBytes()` | — | `int` |
| `BytesIO.writerIndex()` | — | `int` |
| `BytesIO.writtenBytes()` | — | `int` |

### Cursor implementation {#api-cursor-implementation}

AbstractBytesIO supplies shared cursor behavior. Call these operations through the BytesIO interface in application code.

`net.hasor.cobble.io.bytes.AbstractBytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractBytesIO.markReader()` | — | `BytesIO` |
| `AbstractBytesIO.markWriter()` | — | `BytesIO` |
| `AbstractBytesIO.readableBytes()` | — | `int` |
| `AbstractBytesIO.readerIndex()` | — | `int` |
| `AbstractBytesIO.resetReader()` | — | `BytesIO` |
| `AbstractBytesIO.resetWriter()` | — | `BytesIO` |
| `AbstractBytesIO.skipReadableBytes(int)` | `length` | `BytesIO` |
| `AbstractBytesIO.skipWritableBytes(int)` | `length` | `BytesIO` |
| `AbstractBytesIO.writableBytes()` | — | `int` |
| `AbstractBytesIO.writerIndex()` | — | `int` |
| `AbstractBytesIO.writtenBytes()` | — | `int` |

## Related guides {#related}

- [Read complete lines](buffer-line.md)
- [Choose a buffer](bytes-io.md)
- [Wrap existing data](wrap.md)
