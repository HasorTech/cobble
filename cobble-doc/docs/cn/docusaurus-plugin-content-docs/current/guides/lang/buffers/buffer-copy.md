---
slug: /guides/buffer-copy
sidebar_position: 5
title: "传递字节块 · BytesIO"
sidebar_label: "传递字节块"
description: "复制缓冲区中的一段数据时，先检查有效范围，再按偏移量读取。绝对位置访问保留读游标，顺序读取则会消费对应字节。"
keywords: ["Cobble", "Java 17", "cobble-lang", "缓冲区", "传递字节块", "BytesIO", "getBytes", "readBytes", "缓冲区之间传输", "fixed", "NIO 通道传输"]
---

## 运行示例 {#example}

保存为 `src/main/java/BufferCopyGuide.java`。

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

## 运行结果 {#result}

```text
[4, 5]
3
1
```

## 缓冲区之间传输 {#transfer-buffers}

先按偏移复制，再顺序传输。每次切换读写角色之前提交目标缓冲区，比较传输长度和最终字节。

保存为 `src/main/java/TransferBuffers.java`。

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

## NIO 通道传输 {#channel-transfer}

使用 ByteBuffer 作为通道的源和目标。检查返回字节数以及目标数组的顺序。

保存为 `src/main/java/ChannelTransfer.java`。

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

## 方法参考 {#api}

### 块传输 {#api-block-transfer}

get 和 set 使用显式位置，read 和 write 使用当前游标。传入目标数组时区分缓冲区偏移和目标数组偏移，按实际传输量推进下一次操作。

<details>
<summary>BytesIO 的 27 个方法签名</summary>

`net.hasor.cobble.io.bytes.BytesIO`

| 方法签名 | 参数名 | 返回类型 |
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
<summary>AbstractBytesIO 的 15 个方法签名</summary>

`net.hasor.cobble.io.bytes.AbstractBytesIO`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [字节序和无符号读取](byte-order.md)
- [缓冲区](index.md)
