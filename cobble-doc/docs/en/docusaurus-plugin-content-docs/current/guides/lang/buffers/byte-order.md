---
slug: /guides/byte-order
sidebar_position: 4
title: "Byte order and unsigned reads · BytesIO"
sidebar_label: "Byte order and unsigned reads"
description: "Compare indexed and sequential BytesIO operations for integers and floats. Inspect byte order, cursor movement, unsigned values and 24-bit reads."
keywords: ["Cobble", "Java 17", "cobble-lang", "Buffers", "Byte order and unsigned reads", "BytesIO", "order", "getInt16", "getUInt8", "Populate by offset", "fixed", "setByte", "Sequential signed fields", "writeByte"]
---

## Run the example {#example}

Save as `src/main/java/ByteOrderGuide.java`.

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class ByteOrderGuide {
    public static void main(String[] args) throws Exception {
        try (var buf = BytesIO.wrap(new byte[]{1, 2, -1})) {
            buf.order(java.nio.ByteOrder.BIG_ENDIAN);
            System.out.println(buf.getInt16(0));
            buf.order(java.nio.ByteOrder.LITTLE_ENDIAN);
            System.out.println(buf.getInt16(0));
            System.out.println(buf.getUInt8(2));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ByteOrderGuide
```

## Output {#result}

```text
258
513
255
```

## Populate by offset {#packet-fields}

Fill offsets in a fixed layout before advancing the writer and committing 30 bytes. Read offsets are relative to the current reader. Check the final reader position.

Save as `src/main/java/PacketFields.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.io.bytes.BytesIO;

public class PacketFields {
    public static void main(String[] args) throws Exception {
        try (BytesIO b = BytesIO.fixed(30)) {
            b.setByte(0, (byte) -1);
            b.setInt16(1, (short) -2);
            b.setInt24(3, -3);
            b.setInt32(6, 4);
            b.setInt64(10, 5L);
            b.setFloat32(18, 1.5f);
            b.setFloat64(22, 2.5d);
            b.skipWritableBytes(30).markWriter();
            System.out.println(Arrays.asList(b.order(), b.getByte(0), b.getInt16(1), b.getInt24(3)));
            System.out.println(Arrays.asList(
                    b.getInt32(6), b.getInt64(10), b.getFloat32(18), b.getFloat64(22)));
            System.out.println(Arrays.asList(
                    b.getUInt8(0), b.getUInt16(1), b.getUInt24(3), b.getUInt32(6)));
            System.out.println(b.readerIndex());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PacketFields
```

```text
[BIG_ENDIAN, -1, -2, 16777213]
[4, 5, 1.5, 2.5]
[255, 65534, 16777213, 4]
0
```

## Sequential signed fields {#sequential-fields}

The 24-bit read here does not sign-extend the top bit. Reset the reader and reinterpret the first four fields as unsigned values to inspect negative bit patterns.

Save as `src/main/java/SequentialFields.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.io.bytes.BytesIO;

public class SequentialFields {
    public static void main(String[] args) throws Exception {
        try (BytesIO b = BytesIO.fixed(34)) {
            b.writeByte((byte) -1);
            b.writeInt16((short) -2);
            b.writeInt24(-3);
            b.writeInt32(4);
            b.writeInt64(5L);
            b.writeFloat32(1.5f);
            b.writeFloat64(2.5d);
            b.writeUInt32(4294967295L);
            b.markWriter();
            System.out.println(Arrays.asList(b.readByte(), b.readInt16(), b.readInt24(), b.readInt32()));
            System.out.println(Arrays.asList(
                    b.readInt64(), b.readFloat32(), b.readFloat64(), b.readUInt32()));
            b.resetReader();
            System.out.println(Arrays.asList(
                    b.readUInt8(), b.readUInt16(), b.readUInt24(), b.readUInt32()));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SequentialFields
```

```text
[-1, -2, 16777213, 4]
[5, 1.5, 2.5, 4294967295]
[255, 65534, 16777213, 4]
```

## Method reference {#api}

### Field width and position {#api-field-width-and-position}

Numeric suffixes are widths in bits. UInt reads widen the result. Use get and set for indexed access and read and write for sequential access. Match byte order on both sides.

<details>
<summary>AbstractBytesIO · 39 signatures</summary>

`net.hasor.cobble.io.bytes.AbstractBytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractBytesIO.getByte(int)` | `offset` | `byte` |
| `AbstractBytesIO.getFloat32(int)` | `offset` | `float` |
| `AbstractBytesIO.getFloat64(int)` | `offset` | `double` |
| `AbstractBytesIO.getInt16(int)` | `offset` | `short` |
| `AbstractBytesIO.getInt24(int)` | `offset` | `int` |
| `AbstractBytesIO.getInt32(int)` | `offset` | `int` |
| `AbstractBytesIO.getInt64(int)` | `offset` | `long` |
| `AbstractBytesIO.getUInt16(int)` | `offset` | `int` |
| `AbstractBytesIO.getUInt24(int)` | `offset` | `int` |
| `AbstractBytesIO.getUInt32(int)` | `offset` | `long` |
| `AbstractBytesIO.getUInt8(int)` | `offset` | `short` |
| `AbstractBytesIO.order()` | — | `ByteOrder` |
| `AbstractBytesIO.order(ByteOrder)` | `newOrder` | `BytesIO` |
| `AbstractBytesIO.readByte()` | — | `byte` |
| `AbstractBytesIO.readFloat32()` | — | `float` |
| `AbstractBytesIO.readFloat64()` | — | `double` |
| `AbstractBytesIO.readInt16()` | — | `short` |
| `AbstractBytesIO.readInt24()` | — | `int` |
| `AbstractBytesIO.readInt32()` | — | `int` |
| `AbstractBytesIO.readInt64()` | — | `long` |
| `AbstractBytesIO.readUInt16()` | — | `int` |
| `AbstractBytesIO.readUInt24()` | — | `int` |
| `AbstractBytesIO.readUInt32()` | — | `long` |
| `AbstractBytesIO.readUInt8()` | — | `short` |
| `AbstractBytesIO.setByte(int, byte)` | `offset, n` | `void` |
| `AbstractBytesIO.setFloat32(int, float)` | `offset, n` | `void` |
| `AbstractBytesIO.setFloat64(int, double)` | `offset, n` | `void` |
| `AbstractBytesIO.setInt16(int, short)` | `offset, n` | `void` |
| `AbstractBytesIO.setInt24(int, int)` | `offset, n` | `void` |
| `AbstractBytesIO.setInt32(int, int)` | `offset, n` | `void` |
| `AbstractBytesIO.setInt64(int, long)` | `offset, n` | `void` |
| `AbstractBytesIO.writeByte(byte)` | `n` | `void` |
| `AbstractBytesIO.writeFloat32(float)` | `n` | `void` |
| `AbstractBytesIO.writeFloat64(double)` | `n` | `void` |
| `AbstractBytesIO.writeInt16(short)` | `n` | `void` |
| `AbstractBytesIO.writeInt24(int)` | `n` | `void` |
| `AbstractBytesIO.writeInt32(int)` | `n` | `void` |
| `AbstractBytesIO.writeInt64(long)` | `n` | `void` |
| `AbstractBytesIO.writeUInt32(long)` | `n` | `void` |

</details>

<details>
<summary>BytesIO · 39 signatures</summary>

`net.hasor.cobble.io.bytes.BytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BytesIO.getByte(int)` | `offset` | `byte` |
| `BytesIO.getFloat32(int)` | `offset` | `float` |
| `BytesIO.getFloat64(int)` | `offset` | `double` |
| `BytesIO.getInt16(int)` | `offset` | `short` |
| `BytesIO.getInt24(int)` | `offset` | `int` |
| `BytesIO.getInt32(int)` | `offset` | `int` |
| `BytesIO.getInt64(int)` | `offset` | `long` |
| `BytesIO.getUInt16(int)` | `offset` | `int` |
| `BytesIO.getUInt24(int)` | `offset` | `int` |
| `BytesIO.getUInt32(int)` | `offset` | `long` |
| `BytesIO.getUInt8(int)` | `offset` | `short` |
| `BytesIO.order()` | — | `ByteOrder` |
| `BytesIO.order(ByteOrder)` | `newOrder` | `BytesIO` |
| `BytesIO.readByte()` | — | `byte` |
| `BytesIO.readFloat32()` | — | `float` |
| `BytesIO.readFloat64()` | — | `double` |
| `BytesIO.readInt16()` | — | `short` |
| `BytesIO.readInt24()` | — | `int` |
| `BytesIO.readInt32()` | — | `int` |
| `BytesIO.readInt64()` | — | `long` |
| `BytesIO.readUInt16()` | — | `int` |
| `BytesIO.readUInt24()` | — | `int` |
| `BytesIO.readUInt32()` | — | `long` |
| `BytesIO.readUInt8()` | — | `short` |
| `BytesIO.setByte(int, byte)` | `offset, n` | `void` |
| `BytesIO.setFloat32(int, float)` | `offset, n` | `void` |
| `BytesIO.setFloat64(int, double)` | `offset, n` | `void` |
| `BytesIO.setInt16(int, short)` | `offset, n` | `void` |
| `BytesIO.setInt24(int, int)` | `offset, n` | `void` |
| `BytesIO.setInt32(int, int)` | `offset, n` | `void` |
| `BytesIO.setInt64(int, long)` | `offset, n` | `void` |
| `BytesIO.writeByte(byte)` | `n` | `void` |
| `BytesIO.writeFloat32(float)` | `n` | `void` |
| `BytesIO.writeFloat64(double)` | `n` | `void` |
| `BytesIO.writeInt16(short)` | `n` | `void` |
| `BytesIO.writeInt24(int)` | `n` | `void` |
| `BytesIO.writeInt32(int)` | `n` | `void` |
| `BytesIO.writeInt64(long)` | `n` | `void` |
| `BytesIO.writeUInt32(long)` | `n` | `void` |

</details>

## Related guides {#related}

- [Mark buffer positions](cursor.md)
- [Buffers](index.md)
