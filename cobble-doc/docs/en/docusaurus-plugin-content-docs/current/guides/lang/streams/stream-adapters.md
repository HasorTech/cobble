---
slug: /guides/stream-adapters
sidebar_position: 5
title: "Adapt a Reader · ReaderInputStream"
sidebar_label: "Adapt a Reader"
description: "Adapt a Reader to an API expecting InputStream. ReaderInputStream encodes the text as UTF-8. One accented character produces two bytes here."
keywords: ["Cobble", "Java 17", "Basic utilities", "I/O streams", "Adapt a Reader", "cobble-lang", "ReaderInputStream", "Byte and character replay", "AutoCloseInputStream", "AutoCloseReader", "markSupported", "available"]
---

## Run the example {#example}

Save the class as `src/main/java/StreamAdaptersDemo.java`.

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

## Reading the result {#result}

```text
2
```

ReaderInputStream encodes the text as UTF-8. One accented character produces two bytes here.

## Byte and character replay {#proxy-replay}

Replay marked byte and character sources through their proxies. Closed sources illustrate the end marker.

Save as `src/main/java/ProxyReplay.java`.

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

## Method reference {#api}

### Character encoding {#api-character-encoding}

ReaderInputStream encodes characters as bytes. Use the returned count for array reads with offsets. Charsets resolves a name or charset object.

`net.hasor.cobble.io.input.ReaderInputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ReaderInputStream.close()` | — | `void` |
| `ReaderInputStream.read()` | — | `int` |
| `ReaderInputStream.read(byte[])` | `b` | `int` |
| `ReaderInputStream.read(byte[], int, int)` | `b, off, len` | `int` |

`net.hasor.cobble.io.Charsets`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Charsets.toCharset(Charset)` | `charset` | `Charset` |
| `Charsets.toCharset(String)` | `charset` | `Charset` |

## Related guides {#related}

- [Adapt a Writer](writer-stream.md)
- [Spill data to disk](deferred-stream.md)
- [Copy streams](streams.md)
