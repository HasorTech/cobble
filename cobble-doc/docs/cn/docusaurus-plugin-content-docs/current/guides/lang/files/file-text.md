---
slug: /guides/file-text
sidebar_position: 4
title: "读写文本文件 · FileUtils"
sidebar_label: "读写文本文件"
description: "Cobble FileUtils · 读写带重音字符的文本时，两端显式使用 UTF-8 避免平台默认编码差异。readFileToString 会一次读入整个文件。"
keywords: ["Cobble", "Java 17", "基础工具", "文件", "读写文本文件", "cobble-lang", "FileUtils", "writeStringToFile", "readFileToString", "文件字节往返"]
---

## 运行示例 {#example}

保存为 `src/main/java/FileTextDemo.java`。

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

## 结果说明 {#result}

```text
café
```

readFileToString 会一次读入整个文件。

## 文件字节往返 {#temporary-bytes}

当前 readableFileSize(2048) 显示 2 MB，单位偏大一级，实际大小以字节数为准。写入字节后通过流追加一个字节，再用文件和流两种入口读取。

保存为 `src/main/java/TemporaryBytes.java`。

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

## 方法参考 {#api}

### 文件内容 {#api-file-content}

保留原始内容时直接处理字节。文本方法需要约定字符集，带 append 参数的重载可以保留已有内容。直接打开的流需由调用方关闭。

<details>
<summary>FileUtils 的 19 个方法签名</summary>

`net.hasor.cobble.io.FileUtils`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [分段读取文件](large-files.md)
- [倒序读取日志](reverse-lines.md)
- [解析文件名](filename.md)
