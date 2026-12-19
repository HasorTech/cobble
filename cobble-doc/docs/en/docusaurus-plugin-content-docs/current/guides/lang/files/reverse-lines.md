---
slug: /guides/reverse-lines
sidebar_position: 7
title: "Read logs backwards · ReversedLinesFileReader"
sidebar_label: "Read logs backwards"
description: "Read the tail of a log with ReversedLinesFileReader. The last line is returned first even when the file has no final newline."
keywords: ["Cobble", "Java 17", "Basic utilities", "Files", "Read logs backwards", "cobble-lang", "ReversedLinesFileReader", "readLine"]
---

## Run the example {#example}

Save the class as `src/main/java/ReverseLinesDemo.java`.

```java
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.reader.ReversedLinesFileReader;

public class ReverseLinesDemo {
    public static void main(String[] args) throws Exception {
        Path log = Files.createTempFile("app", ".log");
        Files.writeString(log, "start\nready\nstop");
        try (var lines = new ReversedLinesFileReader(log.toFile(), StandardCharsets.UTF_8)) {
            System.out.println(lines.readLine());
            System.out.println(lines.readLine());
        } finally {
            Files.delete(log);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReverseLinesDemo
```

## Reading the result {#result}

```text
stop
ready
```

The last line is returned first even when the file has no final newline.

## Method reference {#api}

### Reverse traversal {#api-reverse-traversal}

Read until null. Lines arrive from last to first while characters within a line stay in their original order.

`net.hasor.cobble.io.reader.ReversedLinesFileReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ReversedLinesFileReader.close()` | — | `void` |
| `ReversedLinesFileReader.readLine()` | — | `String` |

## Related guides {#related}

- [Access text files](file-text.md)
- [Read file segments](large-files.md)
- [Parse file names](filename.md)
