---
slug: /guides/base64-stream
sidebar_position: 4
title: "流式 Base64 · Base64InputStream"
sidebar_label: "流式 Base64"
description: "Cobble Base64InputStream · 分段写入时把数据交给同一个 Base64OutputStream。最后调用 finish 处理不足三字节的尾部，再用输入流还原。"
keywords: ["Cobble", "Java 17", "编解码", "文本编码", "流式 Base64", "cobble-lang", "Base64InputStream", "Base64OutputStream", "write", "finish", "编码计数和回放"]
---

## 运行示例 {#example}

保存为 `src/main/java/Base64StreamDemo.java`。

```java
import java.io.StringWriter;
import java.util.Arrays;
import net.hasor.cobble.io.input.Base64InputStream;
import net.hasor.cobble.io.output.Base64OutputStream;

public class Base64StreamDemo {
    public static void main(String[] args) throws Exception {
        var text = new StringWriter();
        try (var out = new Base64OutputStream(76, text)) {
            out.write(new byte[]{1, 2});
            out.write(new byte[]{3, 4});
            out.finish();
        }
        System.out.println(text.toString());
        try (var in = new Base64InputStream(text.toString())) {
            System.out.println(Arrays.toString(in.readAllBytes()));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=Base64StreamDemo
```

## 结果说明 {#result}

```text
AQIDBA==
[1, 2, 3, 4]
```

最后调用 finish 处理不足三字节的尾部，再用输入流还原。

## 编码计数和回放 {#replay-base64}

先调用 finish 完成编码，单独 close 不会输出尾部数据。解码端标记起点，跳过一个字节再重置，比较两个位置的值。

保存为 `src/main/java/ReplayBase64.java`。

```java
import java.io.StringWriter;
import java.util.Arrays;
import net.hasor.cobble.io.input.Base64InputStream;
import net.hasor.cobble.io.output.Base64OutputStream;

public class ReplayBase64 {
    public static void main(String[] args) throws Exception {
        StringWriter text = new StringWriter();
        var encoder = new Base64OutputStream(76, text);
        encoder.write(new byte[]{65, 66, 67});
        encoder.finish();
        encoder.close();
        System.out.println(Arrays.asList(text.toString().trim(), encoder.getTotalCharsWritten()));
        try (var in = new Base64InputStream(text.toString().trim())) {
            System.out.println(Arrays.asList(in.available(), in.markSupported()));
            in.mark(3);
            System.out.println(Arrays.asList(in.skip(1), in.read()));
            in.reset();
            System.out.println(in.read());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReplayBase64
```

```text
[QUJD, 4]
[3, true]
[1, 66]
65
```

## 方法参考 {#api}

### 完成最后一组 {#api-finalizing-the-last-group}

输出流的 finish 负责收尾，读取结果之前要完成尾组。输入流逐次读取到流尾，只有 markSupported 为真时才依赖回退。

`net.hasor.cobble.io.input.Base64InputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Base64InputStream.available()` | — | `int` |
| `Base64InputStream.close()` | — | `void` |
| `Base64InputStream.mark(int)` | `readAheadLimit` | `void` |
| `Base64InputStream.markSupported()` | — | `boolean` |
| `Base64InputStream.read()` | — | `int` |
| `Base64InputStream.read(byte[], int, int)` | `b, off, len` | `int` |
| `Base64InputStream.reset()` | — | `void` |
| `Base64InputStream.skip(long)` | `n` | `long` |

`net.hasor.cobble.io.output.Base64OutputStream`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Base64OutputStream.close()` | — | `void` |
| `Base64OutputStream.finish()` | — | `void` |
| `Base64OutputStream.getTotalCharsWritten()` | — | `int` |
| `Base64OutputStream.write(byte[])` | `b` | `void` |
| `Base64OutputStream.write(int)` | `b` | `void` |
| `Base64OutputStream.write(byte[], int, int)` | `b, off, len` | `void` |

## 延伸阅读 {#related}

- [Base64 编解码](codecs.md)
- [十六进制编解码](hex.md)
- [位操作](bits.md)
