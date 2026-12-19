---
slug: /guides/clean-dir
sidebar_position: 3
title: "Clean a temporary directory · FileUtils"
sidebar_label: "Clean a temporary directory"
description: "Compare cleaning a directory with deleting the directory itself. This example creates an isolated temporary directory and works only on that directory."
keywords: ["Cobble", "Java 17", "cobble-lang", "Files", "Clean a temporary directory", "FileUtils", "cleanDirectory", "deleteDirectory"]
---

## Run the example {#example}

Save as `src/main/java/CleanDirGuide.java`.

```java
import net.hasor.cobble.io.FileUtils;

public class CleanDirGuide {
    public static void main(String[] args) throws Exception {
        var dir = java.nio.file.Files.createTempDirectory("example");
        try {
            java.nio.file.Files.createFile(dir.resolve("temp.txt"));
            FileUtils.cleanDirectory(dir.toFile());
            System.out.println(java.nio.file.Files.isDirectory(dir));
            System.out.println(java.nio.file.Files.exists(dir.resolve("temp.txt")));
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CleanDirGuide
```

## Output {#result}

```text
true
false
```

## Method reference {#api}

### Deletion scope {#api-deletion-scope}

Distinguish clearing contents, recursive removal and deletion at exit. Inspect results or handle exceptions when successful deletion matters.

`net.hasor.cobble.io.FileUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FileUtils.cleanDirectory(File)` | `directory` | `void` |
| `FileUtils.deleteDirectory(File)` | `directory` | `void` |
| `FileUtils.deleteQuietly(File)` | `file` | `boolean` |
| `FileUtils.forceDelete(File)` | `file` | `void` |
| `FileUtils.forceDeleteOnExit(File)` | `file` | `void` |

## Related guides {#related}

- [Walk directories](files.md)
- [Files](index.md)
