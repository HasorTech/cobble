---
slug: /guides/deferred-stream
sidebar_position: 7
title: "超过阈值后写入文件 · DeferredFileOutputStream"
sidebar_label: "超过阈值后写入文件"
description: "Cobble DeferredFileOutputStream · 阈值设置为三个字节时，正好写满仍保存在内存。写入第四个字节触发落盘，使用结束后清理临时文件。"
keywords: ["Cobble", "Java 17", "基础工具", "IO流", "超过阈值后写入文件", "cobble-lang", "DeferredFileOutputStream", "write", "isInMemory", "越过阈值", "ThresholdingOutputStream"]
---

## 运行示例 {#example}

保存为 `src/main/java/DeferredStreamDemo.java`。

```java
import java.io.File;
import java.nio.file.Files;
import net.hasor.cobble.io.output.DeferredFileOutputStream;

public class DeferredStreamDemo {
    public static void main(String[] args) throws Exception {
        File file = File.createTempFile("spill", ".bin");
        try (var out = new DeferredFileOutputStream(3, file)) {
            out.write(new byte[]{1, 2, 3});
            System.out.println(out.isInMemory());
            out.write(4);
            System.out.println(out.isInMemory());
        } finally {
            Files.delete(file.toPath());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DeferredStreamDemo
```

## 结果说明 {#result}

```text
true
false
```

写入第四个字节触发落盘，使用结束后清理临时文件。

## 越过阈值 {#spill-threshold}

前两个字节保存在内存，第三个字节触发落盘。关闭输出后将完整内容复制到新流。

保存为 `src/main/java/SpillThreshold.java`。

```java
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import net.hasor.cobble.io.output.DeferredFileOutputStream;
import net.hasor.cobble.io.output.ThresholdingOutputStream;

public class SpillThreshold {
    public static void main(String[] args) throws Exception {
        File temp = Files.createTempFile("spill", ".bin").toFile();
        try {
            var dst = new DeferredFileOutputStream(2, temp);
            try (ThresholdingOutputStream stream = dst) {
                stream.write(new byte[]{1, 2});
                System.out.println(Arrays.asList(stream.getThreshold(), Arrays.toString(dst.getData())));
                stream.write(3);
                stream.flush();
                System.out.println(Arrays.asList(
                        stream.getByteCount(), stream.isThresholdExceeded(), temp.equals(dst.getFile())));
            }
            var out = new java.io.ByteArrayOutputStream();
            dst.writeTo(out);
            System.out.println(Arrays.toString(out.toByteArray()));
        } finally {
            Files.deleteIfExists(temp.toPath());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SpillThreshold
```

```text
[2, [1, 2]]
[3, true, true]
[1, 2, 3]
```

## 方法参考 {#api}

### 阈值和结果位置 {#api-threshold-and-storage}

先确认 isInMemory，再选择内存数据或文件。使用 writeTo 输出时先完成写入并关闭源流，清理临时文件由调用方负责。

`net.hasor.cobble.io.output.ThresholdingOutputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ThresholdingOutputStream.close()` | — | `void` |
| `ThresholdingOutputStream.flush()` | — | `void` |
| `ThresholdingOutputStream.getByteCount()` | — | `long` |
| `ThresholdingOutputStream.getThreshold()` | — | `int` |
| `ThresholdingOutputStream.isThresholdExceeded()` | — | `boolean` |
| `ThresholdingOutputStream.write(byte[])` | `b` | `void` |
| `ThresholdingOutputStream.write(int)` | `b` | `void` |
| `ThresholdingOutputStream.write(byte[], int, int)` | `b, off, len` | `void` |

`net.hasor.cobble.io.output.DeferredFileOutputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DeferredFileOutputStream.close()` | — | `void` |
| `DeferredFileOutputStream.getData()` | — | `byte[]` |
| `DeferredFileOutputStream.getFile()` | — | `File` |
| `DeferredFileOutputStream.isInMemory()` | — | `boolean` |
| `DeferredFileOutputStream.writeTo(OutputStream)` | `out` | `void` |

## 延伸阅读 {#related}

- [将 Reader 转为输入流](stream-adapters.md)
- [将输出流接到 Writer](writer-stream.md)
- [复制流](streams.md)
