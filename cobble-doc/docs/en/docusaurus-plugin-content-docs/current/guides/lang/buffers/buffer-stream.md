---
slug: /guides/buffer-stream
sidebar_position: 6
title: "Use buffer-backed streams · BytesIO"
sidebar_label: "Use buffer-backed streams"
description: "Use ByteBufOutputStream and ByteBufInputStream with APIs that read and write primitive values. Commit the bytes before reading an integer from the same buffer."
keywords: ["Cobble", "Java 17", "cobble-lang", "Buffers", "Use buffer-backed streams", "BytesIO", "ByteBufInputStream", "ByteBufOutputStream", "writeInt", "flush", "readInt", "Binary records", "fixed", "writeBoolean", "Stream positions and replay", "writeBytes"]
---

## Run the example {#example}

Save as `src/main/java/BufferStreamGuide.java`.

```java
import net.hasor.cobble.io.bytes.BytesIO;
import net.hasor.cobble.io.input.ByteBufInputStream;
import net.hasor.cobble.io.output.ByteBufOutputStream;

public class BufferStreamGuide {
    public static void main(String[] args) throws Exception {
        try (var buf = BytesIO.fixed(32)) {
            var out = new ByteBufOutputStream(buf);
            out.writeInt(42);
            out.flush();
            buf.markWriter();
            var in = new ByteBufInputStream(buf, false);
            System.out.println(in.readInt());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BufferStreamGuide
```

## Output {#result}

```text
42
```

## Binary records {#binary-record}

Write a record containing a three-byte integer and UTF text. Read the signed fields first and decode the last two fields as unsigned.

Save as `src/main/java/BinaryRecord.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.io.bytes.BytesIO;
import net.hasor.cobble.io.input.ByteBufInputStream;
import net.hasor.cobble.io.output.ByteBufOutputStream;

public class BinaryRecord {
    public static void main(String[] args) throws Exception {
        try (BytesIO b = BytesIO.fixed(80)) {
            var out = new ByteBufOutputStream(b);
            out.writeBoolean(true);
            out.writeByte(-1);
            out.writeShort(-2);
            out.writeMedium(300);
            out.writeChar('A');
            out.writeLong(42L);
            out.writeFloat(1.5f);
            out.writeDouble(2.25);
            out.writeUTF("ok");
            out.write(255);
            out.writeShort(65535);
            System.out.println(Arrays.asList(out.buffer() == b, out.writtenBytes()));
            b.markWriter();
            try (var in = new ByteBufInputStream(b, false)) {
                System.out.println(Arrays.asList(
                        in.readBoolean(), in.readByte(), in.readShort(), in.readMedium()));
                System.out.println(Arrays.asList(
                        in.readChar(), in.readLong(), in.readFloat(), in.readDouble()));
                System.out.println(Arrays.asList(
                        in.readUTF(), in.readUnsignedByte(), in.readUnsignedShort()));
            }
            out.close();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BinaryRecord
```

```text
[true, 44]
[true, -1, -2, 300]
[A, 42, 1.5, 2.25]
[ok, 255, 65535]
```

## Stream positions and replay {#stream-cursor}

Preview the first line using a copy because reset is unsupported. Skip to the final two bytes on the original stream.

Save as `src/main/java/StreamCursor.java`.

```java
import java.io.IOException;
import java.util.Arrays;
import net.hasor.cobble.io.bytes.BytesIO;
import net.hasor.cobble.io.input.ByteBufInputStream;
import net.hasor.cobble.io.output.ByteBufOutputStream;

public class StreamCursor {
    public static void main(String[] args) throws Exception {
        try (BytesIO b = BytesIO.fixed(32)) {
            var out = new ByteBufOutputStream(b);
            out.writeBytes("abc\n");
            out.writeChars("Z");
            b.markWriter();
            System.out.println(b.expectLine());
            try (BytesIO copy = b.copy()) {
                try (var preview = new ByteBufInputStream(copy, false)) {
                    System.out.println(preview.readLine());
                }
            }
            try (var in = new ByteBufInputStream(b, false)) {
                System.out.println(Arrays.asList(in.markSupported(), in.available()));
                in.mark(6);
                try {
                in.reset();
            } catch (IOException unsupported) {
                System.out.println("no reset");
            }
                System.out.println(Arrays.asList(in.read(), in.skip(2), in.skipBytes(1)));
                byte[] tail = new byte[2];
                in.readFully(tail);
                System.out.println(Arrays.asList(Arrays.toString(tail), in.readBytes()));
            }
            out.close();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StreamCursor
```

```text
3
abc
[false, 6]
no reset
[97, 2, 1]
[[0, 90], 0]
```

## Method reference {#api}

### Input stream view {#api-input-stream-view}

Choose signed or unsigned DataInput reads. Check available bytes before decoding fields in write order and choose the close policy for shared buffers.

<details>
<summary>ByteBufInputStream · 26 signatures</summary>

`net.hasor.cobble.io.input.ByteBufInputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ByteBufInputStream.available()` | — | `int` |
| `ByteBufInputStream.close()` | — | `void` |
| `ByteBufInputStream.mark(int)` | `readlimit` | `void` |
| `ByteBufInputStream.markSupported()` | — | `boolean` |
| `ByteBufInputStream.read()` | — | `int` |
| `ByteBufInputStream.read(byte[], int, int)` | `b, off, len` | `int` |
| `ByteBufInputStream.readBoolean()` | — | `boolean` |
| `ByteBufInputStream.readByte()` | — | `byte` |
| `ByteBufInputStream.readBytes()` | — | `int` |
| `ByteBufInputStream.readChar()` | — | `char` |
| `ByteBufInputStream.readDouble()` | — | `double` |
| `ByteBufInputStream.readFloat()` | — | `float` |
| `ByteBufInputStream.readFully(byte[])` | `b` | `void` |
| `ByteBufInputStream.readFully(byte[], int, int)` | `b, off, len` | `void` |
| `ByteBufInputStream.readInt()` | — | `int` |
| `ByteBufInputStream.readLine()` | — | `String` |
| `ByteBufInputStream.readLine(Charset)` | `charset` | `String` |
| `ByteBufInputStream.readLong()` | — | `long` |
| `ByteBufInputStream.readMedium()` | — | `int` |
| `ByteBufInputStream.readShort()` | — | `short` |
| `ByteBufInputStream.readUnsignedByte()` | — | `int` |
| `ByteBufInputStream.readUnsignedShort()` | — | `int` |
| `ByteBufInputStream.readUTF()` | — | `String` |
| `ByteBufInputStream.reset()` | — | `void` |
| `ByteBufInputStream.skip(long)` | `n` | `long` |
| `ByteBufInputStream.skipBytes(int)` | `n` | `int` |

</details>

### Output stream view {#api-output-stream-view}

Pair the reader with the corresponding writer. writeUTF includes length information. Plain byte writes require a separate framing convention.

<details>
<summary>ByteBufOutputStream · 19 signatures</summary>

`net.hasor.cobble.io.output.ByteBufOutputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ByteBufOutputStream.buffer()` | — | `BytesIO` |
| `ByteBufOutputStream.close()` | — | `void` |
| `ByteBufOutputStream.flush()` | — | `void` |
| `ByteBufOutputStream.write(byte[])` | `b` | `void` |
| `ByteBufOutputStream.write(int)` | `b` | `void` |
| `ByteBufOutputStream.write(byte[], int, int)` | `b, off, len` | `void` |
| `ByteBufOutputStream.writeBoolean(boolean)` | `v` | `void` |
| `ByteBufOutputStream.writeByte(int)` | `v` | `void` |
| `ByteBufOutputStream.writeBytes(String)` | `s` | `void` |
| `ByteBufOutputStream.writeChar(int)` | `v` | `void` |
| `ByteBufOutputStream.writeChars(String)` | `s` | `void` |
| `ByteBufOutputStream.writeDouble(double)` | `v` | `void` |
| `ByteBufOutputStream.writeFloat(float)` | `v` | `void` |
| `ByteBufOutputStream.writeInt(int)` | `v` | `void` |
| `ByteBufOutputStream.writeLong(long)` | `v` | `void` |
| `ByteBufOutputStream.writeMedium(int)` | `v` | `void` |
| `ByteBufOutputStream.writeShort(int)` | `v` | `void` |
| `ByteBufOutputStream.writeUTF(String)` | `s` | `void` |
| `ByteBufOutputStream.writtenBytes()` | — | `int` |

</details>

## Related guides {#related}

- [Transfer byte blocks](buffer-copy.md)
- [Buffers](index.md)
