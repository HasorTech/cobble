---
slug: /guides/buffer-delim
sidebar_position: 8
title: "按分隔符读取 · BytesIO"
sidebar_label: "按分隔符读取"
description: "消息以分号分隔时，expect 可以先定位分隔符，readExpect 再读取并跳过它。下一条消息还没收全时保留未读字节。"
keywords: ["Cobble", "Java 17", "cobble-lang", "缓冲区", "按分隔符读取", "BytesIO", "expect", "readExpect", "最后一个分隔符", "fixed", "setString"]
---

## 运行示例 {#example}

保存为 `src/main/java/BufferDelimGuide.java`。

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class BufferDelimGuide {
    public static void main(String[] args) throws Exception {
        var charset = java.nio.charset.StandardCharsets.UTF_8;
        try (var buf = BytesIO.wrap("ok;next".getBytes(charset))) {
            System.out.println(buf.expect(';', charset));
            System.out.println(buf.readExpect(';', charset));
            System.out.println(buf.readableBytes());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BufferDelimGuide
```

## 运行结果 {#result}

```text
2
ok
4
```

## 最后一个分隔符 {#last-separator}

在完整记录后保留一个未结束的片段。先定位最后一个分隔符，再消费完整记录并检查余量。

保存为 `src/main/java/LastSeparator.java`。

```java
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.hasor.cobble.io.bytes.BytesIO;

public class LastSeparator {
    public static void main(String[] args) throws Exception {
        var cs = StandardCharsets.UTF_8;
        try (BytesIO b = BytesIO.fixed(32)) {
            int n = b.setString(0, "a;", cs);
            b.skipWritableBytes(n);
            b.writeString("b;c", cs);
            b.markWriter();
            System.out.println(Arrays.asList(b.getString(0, 2, cs), b.expectLast(';', cs)));
            System.out.println(b.readExpectLast(';', cs));
            System.out.println(b.readString(b.readableBytes(), cs));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LastSeparator
```

```text
[a;, 3]
a;b
c
```

## 方法参考 {#api}

### 查找和消费 {#api-search-and-consumption}

expect 和 expectLast 查找分隔符。readExpect 在成功时跳过分隔符，未找到时返回 null。字符串读写中的长度以字节为准。

`net.hasor.cobble.io.bytes.BytesIO`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BytesIO.expect(String, Charset)` | `expect, charset` | `int` |
| `BytesIO.expect(char, Charset)` | `expect, charset` | `int` |
| `BytesIO.expectLast(String, Charset)` | `expect, charset` | `int` |
| `BytesIO.expectLast(char, Charset)` | `expect, charset` | `int` |
| `BytesIO.getString(int, int, Charset)` | `offset, len, charset` | `String` |
| `BytesIO.readExpect(String, Charset)` | `expect, charset` | `String` |
| `BytesIO.readExpect(char, Charset)` | `expect, charset` | `String` |
| `BytesIO.readExpectLast(String, Charset)` | `expect, charset` | `String` |
| `BytesIO.readExpectLast(char, Charset)` | `expect, charset` | `String` |
| `BytesIO.readString(int, Charset)` | `len, charset` | `String` |
| `BytesIO.setString(int, String, Charset)` | `offset, string, charset` | `int` |
| `BytesIO.writeString(String, Charset)` | `string, charset` | `int` |

## 延伸阅读 {#related}

- [读取完整行](buffer-line.md)
- [缓冲区](index.md)
