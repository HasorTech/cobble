---
slug: /guides/file-text
sidebar_position: 4
title: "Access text files · FileUtils"
sidebar_label: "Access text files"
description: "Cobble FileUtils · Set UTF-8 on both operations so accented text survives differences in platform defaults. readFileToString loads the entire file into memory."
keywords: ["Cobble", "Java 17", "Basic utilities", "Files", "Access text files", "cobble-lang", "FileUtils", "writeStringToFile", "readFileToString", "File byte round trip"]
---

## Run the example {#example}

Save the class as `src/main/java/FileTextDemo.java`.

```java
import java.io.File;
import java.nio.file.Files;
import net.hasor.cobble.io.FileUtils;

public class FileTextDemo {
    public static void main(String[] args) throws Exception {
        File file = File.createTempFile("note", ".txt");
        try {
            FileUtils.writeStringToFile(file, "café", "UTF-8");
            System.out.println(FileUtils.readFileToString(file, "UTF-8"));
        } finally {
            Files.delete(file.toPath());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FileTextDemo
```

## Reading the result {#result}

```text
café
```

readFileToString loads the entire file into memory.

## File byte round trip {#temporary-bytes}

Here readableFileSize(2048) reports 2 MB, one unit too high. Rely on byte counts. Append one byte with a stream and read the result through both file and stream APIs.

Save as `src/main/java/TemporaryBytes.java`.

```java
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import net.hasor.cobble.io.FileUtils;

public class TemporaryBytes {
    public static void main(String[] args) throws Exception {
        File f = Files.createTempFile("sample", ".bin").toFile();
        try {
            FileUtils.writeByteArrayToFile(f, new byte[]{1, 2});
            try (var out = FileUtils.openOutputStream(f, true)) { out.write(3); }
            try (var in = FileUtils.openInputStream(f)) {
                System.out.println(Arrays.asList(
                        in.read(), Arrays.toString(FileUtils.readFileToByteArray(f))));
            }
            System.out.println(Arrays.asList(
                    FileUtils.readableFileSize(2048), FileUtils.isSymlink(f),
                    f.equals(FileUtils.toFile(f.toURI().toURL()))));
        } finally {
            FileUtils.forceDelete(f);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TemporaryBytes
```

```text
[1, [1, 2, 3]]
[2 MB, false, true]
```

## Method reference {#api}

### File content {#api-file-content}

Use bytes to preserve raw data. Choose a charset for text and append mode to retain existing content. Close streams opened directly.

<details>
<summary>FileUtils · 19 signatures</summary>

`net.hasor.cobble.io.FileUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FileUtils.openInputStream(File)` | `file` | `FileInputStream` |
| `FileUtils.openOutputStream(File)` | `file` | `FileOutputStream` |
| `FileUtils.openOutputStream(File, boolean)` | `file, append` | `FileOutputStream` |
| `FileUtils.readableFileSize(long)` | `size` | `String` |
| `FileUtils.readFileToByteArray(File)` | `file` | `byte[]` |
| `FileUtils.readFileToString(File)` | `file` | `String` |
| `FileUtils.readFileToString(File, String)` | `file, encoding` | `String` |
| `FileUtils.toFile(URI)` | `file` | `File` |
| `FileUtils.toFile(URL)` | `file` | `File` |
| `FileUtils.write(File, CharSequence)` | `file, data` | `void` |
| `FileUtils.write(File, CharSequence, String)` | `file, data, encoding` | `void` |
| `FileUtils.write(File, CharSequence, boolean)` | `file, data, append` | `void` |
| `FileUtils.write(File, CharSequence, String, boolean)` | `file, data, encoding, append` | `void` |
| `FileUtils.writeByteArrayToFile(File, byte[])` | `file, data` | `void` |
| `FileUtils.writeByteArrayToFile(File, byte[], boolean)` | `file, data, append` | `void` |
| `FileUtils.writeStringToFile(File, String)` | `file, data` | `void` |
| `FileUtils.writeStringToFile(File, String, String)` | `file, data, encoding` | `void` |
| `FileUtils.writeStringToFile(File, String, boolean)` | `file, data, append` | `void` |
| `FileUtils.writeStringToFile(File, String, String, boolean)` | `file, data, encoding, append` | `void` |

</details>

## Related guides {#related}

- [Read file segments](large-files.md)
- [Read logs backwards](reverse-lines.md)
- [Parse file names](filename.md)
