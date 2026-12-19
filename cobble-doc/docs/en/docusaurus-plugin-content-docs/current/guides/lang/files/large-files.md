---
slug: /guides/large-files
sidebar_position: 6
title: "Read file segments · RandomFile"
sidebar_label: "Read file segments"
description: "RandomFile.read takes a zero-based byte offset and a length. Read just the selected binary segment and close the file after the final access."
keywords: ["Cobble", "Java 17", "Basic utilities", "Files", "Read file segments", "cobble-lang", "RandomFile", "write", "read", "Reading a slice by offset", "FileUtils"]
---

## Run the example {#example}

Save the class as `src/main/java/LargeFilesDemo.java`.

```java
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import net.hasor.cobble.io.RandomFile;

public class LargeFilesDemo {
    public static void main(String[] args) throws Exception {
        File file = File.createTempFile("part", ".bin");
        Files.write(file.toPath(), new byte[]{10, 20, 30, 40});
        var source = new RandomFile(file);
        try {
            System.out.println(Arrays.toString(source.read(1, 2)));
        } finally {
            source.close();
            Files.delete(file.toPath());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LargeFilesDemo
```

## Reading the result {#result}

```text
[20, 30]
```

Read just the selected binary segment and close the file after the final access.

## Reading a slice by offset {#slice-file}

Read two bytes at offset one. The subsection shares its file with the parent but has its own length.

Save as `src/main/java/SliceFile.java`.

```java
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.io.RandomFile;

public class SliceFile {
    public static void main(String[] args) throws Exception {
        File f = Files.createTempFile("slice", ".bin").toFile();
        try {
            FileUtils.writeByteArrayToFile(f, new byte[]{1, 2, 3, 4});
            var part = new RandomFile(f).getSubsection(1, 2);
            try (var in = part.getInputStream()) {
                System.out.println(Arrays.asList(
                        f.equals(part.getFile()), part.getSize(), Arrays.toString(in.readAllBytes())));
            }
        } finally {
            Files.deleteIfExists(f.toPath());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SliceFile
```

```text
[true, 2, [2, 3]]
```

## Method reference {#api}

### Segment access {#api-segment-access}

Use file size to choose offsets and lengths. Obtain a subsection or input stream for a streaming consumer and close resources afterwards.

`net.hasor.cobble.io.RandomFile`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `RandomFile.close()` | — | `void` |
| `RandomFile.getFile()` | — | `File` |
| `RandomFile.getInputStream()` | — | `InputStream` |
| `RandomFile.getSize()` | — | `long` |
| `RandomFile.getSubsection(long, long)` | `offset, length` | `RandomFile` |
| `RandomFile.read()` | — | `byte[]` |
| `RandomFile.read(long, long)` | `offset, length` | `byte[]` |

## Related guides {#related}

- [Access text files](file-text.md)
- [Read logs backwards](reverse-lines.md)
- [Parse file names](filename.md)
