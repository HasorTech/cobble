---
slug: /guides/stream-convert
sidebar_position: 3
title: "Convert streams and text · IOUtils"
sidebar_label: "Convert streams and text"
description: "Use the same character set when turning text into a stream and decoding it again. The byte count can differ from the character count in UTF-8."
keywords: ["Cobble", "Java 17", "cobble-lang", "I/O streams", "Convert streams and text", "IOUtils", "toInputStream", "toByteArray", "Reading and comparing characters", "Charsets", "toBufferedReader", "skip"]
---

## Run the example {#example}

Save as `src/main/java/StreamConvertGuide.java`.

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

## Output {#result}

```text
5
café
```

## Reading and comparing characters {#reader-bridge}

Skip a character prefix and read the same ASCII data as bytes. Use fresh readers for content comparisons.

Save as `src/main/java/ReaderBridge.java`.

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

## Method reference {#api}

### Conversion direction {#api-conversion-direction}

Specify the charset for decoding and use the corresponding encoding in reverse. Whole conversions hold the entire result. Copy large inputs in chunks.

<details>
<summary>IOUtils · 51 signatures</summary>

`net.hasor.cobble.io.IOUtils`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Read exact lengths](stream-boundary.md)
- [I/O streams](index.md)
