---
slug: /guides/streams
sidebar_position: 1
title: "Copy streams · IOUtils"
sidebar_label: "Copy streams"
description: "IOUtils.copy transfers the remaining bytes. A second copy returns zero after reaching the end. The caller owns both streams and closes them here."
keywords: ["Cobble", "Java 17", "Basic utilities", "I/O streams", "Copy streams", "cobble-lang", "IOUtils", "copy", "toByteArray", "StringReader", "BlackHoleOutputStream", "ByteArrayInputStream", "Copying lines", "writeLines"]
---

## Run the example {#example}

Save the class as `src/main/java/StreamsDemo.java`.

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

## Reading the result {#result}

```text
3
[1, 2, 3]
0
```

A second copy returns zero after reaching the end. The caller owns both streams and closes them here.

## Discard output {#discard}

Use BlackHoleOutputStream when only the number of copied bytes matters.

Save as `src/main/java/StreamsDiscardExample.java`.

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

The input is consumed in full without storing a second copy.

## Ignore line-ending differences {#comparison}

Compare text from different platforms while ignoring line endings.

Save as `src/main/java/StreamsComparisonExample.java`.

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

Line comparison ignores CRLF versus LF while preserving spaces within a line.

## Copying lines {#copy-lines}

Write a header and two rows, then copy characters. The count includes line breaks.

Save as `src/main/java/CopyLines.java`.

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

## Method reference {#api}

### Copy and compare {#api-copy-and-compare}

Offsets and lengths restrict a large copy. contentEquals compares content exactly. Text comparison can ignore line endings. Avoid silent close when failures must be reported.

<details>
<summary>IOUtils · 29 signatures</summary>

`net.hasor.cobble.io.IOUtils`

| Signature | Parameters | Returns |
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

### Input wrappers {#api-input-wrappers}

Proxies delegate to a stream or reader. Auto-closing wrappers and already-closed placeholders model different lifetimes. Check mark support before relying on reset.

`net.hasor.cobble.io.input.ProxyInputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ProxyInputStream.available()` | — | `int` |
| `ProxyInputStream.close()` | — | `void` |
| `ProxyInputStream.mark(int)` | `readlimit` | `void` |
| `ProxyInputStream.markSupported()` | — | `boolean` |
| `ProxyInputStream.reset()` | — | `void` |

`net.hasor.cobble.io.input.ProxyReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ProxyReader.close()` | — | `void` |
| `ProxyReader.mark(int)` | `idx` | `void` |
| `ProxyReader.markSupported()` | — | `boolean` |
| `ProxyReader.ready()` | — | `boolean` |
| `ProxyReader.reset()` | — | `void` |

`net.hasor.cobble.io.input.AutoCloseInputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AutoCloseInputStream.close()` | — | `void` |

`net.hasor.cobble.io.input.AutoCloseReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AutoCloseReader.close()` | — | `void` |

`net.hasor.cobble.io.input.ClosedReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClosedReader.close()` | — | `void` |

### Discarding output {#api-discarding-output}

Choose a byte, character, object or primitive output interface to suit the producer. These sinks retain no recoverable copy.

<details>
<summary>BlackHoleObjectOutput · 17 signatures</summary>

`net.hasor.cobble.io.output.hole.BlackHoleObjectOutput`

| Signature | Parameters | Returns |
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
<summary>BlackHoleDataOutput · 14 signatures</summary>

`net.hasor.cobble.io.output.hole.BlackHoleDataOutput`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BlackHoleAppendable.append(CharSequence)` | `csq` | `Appendable` |
| `BlackHoleAppendable.append(char)` | `c` | `Appendable` |
| `BlackHoleAppendable.append(CharSequence, int, int)` | `csq, start, end` | `Appendable` |

`net.hasor.cobble.io.output.hole.BlackHoleWriter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BlackHoleWriter.close()` | — | `void` |
| `BlackHoleWriter.flush()` | — | `void` |
| `BlackHoleWriter.write(char[], int, int)` | `cbuf, off, len` | `void` |

`net.hasor.cobble.io.output.hole.BlackHoleOutputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BlackHoleOutputStream.write(int)` | `b` | `void` |

## Related guides {#related}

- [Access text files](../files/file-text.md)
- [Iterate over lines](line-iterator.md)
- [Adapt a Reader](stream-adapters.md)
