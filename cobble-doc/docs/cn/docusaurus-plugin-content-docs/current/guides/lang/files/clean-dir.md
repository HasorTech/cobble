---
slug: /guides/clean-dir
sidebar_position: 3
title: "清理临时目录 · FileUtils"
sidebar_label: "清理临时目录"
description: "cleanDirectory 删除目录内容并保留目录本身，deleteDirectory 连目录一起删除。示例仅操作程序新建的临时目录和文件。"
keywords: ["Cobble", "Java 17", "cobble-lang", "文件", "清理临时目录", "FileUtils", "cleanDirectory", "deleteDirectory"]
---

## 运行示例 {#example}

保存为 `src/main/java/CleanDirGuide.java`。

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

## 运行结果 {#result}

```text
true
false
```

## 方法参考 {#api}

### 清理范围 {#api-deletion-scope}

目录内容清理、递归删除和退出时删除的时机不同。需要确认结果时请检查返回值或处理异常，不能仅依赖静默删除。

`net.hasor.cobble.io.FileUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FileUtils.cleanDirectory(File)` | `directory` | `void` |
| `FileUtils.deleteDirectory(File)` | `directory` | `void` |
| `FileUtils.deleteQuietly(File)` | `file` | `boolean` |
| `FileUtils.forceDelete(File)` | `file` | `void` |
| `FileUtils.forceDeleteOnExit(File)` | `file` | `void` |

## 延伸阅读 {#related}

- [遍历目录](files.md)
- [文件](index.md)
