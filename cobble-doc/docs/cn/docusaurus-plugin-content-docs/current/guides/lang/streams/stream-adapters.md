---
slug: /guides/stream-adapters
sidebar_position: 5
title: "将 Reader 转为输入流 · ReaderInputStream"
sidebar_label: "将 Reader 转为输入流"
description: "当下游只接收 InputStream 时，用 ReaderInputStream 将字符编码为 UTF-8 字节。示例中一个字符占两个字节。"
keywords: ["Cobble", "Java 17", "基础工具", "IO流", "将 Reader 转为输入流", "cobble-lang", "ReaderInputStream", "字节和字符回放", "AutoCloseInputStream", "AutoCloseReader", "markSupported", "available"]
---

## 运行示例 {#example}

保存为 `src/main/java/StreamAdaptersDemo.java`。

```java
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.io.input.ReaderInputStream;

public class StreamAdaptersDemo {
    public static void main(String[] args) throws Exception {
        var text = new StringReader("é");
        try (var in = new ReaderInputStream(text, StandardCharsets.UTF_8)) {
            System.out.println(in.readAllBytes().length);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=StreamAdaptersDemo
```

## 结果说明 {#result}

```text
2
```

示例中一个字符占两个字节。

## 字节和字符回放 {#proxy-replay}

底层流支持标记时，代理可跳过首项再回放。关闭后使用空输入对象演示结束标记。

保存为 `src/main/java/ProxyReplay.java`。

```java
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.util.Arrays;
import net.hasor.cobble.io.input.AutoCloseInputStream;
import net.hasor.cobble.io.input.AutoCloseReader;
import net.hasor.cobble.io.input.ClosedInputStream;
import net.hasor.cobble.io.input.ClosedReader;
import net.hasor.cobble.io.input.ProxyInputStream;
import net.hasor.cobble.io.input.ProxyReader;

public class ProxyReplay {
    public static void main(String[] args) throws Exception {
        try (var in = new ProxyInputStream(new ByteArrayInputStream(new byte[]{1, 2})) {};
             var r = new ProxyReader(new StringReader("ab")) {}) {
            System.out.println(Arrays.asList(
                    in.markSupported(), in.available(), r.markSupported(), r.ready()));
            in.mark(2);
            r.mark(2);
            System.out.println(Arrays.asList(in.skip(1), in.read(), r.skip(1), (char) r.read()));
            in.reset();
            r.reset();
            System.out.println(Arrays.asList(in.read(), (char) r.read()));
        }
        new AutoCloseInputStream(new ByteArrayInputStream(new byte[0])).close();
        new AutoCloseReader(new StringReader("")).close();
        var empty = ClosedReader.CLOSED_READER_STREAM;
        System.out.println(Arrays.asList(
                ClosedInputStream.CLOSED_INPUT_STREAM.read(), empty.read(new char[1], 0, 1)));
        empty.close();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyReplay
```

```text
[true, 2, true, true]
[1, 2, 1, b]
[1, a]
[-1, -1]
```

## 方法参考 {#api}

### 字符编码 {#api-character-encoding}

ReaderInputStream 把字符编码成字节。使用带数组偏移量的重载时按实际读取长度取数据。Charsets 将名称或字符集对象转换为可用字符集。

`net.hasor.cobble.io.input.ReaderInputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ReaderInputStream.close()` | — | `void` |
| `ReaderInputStream.read()` | — | `int` |
| `ReaderInputStream.read(byte[])` | `b` | `int` |
| `ReaderInputStream.read(byte[], int, int)` | `b, off, len` | `int` |

`net.hasor.cobble.io.Charsets`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Charsets.toCharset(Charset)` | `charset` | `Charset` |
| `Charsets.toCharset(String)` | `charset` | `Charset` |

## 延伸阅读 {#related}

- [将输出流接到 Writer](writer-stream.md)
- [超过阈值后写入文件](deferred-stream.md)
- [复制流](streams.md)
