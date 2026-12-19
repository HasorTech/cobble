---
slug: /guides/line-iterator
sidebar_position: 4
title: "Iterate over lines · LineIterator"
sidebar_label: "Iterate over lines"
description: "Cobble LineIterator · Check hasNext before consuming a line. nextLine strips line terminators and preserves empty lines. Brackets make the blank line visible."
keywords: ["Cobble", "Java 17", "Basic utilities", "I/O streams", "Iterate over lines", "cobble-lang", "IOUtils", "lineIterator", "hasNext", "nextLine", "LineIterator"]
---

## Run the example {#example}

Save the class as `src/main/java/LineIteratorDemo.java`.

```java
import java.io.StringReader;
import net.hasor.cobble.io.IOUtils;

public class LineIteratorDemo {
    public static void main(String[] args) throws Exception {
        var lines = IOUtils.lineIterator(new StringReader("first\n\nlast"));
        try {
            while (lines.hasNext()) {
                System.out.println("[" + lines.nextLine() + "]");
            }
        } finally {
            lines.close();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LineIteratorDemo
```

## Reading the result {#result}

```text
[first]
[]
[last]
```

nextLine strips line terminators and preserves empty lines. Brackets make the blank line visible.

## Method reference {#api}

### Streaming or collecting lines {#api-streaming-or-collecting-lines}

Close the iterator after reading. remove is unsupported. readLines collects everything in a list. writeLines accepts a line ending.

`net.hasor.cobble.io.IOUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `IOUtils.lineIterator(Reader)` | `reader` | `LineIterator` |
| `IOUtils.lineIterator(InputStream, Charset)` | `input, encoding` | `LineIterator` |
| `IOUtils.lineIterator(InputStream, String)` | `input, encoding` | `LineIterator` |
| `IOUtils.readLines(InputStream)` | `input` | `List<String>` |
| `IOUtils.readLines(Reader)` | `input` | `List<String>` |
| `IOUtils.readLines(InputStream, Charset)` | `input, encoding` | `List<String>` |
| `IOUtils.readLines(InputStream, String)` | `input, encoding` | `List<String>` |
| `IOUtils.writeLines(Collection<?>, String, OutputStream)` | `lines, lineEnding, output` | `void` |
| `IOUtils.writeLines(Collection<?>, String, Writer)` | `lines, lineEnding, writer` | `void` |
| `IOUtils.writeLines(Collection<?>, String, OutputStream, Charset)` | `lines, lineEnding, output, encoding` | `void` |
| `IOUtils.writeLines(Collection<?>, String, OutputStream, String)` | `lines, lineEnding, output, encoding` | `void` |

`net.hasor.cobble.io.LineIterator`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `LineIterator.close()` | — | `void` |
| `LineIterator.closeQuietly(LineIterator)` | `iterator` | `void` |
| `LineIterator.hasNext()` | — | `boolean` |
| `LineIterator.next()` | — | `String` |
| `LineIterator.nextLine()` | — | `String` |
| `LineIterator.remove()` | — | `void` |

## Related guides {#related}

- [Copy streams](streams.md)
- [Adapt a Reader](stream-adapters.md)
- [Adapt a Writer](writer-stream.md)
