---
slug: /guides/stream-boundary
sidebar_position: 2
title: "定长读取和跳过 · IOUtils"
sidebar_label: "定长读取和跳过"
description: "处理定长记录时先跳过头部再读取完整字段。readFully 在可用字节不足时抛出 EOFException，调用方可以区分截断和完整记录。"
keywords: ["Cobble", "Java 17", "cobble-lang", "IO流", "定长读取和跳过", "IOUtils", "skipFully", "readFully", "丢弃输出", "BlackHoleAppendable", "BlackHoleDataOutput", "writeObject", "flush"]
---

## 运行示例 {#example}

保存为 `src/main/java/StreamBoundaryGuide.java`。

```java
import net.hasor.cobble.io.IOUtils;

public class StreamBoundaryGuide {
    public static void main(String[] args) throws Exception {
        var in = new java.io.ByteArrayInputStream(new byte[]{0, 1, 2});
        IOUtils.skipFully(in, 1);
        byte[] pair = new byte[2];
        IOUtils.readFully(in, pair);
        System.out.println(java.util.Arrays.toString(pair));
        try {
            IOUtils.readFully(in, pair);
        } catch (java.io.EOFException e) {
            System.out.println("EOF");
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StreamBoundaryGuide
```

## 运行结果 {#result}

```text
[1, 2]
EOF
```

## 丢弃输出 {#discard-record}

同一段序列化逻辑可接收数据输出或对象输出。黑洞实现只执行写入路径，适合检查调用流程，无法校验字节内容。

保存为 `src/main/java/DiscardRecord.java`。

```java
import java.io.DataOutput;
import java.io.IOException;
import net.hasor.cobble.io.output.hole.BlackHoleAppendable;
import net.hasor.cobble.io.output.hole.BlackHoleDataOutput;
import net.hasor.cobble.io.output.hole.BlackHoleObjectOutput;
import net.hasor.cobble.io.output.hole.BlackHoleOutputStream;
import net.hasor.cobble.io.output.hole.BlackHoleWriter;

public class DiscardRecord {
    public static void main(String[] args) throws Exception {
        writeRecord(new BlackHoleDataOutput());
        try (var objects = new BlackHoleObjectOutput()) {
            writeRecord(objects);
            objects.writeObject("demo");
            objects.flush();
        }
        var bytes = new BlackHoleOutputStream();
        bytes.write(65);
        var chars = new BlackHoleWriter();
        chars.write("demo".toCharArray(), 0, 4);
        chars.flush();
        chars.close();
        new BlackHoleAppendable().append("demo");
        System.out.println("done");
    }

    static void writeRecord(DataOutput out) throws IOException {
        out.write(1);
        out.writeBoolean(true);
        out.writeByte(2);
        out.writeShort(3);
        out.writeInt(4);
        out.writeLong(5);
        out.writeFloat(1.5f);
        out.writeDouble(2.5);
        out.writeChar('A');
        out.writeBytes("id");
        out.writeChars("name");
        out.writeUTF("demo");
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DiscardRecord
```

```text
done
```

## 方法参考 {#api}

### 精确长度 {#api-exact-lengths}

普通读取或跳过要检查返回数量。必须满足指定长度时使用 Fully 结尾的方法，输入提前结束时处理 EOFException。

`net.hasor.cobble.io.IOUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `IOUtils.read(InputStream, byte[])` | `input, buffer` | `int` |
| `IOUtils.read(Reader, char[])` | `input, buffer` | `int` |
| `IOUtils.read(InputStream, byte[], int, int)` | `input, buffer, offset, length` | `int` |
| `IOUtils.read(Reader, char[], int, int)` | `input, buffer, offset, length` | `int` |
| `IOUtils.readFully(InputStream, byte[])` | `input, buffer` | `void` |
| `IOUtils.readFully(Reader, char[])` | `input, buffer` | `void` |
| `IOUtils.readFully(InputStream, byte[], int, int)` | `input, buffer, offset, length` | `void` |
| `IOUtils.readFully(Reader, char[], int, int)` | `input, buffer, offset, length` | `void` |
| `IOUtils.skip(InputStream, long)` | `input, toSkip` | `long` |
| `IOUtils.skip(Reader, long)` | `input, toSkip` | `long` |
| `IOUtils.skipFully(InputStream, long)` | `input, toSkip` | `void` |
| `IOUtils.skipFully(Reader, long)` | `input, toSkip` | `void` |

`net.hasor.cobble.io.input.ProxyReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ProxyReader.read()` | — | `int` |
| `ProxyReader.read(CharBuffer)` | `target` | `int` |
| `ProxyReader.read(char[])` | `chr` | `int` |
| `ProxyReader.read(char[], int, int)` | `chr, st, len` | `int` |
| `ProxyReader.skip(long)` | `ln` | `long` |

`net.hasor.cobble.io.input.ProxyInputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ProxyInputStream.read()` | — | `int` |
| `ProxyInputStream.read(byte[])` | `bts` | `int` |
| `ProxyInputStream.read(byte[], int, int)` | `bts, off, len` | `int` |
| `ProxyInputStream.skip(long)` | `ln` | `long` |

`net.hasor.cobble.io.input.ClosedReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ClosedReader.read()` | — | `int` |
| `ClosedReader.read(char[], int, int)` | `cbuf, off, len` | `int` |

`net.hasor.cobble.io.input.ClosedInputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ClosedInputStream.read()` | — | `int` |

## 延伸阅读 {#related}

- [复制流](streams.md)
- [IO流](index.md)
