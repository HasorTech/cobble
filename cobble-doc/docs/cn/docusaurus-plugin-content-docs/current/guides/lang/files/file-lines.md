---
slug: /guides/file-lines
sidebar_position: 5
title: "按行追加文件 · FileUtils"
sidebar_label: "按行追加文件"
description: "向已有文件追加一批文本行时，明确选择字符集、换行符和追加标记。示例使用独立临时文件，完成读取后删除该文件。"
keywords: ["Cobble", "Java 17", "cobble-lang", "文件", "按行追加文件", "FileUtils", "writeLines", "readLines", "顺读和倒读", "LineIterator"]
---

## 运行示例 {#example}

保存为 `src/main/java/FileLinesGuide.java`。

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

## 运行结果 {#result}

```text
[A, B]
```

## 顺读和倒读 {#tail-lines}

迭代器不支持删除。本例中 reversedReadLines 的参数为 1，仍返回两行。只需要最后一行时可直接使用反向读取器。

保存为 `src/main/java/TailLines.java`。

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

## 方法参考 {#api}

### 按行处理 {#api-line-operations}

readLines 一次返回全部行，大文件可改用迭代器。writeLines 的字符集、行结束符和追加开关是独立选项。

<details>
<summary>FileUtils 的 13 个方法签名</summary>

`net.hasor.cobble.io.FileUtils`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [读写文本文件](file-text.md)
- [文件](index.md)
