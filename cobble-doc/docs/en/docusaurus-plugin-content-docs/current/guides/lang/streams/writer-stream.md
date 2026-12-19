---
slug: /guides/writer-stream
sidebar_position: 6
title: "Adapt a Writer · WriterOutputStream"
sidebar_label: "Adapt a Writer"
description: "Use WriterOutputStream to connect a byte producer to a character destination. Match the adapter charset to the byte producer and read the result after closing."
keywords: ["Cobble", "Java 17", "Basic utilities", "I/O streams", "Adapt a Writer", "cobble-lang", "WriterOutputStream", "write", "Adapting a text destination", "StringBuilderWriter", "append"]
---

## Run the example {#example}

Save the class as `src/main/java/WriterStreamDemo.java`.

```java
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.io.output.WriterOutputStream;

public class WriterStreamDemo {
    public static void main(String[] args) throws Exception {
        var text = new StringWriter();
        try (var out = new WriterOutputStream(text, "UTF-8")) {
            out.write("café".getBytes(StandardCharsets.UTF_8));
        }
        System.out.println(text.toString());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WriterStreamDemo
```

## Reading the result {#result}

```text
café
```

Match the adapter charset to the byte producer and read the result after closing.

## Adapting a text destination {#text-target}

Decode bytes as UTF-8. Flush before checking the builder and appending the final delimiter.

Save as `src/main/java/TextTarget.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.io.output.StringBuilderWriter;
import net.hasor.cobble.io.output.WriterOutputStream;

public class TextTarget {
    public static void main(String[] args) throws Exception {
        var writer = new StringBuilderWriter();
        writer.append('[');
        writer.write("id=");
        try (var out = new WriterOutputStream(writer, "UTF-8")) {
            out.write(65);
            out.flush();
        }
        writer.append(']');
        writer.flush();
        System.out.println(Arrays.asList(writer.getBuilder().length(), writer.toString()));
        writer.close();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextTarget
```

```text
[6, [id=A]]
```

## Method reference {#api}

### Output targets {#api-output-targets}

WriterOutputStream decodes incoming bytes in the designated charset. StringBuilderWriter accumulates characters for access as a builder or string.

`net.hasor.cobble.io.output.StringBuilderWriter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringBuilderWriter.append(CharSequence)` | `value` | `Writer` |
| `StringBuilderWriter.append(char)` | `value` | `Writer` |
| `StringBuilderWriter.append(CharSequence, int, int)` | `value, start, end` | `Writer` |
| `StringBuilderWriter.close()` | — | `void` |
| `StringBuilderWriter.flush()` | — | `void` |
| `StringBuilderWriter.getBuilder()` | — | `StringBuilder` |
| `StringBuilderWriter.toString()` | — | `String` |
| `StringBuilderWriter.write(String)` | `value` | `void` |
| `StringBuilderWriter.write(char[], int, int)` | `value, offset, length` | `void` |

`net.hasor.cobble.io.output.WriterOutputStream`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `WriterOutputStream.close()` | — | `void` |
| `WriterOutputStream.flush()` | — | `void` |
| `WriterOutputStream.write(byte[])` | `b` | `void` |
| `WriterOutputStream.write(int)` | `b` | `void` |
| `WriterOutputStream.write(byte[], int, int)` | `b, off, len` | `void` |

## Related guides {#related}

- [Adapt a Reader](stream-adapters.md)
- [Spill data to disk](deferred-stream.md)
- [Copy streams](streams.md)
