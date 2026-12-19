---
slug: /guides/files
sidebar_position: 2
title: "Walk directories · FileUtils"
sidebar_label: "Walk directories"
description: "Select XML files with a WalkFilter during a directory walk. This example descends from a temporary directory, prints the matching name and removes its own files."
keywords: ["Cobble", "Java 17", "Basic utilities", "Files", "Walk directories", "cobble-lang", "FileUtils", "walk", "Filtering a directory walk", "WalkFilter", "createTempDirectory", "createDirectory"]
---

## Run the example {#example}

Save the class as `src/main/java/FilesDemo.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.FileUtils;

public class FilesDemo {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("walk");
        try {
            Files.createFile(dir.resolve("app.txt"));
            Files.createFile(dir.resolve("app.xml"));
            var hits = FileUtils.walk(dir.toFile(), true, f -> f.getName().endsWith(".xml"));
            System.out.println(hits.get(0).getName());
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FilesDemo
```

## Reading the result {#result}

```text
app.xml
```

This example descends from a temporary directory, prints the matching name and removes its own files.

## Filtering a directory walk {#walk-sample}

Create a temporary child directory. Restrict matches to these paths and inspect both traversal directions.

Save as `src/main/java/WalkSample.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.io.WalkFilter;

public class WalkSample {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("walk");
        Path child = Files.createDirectory(root.resolve("child"));
        try {
            WalkFilter match = file -> file.equals(child.toFile()) || file.equals(root.toFile());
            System.out.println(FileUtils.walkDown(root.toFile(), match).size());
            System.out.println(FileUtils.walkUp(child.toFile(), match).size());
        } finally {
            Files.delete(child);
            Files.delete(root);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WalkSample
```

```text
1
2
```

## Method reference {#api}

### Traversal direction {#api-traversal-direction}

Use walkDown for descendants or walkUp for ancestors. Select entries with WalkFilter and inspect symbolic links separately.

`net.hasor.cobble.io.FileUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FileUtils.isSymlink(File)` | `file` | `boolean` |
| `FileUtils.walk(File, boolean, WalkFilter)` | `baseDir, goDown, filter` | `List<File>` |
| `FileUtils.walkDown(File, WalkFilter)` | `baseDir, test` | `List<File>` |
| `FileUtils.walkUp(File, WalkFilter)` | `baseDir, test` | `List<File>` |

`net.hasor.cobble.io.WalkFilter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `WalkFilter.accept(File)` | `file` | `boolean` |
| `WalkFilter.accept(File, String)` | `dir, name` | `boolean` |

## Related guides {#related}

- [Directory loader](../../loader/resource-loaders/external.md)
- [Parse file names](filename.md)
- [Access text files](file-text.md)
