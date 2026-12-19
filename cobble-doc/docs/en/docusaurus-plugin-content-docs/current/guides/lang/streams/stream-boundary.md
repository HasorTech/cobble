---
slug: /guides/stream-boundary
sidebar_position: 2
title: "Read exact lengths · IOUtils"
sidebar_label: "Read exact lengths"
description: "Skip a header before reading a fixed-size field. readFully throws EOFException on a short input, allowing a reader to detect a truncated record."
keywords: ["Cobble", "Java 17", "cobble-lang", "I/O streams", "Read exact lengths", "IOUtils", "skipFully", "readFully", "Discarding output", "BlackHoleAppendable", "BlackHoleDataOutput", "writeObject", "flush"]
---

## Run the example {#example}

Save as `src/main/java/StreamBoundaryGuide.java`.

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

## Output {#result}

```text
[1, 2]
EOF
```

## Discarding output {#discard-record}

Run the same serializer against data and object outputs. These sinks exercise the write path without retaining bytes for inspection.

Save as `src/main/java/DiscardRecord.java`.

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

## Method reference {#api}

### Exact lengths {#api-exact-lengths}

Inspect counts after ordinary reads and skips. Use Fully methods for exact lengths and handle EOFException on truncation.

`net.hasor.cobble.io.IOUtils`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ProxyReader.read()` | — | `int` |
| `ProxyReader.read(CharBuffer)` | `target` | `int` |
| `ProxyReader.read(char[])` | `chr` | `int` |
| `ProxyReader.read(char[], int, int)` | `chr, st, len` | `int` |
| `ProxyReader.skip(long)` | `ln` | `long` |

`net.hasor.cobble.io.input.ProxyInputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ProxyInputStream.read()` | — | `int` |
| `ProxyInputStream.read(byte[])` | `bts` | `int` |
| `ProxyInputStream.read(byte[], int, int)` | `bts, off, len` | `int` |
| `ProxyInputStream.skip(long)` | `ln` | `long` |

`net.hasor.cobble.io.input.ClosedReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClosedReader.read()` | — | `int` |
| `ClosedReader.read(char[], int, int)` | `cbuf, off, len` | `int` |

`net.hasor.cobble.io.input.ClosedInputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClosedInputStream.read()` | — | `int` |

## Related guides {#related}

- [Copy streams](streams.md)
- [I/O streams](index.md)
