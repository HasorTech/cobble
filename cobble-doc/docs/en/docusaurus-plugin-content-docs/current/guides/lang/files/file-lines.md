---
slug: /guides/file-lines
sidebar_position: 5
title: "Append lines to a file · FileUtils"
sidebar_label: "Append lines to a file"
description: "Append lines with an explicit character set, line ending and append flag. Use an isolated temporary file and delete it after reading the combined result."
keywords: ["Cobble", "Java 17", "cobble-lang", "Files", "Append lines to a file", "FileUtils", "writeLines", "readLines", "Forward and reverse lines", "LineIterator"]
---

## Run the example {#example}

Save as `src/main/java/FileLinesGuide.java`.

```java
import net.hasor.cobble.io.FileUtils;

public class FileLinesGuide {
    public static void main(String[] args) throws Exception {
        var file = java.io.File.createTempFile("lines", ".txt");
        try {
            FileUtils.writeLines(file, "UTF-8", java.util.List.of("A"), "\n");
            FileUtils.writeLines(file, "UTF-8", java.util.List.of("B"), "\n", true);
            System.out.println(FileUtils.readLines(file, "UTF-8"));
        } finally {
            java.nio.file.Files.deleteIfExists(file.toPath());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FileLinesGuide
```

## Output {#result}

```text
[A, B]
```

## Forward and reverse lines {#tail-lines}

The iterator rejects removal. Here reversedReadLines returns both lines even with 1 as its second argument. Read once from the reverse reader for the last line alone.

Save as `src/main/java/TailLines.java`.

```java
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.io.LineIterator;
import net.hasor.cobble.io.reader.ReversedLinesFileReader;

public class TailLines {
    public static void main(String[] args) throws Exception {
        File f = Files.createTempFile("rows", ".txt").toFile();
        FileUtils.forceDeleteOnExit(f);
        FileUtils.write(f, "alpha\nbeta\n");
        var lines = FileUtils.lineIterator(f);
        try {
            System.out.println(lines.next());
            try { lines.remove(); } catch (UnsupportedOperationException ex) { System.out.println("read only"); }
        } finally {
            LineIterator.closeQuietly(lines);
        }
        System.out.println(FileUtils.reversedReadLines(f, 1));
        try (var back = new ReversedLinesFileReader(f, StandardCharsets.UTF_8)) {
            System.out.println(back.readLine());
        }
        System.out.println(FileUtils.deleteQuietly(f));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TailLines
```

```text
alpha
read only
[beta, alpha]
beta
true
```

## Method reference {#api}

### Line operations {#api-line-operations}

readLines materializes all lines. Prefer iteration for large files. Choose charset, line separator and append mode independently.

<details>
<summary>FileUtils · 13 signatures</summary>

`net.hasor.cobble.io.FileUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FileUtils.lineIterator(File)` | `file` | `LineIterator` |
| `FileUtils.lineIterator(File, String)` | `file, encoding` | `LineIterator` |
| `FileUtils.readLines(File)` | `file` | `List<String>` |
| `FileUtils.readLines(File, String)` | `file, encoding` | `List<String>` |
| `FileUtils.reversedReadLines(File, int)` | `file, maxLines` | `List<String>` |
| `FileUtils.writeLines(File, Collection<?>)` | `file, lines` | `void` |
| `FileUtils.writeLines(File, Collection<?>, String)` | `file, lines, lineEnding` | `void` |
| `FileUtils.writeLines(File, Collection<?>, boolean)` | `file, lines, append` | `void` |
| `FileUtils.writeLines(File, String, Collection<?>)` | `file, encoding, lines` | `void` |
| `FileUtils.writeLines(File, Collection<?>, String, boolean)` | `file, lines, lineEnding, append` | `void` |
| `FileUtils.writeLines(File, String, Collection<?>, String)` | `file, encoding, lines, lineEnding` | `void` |
| `FileUtils.writeLines(File, String, Collection<?>, boolean)` | `file, encoding, lines, append` | `void` |
| `FileUtils.writeLines(File, String, Collection<?>, String, boolean)` | `file, encoding, lines, lineEnding, append` | `void` |

</details>

## Related guides {#related}

- [Access text files](file-text.md)
- [Files](index.md)
