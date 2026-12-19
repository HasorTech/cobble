---
slug: /guides/streams
sidebar_position: 1
title: "复制流 · IOUtils"
sidebar_label: "复制流"
description: "用 IOUtils.copy 复制剩余字节。第一次读到流尾，再次复制得到零。由创建流的一方负责关闭两端。"
keywords: ["Cobble", "Java 17", "基础工具", "IO流", "复制流", "cobble-lang", "IOUtils", "copy", "toByteArray", "StringReader", "BlackHoleOutputStream", "ByteArrayInputStream", "复制多行文本", "writeLines"]
---

## 运行示例 {#example}

保存为 `src/main/java/StreamsDemo.java`。

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import net.hasor.cobble.io.IOUtils;

public class StreamsDemo {
    public static void main(String[] args) throws Exception {
        try (var in = new ByteArrayInputStream(new byte[]{1, 2, 3});
             var out = new ByteArrayOutputStream()) {
            System.out.println(IOUtils.copy(in, out));
            System.out.println(Arrays.toString(out.toByteArray()));
            System.out.println(IOUtils.copy(in, out));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StreamsDemo
```

## 结果说明 {#result}

```text
3
[1, 2, 3]
0
```

第一次读到流尾，再次复制得到零。由创建流的一方负责关闭两端。

## 丢弃输出 {#discard}

只关心复制的字节数时，用 BlackHoleOutputStream 接收输出。

保存为 `src/main/java/StreamsDiscardExample.java`。

```java
import net.hasor.cobble.io.output.hole.BlackHoleOutputStream;
import net.hasor.cobble.io.IOUtils;

public class StreamsDiscardExample {
    public static void main(String[] args) throws Exception {
        var in = new java.io.ByteArrayInputStream(new byte[]{1, 2, 3});
        System.out.println(IOUtils.copy(in, new BlackHoleOutputStream()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StreamsDiscardExample
```

```text
3
```

输入仍然被完整消费，输出端没有保留副本。

## 忽略换行差异 {#comparison}

比较来自不同操作系统的文本时，可以忽略行尾编码差异。

保存为 `src/main/java/StreamsComparisonExample.java`。

```java
import net.hasor.cobble.io.IOUtils;

public class StreamsComparisonExample {
    public static void main(String[] args) throws Exception {
        var a = new java.io.StringReader("A\r\nB");
        var b = new java.io.StringReader("A\nB");
        System.out.println(IOUtils.contentEqualsIgnoreEOL(a, b));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StreamsComparisonExample
```

```text
true
```

逐行比较会忽略 CRLF 和 LF 的差异，行内空格仍然参与比较。

## 复制多行文本 {#copy-lines}

先写标题和两行数据，再按字符复制。返回值统计复制的字符数，换行也计入。

保存为 `src/main/java/CopyLines.java`。

```java
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;
import net.hasor.cobble.io.IOUtils;

public class CopyLines {
    public static void main(String[] args) throws Exception {
        var text = new StringWriter();
        IOUtils.write("id\n", text);
        IOUtils.writeLines(List.of("12", "34"), "\n", text);
        var copy = new StringWriter();
        System.out.println(IOUtils.copyLarge(new StringReader(text.toString()), copy));
        System.out.println(IOUtils.readToString(new StringReader(copy.toString())).trim());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CopyLines
```

```text
9
id
12
34
```

## 方法参考 {#api}

### 复制和比较 {#api-copy-and-compare}

copyLarge 的偏移和长度限定复制范围。contentEquals 精确比较内容，文本跨平台比较可忽略行尾差异。关闭错误需要上报时避免静默关闭。

<details>
<summary>IOUtils 的 29 个方法签名</summary>

`net.hasor.cobble.io.IOUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `IOUtils.closeQuietly(AutoCloseable)` | `closeable` | `void` |
| `IOUtils.closeQuietly(Closeable)` | `closeable` | `void` |
| `IOUtils.closeQuietly(InputStream)` | `input` | `void` |
| `IOUtils.closeQuietly(OutputStream)` | `output` | `void` |
| `IOUtils.closeQuietly(Reader)` | `input` | `void` |
| `IOUtils.closeQuietly(Selector)` | `selector` | `void` |
| `IOUtils.closeQuietly(ServerSocket)` | `sock` | `void` |
| `IOUtils.closeQuietly(Socket)` | `sock` | `void` |
| `IOUtils.closeQuietly(URLConnection)` | `conn` | `void` |
| `IOUtils.closeQuietly(Writer)` | `output` | `void` |
| `IOUtils.contentEquals(InputStream, InputStream)` | `input1, input2` | `boolean` |
| `IOUtils.contentEquals(Reader, Reader)` | `input1, input2` | `boolean` |
| `IOUtils.contentEqualsIgnoreEOL(Reader, Reader)` | `input1, input2` | `boolean` |
| `IOUtils.copy(InputStream, OutputStream)` | `input, output` | `int` |
| `IOUtils.copy(InputStream, Writer)` | `input, output` | `void` |
| `IOUtils.copy(Reader, OutputStream)` | `input, output` | `void` |
| `IOUtils.copy(Reader, Writer)` | `input, output` | `int` |
| `IOUtils.copy(InputStream, Writer, Charset)` | `input, output, encoding` | `void` |
| `IOUtils.copy(InputStream, Writer, String)` | `input, output, encoding` | `void` |
| `IOUtils.copy(Reader, OutputStream, Charset)` | `input, output, encoding` | `void` |
| `IOUtils.copy(Reader, OutputStream, String)` | `input, output, encoding` | `void` |
| `IOUtils.copyLarge(InputStream, OutputStream)` | `input, output` | `long` |
| `IOUtils.copyLarge(Reader, Writer)` | `input, output` | `long` |
| `IOUtils.copyLarge(InputStream, OutputStream, byte[])` | `input, output, buffer` | `long` |
| `IOUtils.copyLarge(Reader, Writer, char[])` | `input, output, buffer` | `long` |
| `IOUtils.copyLarge(InputStream, OutputStream, long, long)` | `input, output, inputOffset, length` | `long` |
| `IOUtils.copyLarge(Reader, Writer, long, long)` | `input, output, inputOffset, length` | `long` |
| `IOUtils.copyLarge(InputStream, OutputStream, long, long, byte[])` | `input, output, inputOffset, length, buffer` | `long` |
| `IOUtils.copyLarge(Reader, Writer, long, long, char[])` | `input, output, inputOffset, length, buffer` | `long` |

</details>

### 输入包装器 {#api-input-wrappers}

代理输入类将操作交给底层流或读取器。自动关闭包装器和已关闭的占位流用于不同生命周期。只有支持 mark 时才依赖 reset。

`net.hasor.cobble.io.input.ProxyInputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ProxyInputStream.available()` | — | `int` |
| `ProxyInputStream.close()` | — | `void` |
| `ProxyInputStream.mark(int)` | `readlimit` | `void` |
| `ProxyInputStream.markSupported()` | — | `boolean` |
| `ProxyInputStream.reset()` | — | `void` |

`net.hasor.cobble.io.input.ProxyReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ProxyReader.close()` | — | `void` |
| `ProxyReader.mark(int)` | `idx` | `void` |
| `ProxyReader.markSupported()` | — | `boolean` |
| `ProxyReader.ready()` | — | `boolean` |
| `ProxyReader.reset()` | — | `void` |

`net.hasor.cobble.io.input.AutoCloseInputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AutoCloseInputStream.close()` | — | `void` |

`net.hasor.cobble.io.input.AutoCloseReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AutoCloseReader.close()` | — | `void` |

`net.hasor.cobble.io.input.ClosedReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ClosedReader.close()` | — | `void` |

### 丢弃目标 {#api-discarding-output}

按调用方需要的类型选用字节、字符、对象或基本类型输出接口。它们不会保存结果，无法从输出端恢复已消费的数据。

<details>
<summary>BlackHoleObjectOutput 的 17 个方法签名</summary>

`net.hasor.cobble.io.output.hole.BlackHoleObjectOutput`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BlackHoleObjectOutput.close()` | — | `void` |
| `BlackHoleObjectOutput.flush()` | — | `void` |
| `BlackHoleObjectOutput.write(byte[])` | `b` | `void` |
| `BlackHoleObjectOutput.write(int)` | `b` | `void` |
| `BlackHoleObjectOutput.write(byte[], int, int)` | `b, off, len` | `void` |
| `BlackHoleObjectOutput.writeBoolean(boolean)` | `v` | `void` |
| `BlackHoleObjectOutput.writeByte(int)` | `v` | `void` |
| `BlackHoleObjectOutput.writeBytes(String)` | `s` | `void` |
| `BlackHoleObjectOutput.writeChar(int)` | `v` | `void` |
| `BlackHoleObjectOutput.writeChars(String)` | `s` | `void` |
| `BlackHoleObjectOutput.writeDouble(double)` | `v` | `void` |
| `BlackHoleObjectOutput.writeFloat(float)` | `v` | `void` |
| `BlackHoleObjectOutput.writeInt(int)` | `v` | `void` |
| `BlackHoleObjectOutput.writeLong(long)` | `v` | `void` |
| `BlackHoleObjectOutput.writeObject(Object)` | `obj` | `void` |
| `BlackHoleObjectOutput.writeShort(int)` | `v` | `void` |
| `BlackHoleObjectOutput.writeUTF(String)` | `s` | `void` |

</details>

<details>
<summary>BlackHoleDataOutput 的 14 个方法签名</summary>

`net.hasor.cobble.io.output.hole.BlackHoleDataOutput`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BlackHoleDataOutput.write(byte[])` | `b` | `void` |
| `BlackHoleDataOutput.write(int)` | `b` | `void` |
| `BlackHoleDataOutput.write(byte[], int, int)` | `b, off, len` | `void` |
| `BlackHoleDataOutput.writeBoolean(boolean)` | `v` | `void` |
| `BlackHoleDataOutput.writeByte(int)` | `v` | `void` |
| `BlackHoleDataOutput.writeBytes(String)` | `s` | `void` |
| `BlackHoleDataOutput.writeChar(int)` | `v` | `void` |
| `BlackHoleDataOutput.writeChars(String)` | `s` | `void` |
| `BlackHoleDataOutput.writeDouble(double)` | `v` | `void` |
| `BlackHoleDataOutput.writeFloat(float)` | `v` | `void` |
| `BlackHoleDataOutput.writeInt(int)` | `v` | `void` |
| `BlackHoleDataOutput.writeLong(long)` | `v` | `void` |
| `BlackHoleDataOutput.writeShort(int)` | `v` | `void` |
| `BlackHoleDataOutput.writeUTF(String)` | `s` | `void` |

</details>

`net.hasor.cobble.io.output.hole.BlackHoleAppendable`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BlackHoleAppendable.append(CharSequence)` | `csq` | `Appendable` |
| `BlackHoleAppendable.append(char)` | `c` | `Appendable` |
| `BlackHoleAppendable.append(CharSequence, int, int)` | `csq, start, end` | `Appendable` |

`net.hasor.cobble.io.output.hole.BlackHoleWriter`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BlackHoleWriter.close()` | — | `void` |
| `BlackHoleWriter.flush()` | — | `void` |
| `BlackHoleWriter.write(char[], int, int)` | `cbuf, off, len` | `void` |

`net.hasor.cobble.io.output.hole.BlackHoleOutputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BlackHoleOutputStream.write(int)` | `b` | `void` |

## 延伸阅读 {#related}

- [读写文本文件](../files/file-text.md)
- [逐行读取](line-iterator.md)
- [将 Reader 转为输入流](stream-adapters.md)
