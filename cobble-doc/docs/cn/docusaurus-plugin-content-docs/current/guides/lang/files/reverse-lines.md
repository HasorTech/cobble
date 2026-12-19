---
slug: /guides/reverse-lines
sidebar_position: 7
title: "倒序读取日志 · ReversedLinesFileReader"
sidebar_label: "倒序读取日志"
description: "只查看日志尾部时，ReversedLinesFileReader 从最后一行向前读取。即使最后一行没有换行符，也能先读到 stop。"
keywords: ["Cobble", "Java 17", "基础工具", "文件", "倒序读取日志", "cobble-lang", "ReversedLinesFileReader", "readLine"]
---

## 运行示例 {#example}

保存为 `src/main/java/ReverseLinesDemo.java`。

```java
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.reader.ReversedLinesFileReader;

public class ReverseLinesDemo {
    public static void main(String[] args) throws Exception {
        Path log = Files.createTempFile("app", ".log");
        Files.writeString(log, "start\nready\nstop");
        try (var lines = new ReversedLinesFileReader(log.toFile(), StandardCharsets.UTF_8)) {
            System.out.println(lines.readLine());
            System.out.println(lines.readLine());
        } finally {
            Files.delete(log);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReverseLinesDemo
```

## 结果说明 {#result}

```text
stop
ready
```

即使最后一行没有换行符，也能先读到 stop。

## 方法参考 {#api}

### 倒序遍历 {#api-reverse-traversal}

循环读取至返回 null。返回顺序是从末行到首行，每行内部的字符顺序不变。

`net.hasor.cobble.io.reader.ReversedLinesFileReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ReversedLinesFileReader.close()` | — | `void` |
| `ReversedLinesFileReader.readLine()` | — | `String` |

## 延伸阅读 {#related}

- [读写文本文件](file-text.md)
- [分段读取文件](large-files.md)
- [解析文件名](filename.md)
