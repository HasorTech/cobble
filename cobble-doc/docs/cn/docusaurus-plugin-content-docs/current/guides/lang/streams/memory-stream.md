---
slug: /guides/memory-stream
sidebar_position: 8
title: "复用内存输出流 · ByteArrayOutputStream"
sidebar_label: "复用内存输出流"
description: "使用 Cobble 的 ByteArrayOutputStream 收集字节，再通过 writeTo 复制到下游。reset 清空当前内容，已复制的结果仍然可用。"
keywords: ["Cobble", "Java 17", "cobble-lang", "IO流", "复用内存输出流", "ByteArrayOutputStream", "write", "writeTo", "reset", "size", "toString", "toByteArray", "内存输出快照"]
---

## 运行示例 {#example}

保存为 `src/main/java/MemoryStreamGuide.java`。

```java
import net.hasor.cobble.io.output.ByteArrayOutputStream;

public class MemoryStreamGuide {
    public static void main(String[] args) throws Exception {
        var source = new ByteArrayOutputStream();
        source.write(new byte[]{7, 8});
        var target = new java.io.ByteArrayOutputStream();
        source.writeTo(target);
        source.reset();
        System.out.println(source.size());
        System.out.println(java.util.Arrays.toString(target.toByteArray()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MemoryStreamGuide
```

## 运行结果 {#result}

```text
0
[7, 8]
```

## 内存输出快照 {#byte-snapshot}

先取字节快照，再将输入流缓存在内存中供后续读取。这里使用 ASCII 数据。

保存为 `src/main/java/ByteSnapshot.java`。

```java
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import net.hasor.cobble.io.output.ByteArrayOutputStream;

public class ByteSnapshot {
    public static void main(String[] args) throws Exception {
        var sink = new ByteArrayOutputStream();
        sink.write(65);
        byte[] bytes = sink.toByteArray();
        System.out.println(Arrays.asList(sink.toString(), Arrays.toString(bytes)));
        sink.close();
        try (var in = ByteArrayOutputStream.toBufferedInputStream(new ByteArrayInputStream(bytes))) {
            System.out.println(in.read());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ByteSnapshot
```

```text
[A, [65]]
65
```

## 方法参考 {#api}

### 内存结果 {#api-in-memory-results}

writeTo 可直接复制到另一个流。toByteArray 取得独立结果，reset 供下一批输出复用。需重新读取输入时可构造已缓冲的输入流。

`net.hasor.cobble.io.output.ByteArrayOutputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ByteArrayOutputStream.close()` | — | `void` |
| `ByteArrayOutputStream.reset()` | — | `void` |
| `ByteArrayOutputStream.size()` | — | `int` |
| `ByteArrayOutputStream.toBufferedInputStream(InputStream)` | `input` | `InputStream` |
| `ByteArrayOutputStream.toByteArray()` | — | `byte[]` |
| `ByteArrayOutputStream.toString()` | — | `String` |
| `ByteArrayOutputStream.toString(String)` | `enc` | `String` |
| `ByteArrayOutputStream.write(InputStream)` | `in` | `int` |
| `ByteArrayOutputStream.write(int)` | `b` | `void` |
| `ByteArrayOutputStream.write(byte[], int, int)` | `b, off, len` | `void` |
| `ByteArrayOutputStream.writeTo(OutputStream)` | `out` | `void` |

## 延伸阅读 {#related}

- [超过阈值后写入文件](deferred-stream.md)
- [IO流](index.md)
