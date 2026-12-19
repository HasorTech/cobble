---
slug: /guides/line-iterator
sidebar_position: 4
title: "逐行读取 · LineIterator"
sidebar_label: "逐行读取"
description: "Cobble LineIterator · 逐行消费文本时用 hasNext 检查结束位置。nextLine 去掉换行符并保留空行，方括号让空行在输出中可见。"
keywords: ["Cobble", "Java 17", "基础工具", "IO流", "逐行读取", "cobble-lang", "IOUtils", "lineIterator", "hasNext", "nextLine", "LineIterator"]
---

## 运行示例 {#example}

保存为 `src/main/java/LineIteratorDemo.java`。

```java
import java.io.StringReader;
import net.hasor.cobble.io.IOUtils;

public class LineIteratorDemo {
    public static void main(String[] args) throws Exception {
        var lines = IOUtils.lineIterator(new StringReader("first\n\nlast"));
        try {
            while (lines.hasNext()) {
                System.out.println("[" + lines.nextLine() + "]");
            }
        } finally {
            lines.close();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LineIteratorDemo
```

## 结果说明 {#result}

```text
[first]
[]
[last]
```

nextLine 去掉换行符并保留空行，方括号让空行在输出中可见。

## 方法参考 {#api}

### 逐行和批量 {#api-streaming-or-collecting-lines}

迭代器适合逐行处理，结束后记得关闭。remove 不受支持。readLines 会把所有内容放入列表，writeLines 可以指定换行符。

`net.hasor.cobble.io.IOUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `IOUtils.lineIterator(Reader)` | `reader` | `LineIterator` |
| `IOUtils.lineIterator(InputStream, Charset)` | `input, encoding` | `LineIterator` |
| `IOUtils.lineIterator(InputStream, String)` | `input, encoding` | `LineIterator` |
| `IOUtils.readLines(InputStream)` | `input` | `List<String>` |
| `IOUtils.readLines(Reader)` | `input` | `List<String>` |
| `IOUtils.readLines(InputStream, Charset)` | `input, encoding` | `List<String>` |
| `IOUtils.readLines(InputStream, String)` | `input, encoding` | `List<String>` |
| `IOUtils.writeLines(Collection<?>, String, OutputStream)` | `lines, lineEnding, output` | `void` |
| `IOUtils.writeLines(Collection<?>, String, Writer)` | `lines, lineEnding, writer` | `void` |
| `IOUtils.writeLines(Collection<?>, String, OutputStream, Charset)` | `lines, lineEnding, output, encoding` | `void` |
| `IOUtils.writeLines(Collection<?>, String, OutputStream, String)` | `lines, lineEnding, output, encoding` | `void` |

`net.hasor.cobble.io.LineIterator`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `LineIterator.close()` | — | `void` |
| `LineIterator.closeQuietly(LineIterator)` | `iterator` | `void` |
| `LineIterator.hasNext()` | — | `boolean` |
| `LineIterator.next()` | — | `String` |
| `LineIterator.nextLine()` | — | `String` |
| `LineIterator.remove()` | — | `void` |

## 延伸阅读 {#related}

- [复制流](streams.md)
- [将 Reader 转为输入流](stream-adapters.md)
- [将输出流接到 Writer](writer-stream.md)
