---
slug: /guides/base64-stream
sidebar_position: 4
title: "Stream Base64 data · Base64InputStream"
sidebar_label: "Stream Base64 data"
description: "Cobble Base64InputStream · Feed chunks to the same Base64OutputStream. Call finish after the last chunk to pad the incomplete group, then read back the decoded bytes."
keywords: ["Cobble", "Java 17", "Codecs", "Text encodings", "Stream Base64 data", "cobble-lang", "Base64InputStream", "Base64OutputStream", "write", "finish", "Encoded length and replay"]
---

## Run the example {#example}

Save the class as `src/main/java/Base64StreamDemo.java`.

```java
import java.io.StringWriter;
import java.util.Arrays;
import net.hasor.cobble.io.input.Base64InputStream;
import net.hasor.cobble.io.output.Base64OutputStream;

public class Base64StreamDemo {
    public static void main(String[] args) throws Exception {
        var text = new StringWriter();
        try (var out = new Base64OutputStream(76, text)) {
            out.write(new byte[]{1, 2});
            out.write(new byte[]{3, 4});
            out.finish();
        }
        System.out.println(text.toString());
        try (var in = new Base64InputStream(text.toString())) {
            System.out.println(Arrays.toString(in.readAllBytes()));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=Base64StreamDemo
```

## Reading the result {#result}

```text
AQIDBA==
[1, 2, 3, 4]
```

Call finish after the last chunk to pad the incomplete group, then read back the decoded bytes.

## Encoded length and replay {#replay-base64}

Call finish before close to emit pending data. Mark the decoded start, skip one byte and reset to compare positions.

Save as `src/main/java/ReplayBase64.java`.

```java
import java.io.StringWriter;
import java.util.Arrays;
import net.hasor.cobble.io.input.Base64InputStream;
import net.hasor.cobble.io.output.Base64OutputStream;

public class ReplayBase64 {
    public static void main(String[] args) throws Exception {
        StringWriter text = new StringWriter();
        var encoder = new Base64OutputStream(76, text);
        encoder.write(new byte[]{65, 66, 67});
        encoder.finish();
        encoder.close();
        System.out.println(Arrays.asList(text.toString().trim(), encoder.getTotalCharsWritten()));
        try (var in = new Base64InputStream(text.toString().trim())) {
            System.out.println(Arrays.asList(in.available(), in.markSupported()));
            in.mark(3);
            System.out.println(Arrays.asList(in.skip(1), in.read()));
            in.reset();
            System.out.println(in.read());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReplayBase64
```

```text
[QUJD, 4]
[3, true]
[1, 66]
65
```

## Method reference {#api}

### Finalizing the last group {#api-finalizing-the-last-group}

Finish the output before using the last encoded group. Read input to end of stream and rely on reset only when markSupported permits it.

`net.hasor.cobble.io.input.Base64InputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Base64InputStream.available()` | — | `int` |
| `Base64InputStream.close()` | — | `void` |
| `Base64InputStream.mark(int)` | `readAheadLimit` | `void` |
| `Base64InputStream.markSupported()` | — | `boolean` |
| `Base64InputStream.read()` | — | `int` |
| `Base64InputStream.read(byte[], int, int)` | `b, off, len` | `int` |
| `Base64InputStream.reset()` | — | `void` |
| `Base64InputStream.skip(long)` | `n` | `long` |

`net.hasor.cobble.io.output.Base64OutputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Base64OutputStream.close()` | — | `void` |
| `Base64OutputStream.finish()` | — | `void` |
| `Base64OutputStream.getTotalCharsWritten()` | — | `int` |
| `Base64OutputStream.write(byte[])` | `b` | `void` |
| `Base64OutputStream.write(int)` | `b` | `void` |
| `Base64OutputStream.write(byte[], int, int)` | `b, off, len` | `void` |

## Related guides {#related}

- [Base64 encoding](codecs.md)
- [Hexadecimal encoding](hex.md)
- [Manipulate bits](bits.md)
