---
slug: /guides/buffer-copy
sidebar_position: 5
title: "Transfer byte blocks · BytesIO"
sidebar_label: "Transfer byte blocks"
description: "Inspect the readable range before copying a byte block. An absolute get preserves the cursor, while sequential reading consumes the requested bytes."
keywords: ["Cobble", "Java 17", "cobble-lang", "Buffers", "Transfer byte blocks", "BytesIO", "getBytes", "readBytes", "Transfers between buffers", "fixed", "NIO channel transfers"]
---

## Run the example {#example}

Save as `src/main/java/BufferCopyGuide.java`.

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class BufferCopyGuide {
    public static void main(String[] args) throws Exception {
        try (var buf = BytesIO.wrap(new byte[]{3, 4, 5})) {
            byte[] pair = new byte[2];
            buf.getBytes(1, pair);
            System.out.println(java.util.Arrays.toString(pair));
            System.out.println(buf.readableBytes());
            buf.readBytes(pair);
            System.out.println(buf.readableBytes());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BufferCopyGuide
```

## Output {#result}

```text
[4, 5]
3
1
```

## Transfers between buffers {#transfer-buffers}

Copy by offset and then transfer sequentially. Commit each destination before reading it. Compare transfer counts with the final bytes.

Save as `src/main/java/TransferBuffers.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.io.bytes.BytesIO;

public class TransferBuffers {
    public static void main(String[] args) throws Exception {
        try (BytesIO a = BytesIO.fixed(8); BytesIO b = BytesIO.fixed(8);
             BytesIO c = BytesIO.fixed(8)) {
            a.setBytes(0, new byte[]{7, 8});
            a.skipWritableBytes(2).markWriter();
            byte[] pair = new byte[2];
            System.out.println(Arrays.asList(a.getBytes(0, pair), Arrays.toString(pair)));
            System.out.println(a.getBuffer(0, b));
            b.markWriter();
            System.out.println(c.setBuffer(0, b));
            c.skipWritableBytes(2).markWriter();
            System.out.println(Arrays.toString(c.asByteArray()));
            b.clear();
            System.out.println(b.writeBuffer(a));
            b.markWriter();
            c.clear();
            System.out.println(b.readBuffer(c));
            c.markWriter();
            System.out.println(Arrays.toString(c.asByteArray()));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TransferBuffers
```

```text
[2, [7, 8]]
2
2
[7, 8]
2
2
[7, 8]
```

## NIO channel transfers {#channel-transfer}

Use ByteBuffer for both channel endpoints. Check returned counts and destination order.

Save as `src/main/java/ChannelTransfer.java`.

```java
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.hasor.cobble.io.bytes.BytesIO;

public class ChannelTransfer {
    public static void main(String[] args) throws Exception {
        try (BytesIO b = BytesIO.fixed(4)) {
            System.out.println(b.write(ByteBuffer.wrap(new byte[]{4, 5})));
            b.markWriter();
            ByteBuffer dst = ByteBuffer.allocate(2);
            System.out.println(b.read(dst));
            System.out.println(Arrays.toString(dst.array()));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ChannelTransfer
```

```text
2
2
[4, 5]
```

## Method reference {#api}

### Block transfer {#api-block-transfer}

get and set take explicit positions. read and write use the cursor. Keep buffer offsets distinct from array offsets and use actual transfer counts for the next step.

<details>
<summary>BytesIO · 27 signatures</summary>

`net.hasor.cobble.io.bytes.BytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BytesIO.getBuffer(int, ByteBuffer)` | `offset, dst` | `int` |
| `BytesIO.getBuffer(int, BytesIO)` | `offset, dst` | `int` |
| `BytesIO.getBuffer(int, ByteBuffer, int)` | `offset, dst, dstLen` | `int` |
| `BytesIO.getBuffer(int, BytesIO, int)` | `offset, dst, dstLen` | `int` |
| `BytesIO.getBytes(int, byte[])` | `offset, dst` | `int` |
| `BytesIO.getBytes(int, byte[], int, int)` | `offset, dst, dstOffset, dstLen` | `int` |
| `BytesIO.read(ByteBuffer)` | `dst` | `int` |
| `BytesIO.readBuffer(ByteBuffer)` | `dst` | `int` |
| `BytesIO.readBuffer(BytesIO)` | `dst` | `int` |
| `BytesIO.readBuffer(ByteBuffer, int)` | `dst, len` | `int` |
| `BytesIO.readBuffer(BytesIO, int)` | `dst, len` | `int` |
| `BytesIO.readBytes()` | — | `int` |
| `BytesIO.readBytes(byte[])` | `dst` | `int` |
| `BytesIO.readBytes(byte[], int, int)` | `dst, off, len` | `int` |
| `BytesIO.setBuffer(int, ByteBuffer)` | `offset, src` | `int` |
| `BytesIO.setBuffer(int, BytesIO)` | `offset, src` | `int` |
| `BytesIO.setBuffer(int, ByteBuffer, int)` | `offset, src, srcLen` | `int` |
| `BytesIO.setBuffer(int, BytesIO, int)` | `offset, src, srcLen` | `int` |
| `BytesIO.setBytes(int, byte[])` | `offset, src` | `void` |
| `BytesIO.setBytes(int, byte[], int, int)` | `offset, src, srcOffset, srcLen` | `void` |
| `BytesIO.write(ByteBuffer)` | `src` | `int` |
| `BytesIO.writeBuffer(ByteBuffer)` | `src` | `int` |
| `BytesIO.writeBuffer(BytesIO)` | `src` | `int` |
| `BytesIO.writeBuffer(ByteBuffer, int)` | `src, len` | `int` |
| `BytesIO.writeBuffer(BytesIO, int)` | `src, len` | `int` |
| `BytesIO.writeBytes(byte[])` | `src` | `int` |
| `BytesIO.writeBytes(byte[], int, int)` | `src, off, len` | `int` |

</details>

<details>
<summary>AbstractBytesIO · 15 signatures</summary>

`net.hasor.cobble.io.bytes.AbstractBytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractBytesIO.asByteArray()` | — | `byte[]` |
| `AbstractBytesIO.getBuffer(int, ByteBuffer, int)` | `offset, dst, dstLen` | `int` |
| `AbstractBytesIO.getBuffer(int, BytesIO, int)` | `offset, dst, dstLen` | `int` |
| `AbstractBytesIO.getBytes(int, byte[], int, int)` | `offset, dst, dstOffset, dstLen` | `int` |
| `AbstractBytesIO.readBuffer(ByteBuffer, int)` | `dst, len` | `int` |
| `AbstractBytesIO.readBuffer(BytesIO, int)` | `dst, len` | `int` |
| `AbstractBytesIO.readBytes()` | — | `int` |
| `AbstractBytesIO.readBytes(byte[], int, int)` | `dst, off, len` | `int` |
| `AbstractBytesIO.setBuffer(int, ByteBuffer, int)` | `offset, src, srcLen` | `int` |
| `AbstractBytesIO.setBuffer(int, BytesIO, int)` | `offset, src, srcLen` | `int` |
| `AbstractBytesIO.setBytes(int, byte[])` | `offset, src` | `void` |
| `AbstractBytesIO.setBytes(int, byte[], int, int)` | `offset, src, srcOffset, srcLen` | `void` |
| `AbstractBytesIO.writeBuffer(ByteBuffer, int)` | `src, len` | `int` |
| `AbstractBytesIO.writeBuffer(BytesIO, int)` | `src, len` | `int` |
| `AbstractBytesIO.writeBytes(byte[], int, int)` | `src, off, len` | `int` |

</details>

## Related guides {#related}

- [Byte order and unsigned reads](byte-order.md)
- [Buffers](index.md)
