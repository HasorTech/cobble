---
slug: /guides/memory-stream
sidebar_position: 8
title: "Reuse an in-memory stream · ByteArrayOutputStream"
sidebar_label: "Reuse an in-memory stream"
description: "Collect bytes in Cobble’s ByteArrayOutputStream and use writeTo to transfer them. Reset the source for reuse while keeping the copy already sent downstream."
keywords: ["Cobble", "Java 17", "cobble-lang", "I/O streams", "Reuse an in-memory stream", "ByteArrayOutputStream", "write", "writeTo", "reset", "size", "toString", "toByteArray", "In-memory snapshots"]
---

## Run the example {#example}

Save as `src/main/java/MemoryStreamGuide.java`.

```java
import net.hasor.cobble.io.output.ByteArrayOutputStream;

public class MemoryStreamGuide {
    public static void main(String[] args) throws Exception {
        var source = new ByteArrayOutputStream();
        source.write(new byte[]{7, 8});
        var target = new java.io.ByteArrayOutputStream();
        source.writeTo(target);
        source.reset();
        System.out.println(source.size());
        System.out.println(java.util.Arrays.toString(target.toByteArray()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MemoryStreamGuide
```

## Output {#result}

```text
0
[7, 8]
```

## In-memory snapshots {#byte-snapshot}

Take a byte snapshot, then buffer an input for later reads. This sample uses ASCII data.

Save as `src/main/java/ByteSnapshot.java`.

```java
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import net.hasor.cobble.io.output.ByteArrayOutputStream;

public class ByteSnapshot {
    public static void main(String[] args) throws Exception {
        var sink = new ByteArrayOutputStream();
        sink.write(65);
        byte[] bytes = sink.toByteArray();
        System.out.println(Arrays.asList(sink.toString(), Arrays.toString(bytes)));
        sink.close();
        try (var in = ByteArrayOutputStream.toBufferedInputStream(new ByteArrayInputStream(bytes))) {
            System.out.println(in.read());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ByteSnapshot
```

```text
[A, [65]]
65
```

## Method reference {#api}

### In-memory results {#api-in-memory-results}

Use writeTo for direct transfer or toByteArray for a copy. Reset storage between batches. Buffer input when it must be read again.

`net.hasor.cobble.io.output.ByteArrayOutputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ByteArrayOutputStream.close()` | — | `void` |
| `ByteArrayOutputStream.reset()` | — | `void` |
| `ByteArrayOutputStream.size()` | — | `int` |
| `ByteArrayOutputStream.toBufferedInputStream(InputStream)` | `input` | `InputStream` |
| `ByteArrayOutputStream.toByteArray()` | — | `byte[]` |
| `ByteArrayOutputStream.toString()` | — | `String` |
| `ByteArrayOutputStream.toString(String)` | `enc` | `String` |
| `ByteArrayOutputStream.write(InputStream)` | `in` | `int` |
| `ByteArrayOutputStream.write(int)` | `b` | `void` |
| `ByteArrayOutputStream.write(byte[], int, int)` | `b, off, len` | `void` |
| `ByteArrayOutputStream.writeTo(OutputStream)` | `out` | `void` |

## Related guides {#related}

- [Spill data to disk](deferred-stream.md)
- [I/O streams](index.md)
