---
slug: /guides/stream-convert
sidebar_position: 3
title: "转换流和文本 · IOUtils"
sidebar_label: "转换流和文本"
description: "将字符串转成输入流再读取时，在两端传入相同的字符集。UTF-8 编码下，字符个数和字节数可能不同。"
keywords: ["Cobble", "Java 17", "cobble-lang", "IO流", "转换流和文本", "IOUtils", "toInputStream", "toByteArray", "读取和比较字符", "Charsets", "toBufferedReader", "skip"]
---

## 运行示例 {#example}

保存为 `src/main/java/StreamConvertGuide.java`。

```java
import net.hasor.cobble.io.IOUtils;

public class StreamConvertGuide {
    public static void main(String[] args) throws Exception {
        var charset = java.nio.charset.StandardCharsets.UTF_8;
        try (var in = IOUtils.toInputStream("café", charset)) {
            byte[] bytes = IOUtils.toByteArray(in);
            System.out.println(bytes.length);
            System.out.println(new String(bytes, charset));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StreamConvertGuide
```

## 运行结果 {#result}

```text
5
café
```

## 读取和比较字符 {#reader-bridge}

按字符跳过前缀，再按字节读取同一段 ASCII 文本。比较内容前使用新的读取器，避免旧游标影响结果。

保存为 `src/main/java/ReaderBridge.java`。

```java
import java.io.StringReader;
import java.util.Arrays;
import net.hasor.cobble.io.Charsets;
import net.hasor.cobble.io.IOUtils;
import net.hasor.cobble.io.input.ReaderInputStream;

public class ReaderBridge {
    public static void main(String[] args) throws Exception {
        var r = IOUtils.toBufferedReader(new StringReader("id=42"));
        char[] dst = new char[2];
        System.out.println(Arrays.asList(IOUtils.skip(r, 3), IOUtils.read(r, dst), new String(dst)));
        IOUtils.closeQuietly(r);
        var cs = Charsets.toCharset("UTF-8");
        try (var in = new ReaderInputStream(new StringReader("42"), cs)) {
            System.out.println(Arrays.asList(in.read(), IOUtils.toString(in, cs)));
        }
        System.out.println(IOUtils.contentEquals(new StringReader("42"), new StringReader("42")));
        System.out.println(Arrays.toString(IOUtils.toCharArray(new StringReader("42"))));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReaderBridge
```

```text
[3, 2, 42]
[52, 2]
true
[4, 2]
```

## 方法参考 {#api}

### 编码和方向 {#api-conversion-direction}

从字节转为字符时指定解码字符集，反向转换时用对应编码。一次性转换会保留完整结果，大输入可改用分块复制。

<details>
<summary>IOUtils 的 51 个方法签名</summary>

`net.hasor.cobble.io.IOUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `IOUtils.readToString(Reader)` | `input` | `String` |
| `IOUtils.readToString(InputStream, String)` | `input, charset` | `String` |
| `IOUtils.readToString(Reader, int)` | `input, len` | `String` |
| `IOUtils.readToString(Reader, long)` | `input, len` | `String` |
| `IOUtils.toBufferedReader(Reader)` | `reader` | `BufferedReader` |
| `IOUtils.toByteArray(InputStream)` | `input` | `byte[]` |
| `IOUtils.toByteArray(Reader)` | `input` | `byte[]` |
| `IOUtils.toByteArray(URI)` | `uri` | `byte[]` |
| `IOUtils.toByteArray(URL)` | `url` | `byte[]` |
| `IOUtils.toByteArray(URLConnection)` | `urlConn` | `byte[]` |
| `IOUtils.toByteArray(InputStream, int)` | `input, size` | `byte[]` |
| `IOUtils.toByteArray(InputStream, long)` | `input, size` | `byte[]` |
| `IOUtils.toByteArray(Reader, Charset)` | `input, encoding` | `byte[]` |
| `IOUtils.toByteArray(Reader, String)` | `input, encoding` | `byte[]` |
| `IOUtils.toCharArray(InputStream)` | `is` | `char[]` |
| `IOUtils.toCharArray(Reader)` | `input` | `char[]` |
| `IOUtils.toCharArray(InputStream, Charset)` | `is, encoding` | `char[]` |
| `IOUtils.toCharArray(InputStream, String)` | `is, encoding` | `char[]` |
| `IOUtils.toInputStream(CharSequence)` | `input` | `InputStream` |
| `IOUtils.toInputStream(String)` | `input` | `InputStream` |
| `IOUtils.toInputStream(CharSequence, Charset)` | `input, encoding` | `InputStream` |
| `IOUtils.toInputStream(CharSequence, String)` | `input, encoding` | `InputStream` |
| `IOUtils.toInputStream(String, Charset)` | `input, encoding` | `InputStream` |
| `IOUtils.toInputStream(String, String)` | `input, encoding` | `InputStream` |
| `IOUtils.toString(InputStream)` | `input` | `String` |
| `IOUtils.toString(Reader)` | `input` | `String` |
| `IOUtils.toString(URI)` | `uri` | `String` |
| `IOUtils.toString(URL)` | `url` | `String` |
| `IOUtils.toString(InputStream, Charset)` | `input, encoding` | `String` |
| `IOUtils.toString(InputStream, String)` | `input, encoding` | `String` |
| `IOUtils.toString(URI, Charset)` | `uri, encoding` | `String` |
| `IOUtils.toString(URI, String)` | `uri, encoding` | `String` |
| `IOUtils.toString(URL, Charset)` | `url, encoding` | `String` |
| `IOUtils.toString(URL, String)` | `url, encoding` | `String` |
| `IOUtils.toString(byte[], String)` | `input, encoding` | `String` |
| `IOUtils.write(CharSequence, OutputStream)` | `data, output` | `void` |
| `IOUtils.write(CharSequence, Writer)` | `data, output` | `void` |
| `IOUtils.write(String, OutputStream)` | `data, output` | `void` |
| `IOUtils.write(String, Writer)` | `data, output` | `void` |
| `IOUtils.write(byte[], OutputStream)` | `data, output` | `void` |
| `IOUtils.write(byte[], Writer)` | `data, output` | `void` |
| `IOUtils.write(char[], OutputStream)` | `data, output` | `void` |
| `IOUtils.write(char[], Writer)` | `data, output` | `void` |
| `IOUtils.write(CharSequence, OutputStream, Charset)` | `data, output, encoding` | `void` |
| `IOUtils.write(CharSequence, OutputStream, String)` | `data, output, encoding` | `void` |
| `IOUtils.write(String, OutputStream, Charset)` | `data, output, encoding` | `void` |
| `IOUtils.write(String, OutputStream, String)` | `data, output, encoding` | `void` |
| `IOUtils.write(byte[], Writer, Charset)` | `data, output, encoding` | `void` |
| `IOUtils.write(byte[], Writer, String)` | `data, output, encoding` | `void` |
| `IOUtils.write(char[], OutputStream, Charset)` | `data, output, encoding` | `void` |
| `IOUtils.write(char[], OutputStream, String)` | `data, output, encoding` | `void` |

</details>

## 延伸阅读 {#related}

- [定长读取和跳过](stream-boundary.md)
- [IO流](index.md)
