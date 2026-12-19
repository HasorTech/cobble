---
slug: /guides/buffer-stream
sidebar_position: 6
title: "缓冲区流适配 · BytesIO"
sidebar_label: "缓冲区流适配"
description: "通过 ByteBufOutputStream 和 ByteBufInputStream 对接按基本类型读写的接口。先完成写入并提交有效范围，再从同一个缓冲区读取整数。"
keywords: ["Cobble", "Java 17", "cobble-lang", "缓冲区", "缓冲区流适配", "BytesIO", "ByteBufInputStream", "ByteBufOutputStream", "writeInt", "flush", "readInt", "二进制记录", "fixed", "writeBoolean", "流位置和回读", "writeBytes"]
---

## 运行示例 {#example}

保存为 `src/main/java/BufferStreamGuide.java`。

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

## 运行结果 {#result}

```text
42
```

## 二进制记录 {#binary-record}

写入一条包含三字节整数和 UTF 文本的记录。先读有符号字段，再以无符号方式读取末尾两项。

保存为 `src/main/java/BinaryRecord.java`。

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

## 流位置和回读 {#stream-cursor}

流不支持 reset。用副本预览首行，再从原缓冲区跳过行尾，读取最后两个字节。

保存为 `src/main/java/StreamCursor.java`。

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

## 方法参考 {#api}

### 输入流视图 {#api-input-stream-view}

按 DataInput 约定选择有符号或无符号读取。先判断可读字节是否足够，再按写入顺序读取各字段。共享底层缓冲区时核对关闭策略。

<details>
<summary>ByteBufInputStream 的 26 个方法签名</summary>

`net.hasor.cobble.io.input.ByteBufInputStream`

| 方法签名 | 参数名 | 返回类型 |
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

### 输出流视图 {#api-output-stream-view}

使用配对的读写方法。writeUTF 带有自己的长度信息，普通字节写入则需要调用方约定边界。写完后再读取有效范围。

<details>
<summary>ByteBufOutputStream 的 19 个方法签名</summary>

`net.hasor.cobble.io.output.ByteBufOutputStream`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [传递字节块](buffer-copy.md)
- [缓冲区](index.md)
