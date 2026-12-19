---
slug: /guides/large-files
sidebar_position: 6
title: "分段读取文件 · RandomFile"
sidebar_label: "分段读取文件"
description: "读取二进制片段时，RandomFile.read 的参数是起始字节偏移和长度。偏移从零开始，重复读取结束后要关闭文件。"
keywords: ["Cobble", "Java 17", "基础工具", "文件", "分段读取文件", "cobble-lang", "RandomFile", "write", "read", "按偏移读取片段", "FileUtils"]
---

## 运行示例 {#example}

保存为 `src/main/java/LargeFilesDemo.java`。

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

## 结果说明 {#result}

```text
[20, 30]
```

偏移从零开始，重复读取结束后要关闭文件。

## 按偏移读取片段 {#slice-file}

从偏移一开始读取两个字节。子区间共用原文件，片段大小独立计算。

保存为 `src/main/java/SliceFile.java`。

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

## 方法参考 {#api}

### 分段访问 {#api-segment-access}

根据文件大小确定起始位置和读取长度。需要把范围交给流接口时取得对应子段或输入流，使用结束后关闭资源。

`net.hasor.cobble.io.RandomFile`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `RandomFile.close()` | — | `void` |
| `RandomFile.getFile()` | — | `File` |
| `RandomFile.getInputStream()` | — | `InputStream` |
| `RandomFile.getSize()` | — | `long` |
| `RandomFile.getSubsection(long, long)` | `offset, length` | `RandomFile` |
| `RandomFile.read()` | — | `byte[]` |
| `RandomFile.read(long, long)` | `offset, length` | `byte[]` |

## 延伸阅读 {#related}

- [读写文本文件](file-text.md)
- [倒序读取日志](reverse-lines.md)
- [解析文件名](filename.md)
