---
slug: /guides/bytes-io
sidebar_position: 1
title: "Choose a buffer · BytesIO"
sidebar_label: "Choose a buffer"
description: "Use fixed for a known capacity, auto for growth up to a limit and ring for space reuse after consumption. Capacity differs from the count of readable bytes."
keywords: ["Cobble", "Java 17", "Basic utilities", "Buffers", "Choose a buffer", "cobble-lang", "BytesIO", "fixed", "auto", "ring", "capacity", "Rollback and release", "AbstractBytesIO", "isOpen"]
---

## Run the example {#example}

Save the class as `src/main/java/BytesIoDemo.java`.

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class BytesIoDemo {
    public static void main(String[] args) throws Exception {
        try (var fixed = BytesIO.fixed(4);
             var growing = BytesIO.auto(2, 16);
             var ring = BytesIO.ring(4)) {
            System.out.println(fixed.capacity());
            growing.writeBytes(new byte[]{1, 2, 3});
            growing.markWriter();
            System.out.println(growing.readableBytes());
            System.out.println(ring.capacity());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BytesIoDemo
```

## Reading the result {#result}

```text
4
3
4
```

Capacity differs from the count of readable bytes.

## Rollback and release {#buffer-lifetime}

Here isOpen returns the value of isFree. Check isFree directly for release. After committing, inspect a copy, clear the original and check its release state. Use resetWriter to roll back uncommitted bytes.

Save as `src/main/java/BufferLifetime.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.io.bytes.AbstractBytesIO;
import net.hasor.cobble.io.bytes.BytesIO;

public class BufferLifetime {
    public static void main(String[] args) throws Exception {
        BytesIO b = BytesIO.fixed(8);
        try {
            System.out.println(Arrays.asList(
                    b.isOpen(), b.target() != null, ((AbstractBytesIO) b).getMaxCapacity()));
            b.writeByte((byte) 9);
            System.out.println(Arrays.asList(b.writtenBytes(), b.writerIndex(), b.writableBytes()));
            b.resetWriter();
            b.writeBytes(new byte[]{1, 2});
            b.markWriter();
            b.flush();
            try (BytesIO copy = b.copy()) {
                System.out.println(Arrays.toString(copy.asByteArray()));
            }
            b.skipReadableBytes(1);
            ((AbstractBytesIO) b).markReader();
            System.out.println(Arrays.asList(b.readableBytes(), b.toString().isEmpty()));
            b.clear();
            System.out.println(Arrays.asList(b.readerIndex(), b.writerIndex()));
        } finally {
            b.free();
        }
        System.out.println(b.isFree());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BufferLifetime
```

```text
[false, true, 8]
[1, 1, 7]
[1, 2]
[1, false]
[0, 0]
true
```

## Method reference {#api}

### Capacity selection {#api-capacity-selection}

Use fixed storage for a known bound. Cap growing storage and use a ring when writes alternate with consumption.

`net.hasor.cobble.io.bytes.BytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BytesIO.auto()` | — | `BytesIO` |
| `BytesIO.auto(int)` | `max` | `BytesIO` |
| `BytesIO.auto(byte[], boolean)` | `init, asWrite` | `BytesIO` |
| `BytesIO.auto(int, int)` | `init, max` | `BytesIO` |
| `BytesIO.auto(int, int, int)` | `init, incr, max` | `BytesIO` |
| `BytesIO.auto(byte[], int, int, boolean)` | `init, incr, max, asWrite` | `BytesIO` |
| `BytesIO.capacity()` | — | `int` |
| `BytesIO.fixed(int)` | `capacity` | `BytesIO` |
| `BytesIO.ring(int)` | `capacity` | `BytesIO` |
| `BytesIO.ring(byte[], boolean)` | `bytes, asWrite` | `BytesIO` |

### Reuse and release {#api-reuse-and-release}

Separate resetting positions from releasing storage. Close the buffer after use and check isOpen or isFree before further access.

`net.hasor.cobble.io.bytes.BytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BytesIO.clear()` | — | `void` |
| `BytesIO.close()` | — | `void` |
| `BytesIO.flush()` | — | `BytesIO` |
| `BytesIO.free()` | — | `void` |
| `BytesIO.isFree()` | — | `boolean` |
| `BytesIO.isOpen()` | — | `boolean` |

### Underlying storage {#api-underlying-storage}

The implementation reports capacity bounds and release state. Stop reading from an instance after closing or freeing it.

`net.hasor.cobble.io.bytes.AbstractBytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractBytesIO.close()` | — | `void` |
| `AbstractBytesIO.free()` | — | `void` |
| `AbstractBytesIO.getMaxCapacity()` | — | `int` |
| `AbstractBytesIO.isFree()` | — | `boolean` |
| `AbstractBytesIO.toString()` | — | `String` |

## Related guides {#related}

- [Wrap existing data](wrap.md)
- [Mark buffer positions](cursor.md)
- [Read complete lines](buffer-line.md)
