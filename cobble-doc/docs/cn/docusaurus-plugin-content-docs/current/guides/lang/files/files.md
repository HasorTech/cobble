---
slug: /guides/files
sidebar_position: 2
title: "遍历目录 · FileUtils"
sidebar_label: "遍历目录"
description: "Cobble FileUtils · 遍历目录时用 WalkFilter 挑出 XML 文件。这里从临时目录向下查找，只打印文件名，最后清除示例目录。"
keywords: ["Cobble", "Java 17", "基础工具", "文件", "遍历目录", "cobble-lang", "FileUtils", "walk", "按目录过滤", "WalkFilter", "createTempDirectory", "createDirectory"]
---

## 运行示例 {#example}

保存为 `src/main/java/FilesDemo.java`。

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

## 结果说明 {#result}

```text
app.xml
```

这里从临时目录向下查找，只打印文件名，最后清除示例目录。

## 按目录过滤 {#walk-sample}

构建一个临时子目录。仅匹配本次创建的路径，分别检查向下和向上查找的结果。

保存为 `src/main/java/WalkSample.java`。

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

## 方法参考 {#api}

### 遍历方向 {#api-traversal-direction}

向下遍历子目录时用 walkDown。由当前目录向父目录查找时用 walkUp。WalkFilter 选择结果，处理链接时单独检查 isSymlink。

`net.hasor.cobble.io.FileUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FileUtils.isSymlink(File)` | `file` | `boolean` |
| `FileUtils.walk(File, boolean, WalkFilter)` | `baseDir, goDown, filter` | `List<File>` |
| `FileUtils.walkDown(File, WalkFilter)` | `baseDir, test` | `List<File>` |
| `FileUtils.walkUp(File, WalkFilter)` | `baseDir, test` | `List<File>` |

`net.hasor.cobble.io.WalkFilter`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `WalkFilter.accept(File)` | `file` | `boolean` |
| `WalkFilter.accept(File, String)` | `dir, name` | `boolean` |

## 延伸阅读 {#related}

- [目录加载器](../../loader/resource-loaders/external.md)
- [解析文件名](filename.md)
- [读写文本文件](file-text.md)
