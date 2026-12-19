---
slug: /guides/writer-stream
sidebar_position: 6
title: "将输出流接到 Writer · WriterOutputStream"
sidebar_label: "将输出流接到 Writer"
description: "字节输出接口需要写到字符目标时，用 WriterOutputStream 指定解码方式。写入方编码应与适配器一致。"
keywords: ["Cobble", "Java 17", "基础工具", "IO流", "将输出流接到 Writer", "cobble-lang", "WriterOutputStream", "write", "字符输出适配", "StringBuilderWriter", "append"]
---

## 运行示例 {#example}

保存为 `src/main/java/WriterStreamDemo.java`。

```java
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.io.output.WriterOutputStream;

public class WriterStreamDemo {
    public static void main(String[] args) throws Exception {
        var text = new StringWriter();
        try (var out = new WriterOutputStream(text, "UTF-8")) {
            out.write("café".getBytes(StandardCharsets.UTF_8));
        }
        System.out.println(text.toString());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WriterStreamDemo
```

## 结果说明 {#result}

```text
café
```

写入方编码应与适配器一致。

## 字符输出适配 {#text-target}

指定 UTF-8 解码输入字节。刷新后检查构建器中已写入的文本，再追加结束标记。

保存为 `src/main/java/TextTarget.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.io.output.StringBuilderWriter;
import net.hasor.cobble.io.output.WriterOutputStream;

public class TextTarget {
    public static void main(String[] args) throws Exception {
        var writer = new StringBuilderWriter();
        writer.append('[');
        writer.write("id=");
        try (var out = new WriterOutputStream(writer, "UTF-8")) {
            out.write(65);
            out.flush();
        }
        writer.append(']');
        writer.flush();
        System.out.println(Arrays.asList(writer.getBuilder().length(), writer.toString()));
        writer.close();
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextTarget
```

```text
[6, [id=A]]
```

## 方法参考 {#api}

### 输出目标 {#api-output-targets}

WriterOutputStream 按指定字符集解码输入字节。StringBuilderWriter 则把字符直接追加到内存，完成后可取出构建器或字符串。

`net.hasor.cobble.io.output.StringBuilderWriter`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringBuilderWriter.append(CharSequence)` | `value` | `Writer` |
| `StringBuilderWriter.append(char)` | `value` | `Writer` |
| `StringBuilderWriter.append(CharSequence, int, int)` | `value, start, end` | `Writer` |
| `StringBuilderWriter.close()` | — | `void` |
| `StringBuilderWriter.flush()` | — | `void` |
| `StringBuilderWriter.getBuilder()` | — | `StringBuilder` |
| `StringBuilderWriter.toString()` | — | `String` |
| `StringBuilderWriter.write(String)` | `value` | `void` |
| `StringBuilderWriter.write(char[], int, int)` | `value, offset, length` | `void` |

`net.hasor.cobble.io.output.WriterOutputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `WriterOutputStream.close()` | — | `void` |
| `WriterOutputStream.flush()` | — | `void` |
| `WriterOutputStream.write(byte[])` | `b` | `void` |
| `WriterOutputStream.write(int)` | `b` | `void` |
| `WriterOutputStream.write(byte[], int, int)` | `b, off, len` | `void` |

## 延伸阅读 {#related}

- [将 Reader 转为输入流](stream-adapters.md)
- [超过阈值后写入文件](deferred-stream.md)
- [复制流](streams.md)
