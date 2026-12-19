---
slug: /guides/byte-order
sidebar_position: 4
title: "字节序和无符号读取 · BytesIO"
sidebar_label: "字节序和无符号读取"
description: "用 BytesIO 对比按偏移和按顺序读写整数、浮点数，查看字节序、读写位置、24 位整数的符号处理和无符号字段的取值。"
keywords: ["Cobble", "Java 17", "cobble-lang", "缓冲区", "字节序和无符号读取", "BytesIO", "order", "getInt16", "getUInt8", "按偏移填充字段", "fixed", "setByte", "顺序读写有符号字段", "writeByte"]
---

## 运行示例 {#example}

保存为 `src/main/java/ByteOrderGuide.java`。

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

## 运行结果 {#result}

```text
258
513
255
```

## 按偏移填充字段 {#packet-fields}

固定布局可先在各个偏移写值，再一次推进写指针并提交 30 字节。读取偏移相对当前读指针，观察最后的读位置。

保存为 `src/main/java/PacketFields.java`。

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

## 顺序读写有符号字段 {#sequential-fields}

本例的 24 位读取不会将最高位扩展为负数。重置读指针后，再将前四个字段按无符号值读取，观察负数的位模式。

保存为 `src/main/java/SequentialFields.java`。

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

## 方法参考 {#api}

### 字段宽度和位置 {#api-field-width-and-position}

方法名中的数字表示位数。UInt 返回可容纳无符号范围的较宽类型。get 和 set 按位置访问，read 和 write 顺序消费或写入。读写双方要使用同一字节序。

<details>
<summary>AbstractBytesIO 的 39 个方法签名</summary>

`net.hasor.cobble.io.bytes.AbstractBytesIO`

| 方法签名 | 参数名 | 返回类型 |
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
<summary>BytesIO 的 39 个方法签名</summary>

`net.hasor.cobble.io.bytes.BytesIO`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [标记读写位置](cursor.md)
- [缓冲区](index.md)
