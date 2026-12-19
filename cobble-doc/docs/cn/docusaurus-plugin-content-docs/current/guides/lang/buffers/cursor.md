---
slug: /guides/cursor
sidebar_position: 3
title: "标记读写位置 · BytesIO"
sidebar_label: "标记读写位置"
description: "Cobble BytesIO · 试读消息头前调用 markReader。需要重新解析时调用 resetReader 恢复读位置，无需重新写入数据。"
keywords: ["Cobble", "Java 17", "基础工具", "缓冲区", "标记读写位置", "cobble-lang", "BytesIO", "wrap", "markReader", "readByte", "resetReader", "fixed", "writeInt16", "批量写入和替换", "CursorArrayList", "addAll"]
---

## 运行示例 {#example}

保存为 `src/main/java/CursorDemo.java`。

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class CursorDemo {
    public static void main(String[] args) throws Exception {
        try (var buf = BytesIO.wrap(new byte[]{7, 8})) {
            buf.markReader();
            System.out.println(buf.readByte());
            buf.resetReader();
            System.out.println(buf.readByte());
            System.out.println(buf.readableBytes());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CursorDemo
```

## 结果说明 {#result}

```text
7
7
1
```

需要重新解析时调用 resetReader 恢复读位置，无需重新写入数据。

## 按位置读取整数 {#binary}

比较 getInt16 和 readInt16 对读位置的影响。

保存为 `src/main/java/CursorBinaryExample.java`。

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class CursorBinaryExample {
    public static void main(String[] args) throws Exception {
        try (var buf = BytesIO.fixed(8)) {
            buf.writeInt16((short) 258);
            buf.markWriter();
            System.out.println(buf.getInt16(0));
            System.out.println(buf.readableBytes());
            System.out.println(buf.readInt16());
            System.out.println(buf.readableBytes());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CursorBinaryExample
```

```text
258
2
258
0
```

按下标读取时两个字节仍可读。顺序读取一个 16 位整数后，读位置向前移动两个字节。

## 批量写入和替换 {#list-edits}

替换第二项并检查旧值。对照遍历顺序和数组快照。

保存为 `src/main/java/ListEdits.java`。

```java
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.ref.CursorArrayList;

public class ListEdits {
    public static void main(String[] args) throws Exception {
        var list = new CursorArrayList<String>();
        list.addAll(List.of("a", "b"));
        System.out.println(list.set(1, "c"));
        list.forEach(System.out::println);
        System.out.println(Arrays.toString(list.toArray()));
        list.clear();
        System.out.println(list.size());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ListEdits
```

```text
b
a
c
[a, c]
0
```

## 方法参考 {#api}

### 游标与可用空间 {#api-positions-and-space}

读写下标表示位置，可读和可写字节数表示长度。先标记再试读，恢复时使用相同方向的 reset。跳过字节前先检查对应方向的可用空间。

`net.hasor.cobble.io.bytes.BytesIO`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BytesIO.markReader()` | — | `BytesIO` |
| `BytesIO.markWriter()` | — | `BytesIO` |
| `BytesIO.readableBytes()` | — | `int` |
| `BytesIO.readerIndex()` | — | `int` |
| `BytesIO.resetReader()` | — | `BytesIO` |
| `BytesIO.resetWriter()` | — | `BytesIO` |
| `BytesIO.skipReadableBytes(int)` | `length` | `BytesIO` |
| `BytesIO.skipWritableBytes(int)` | `length` | `BytesIO` |
| `BytesIO.writableBytes()` | — | `int` |
| `BytesIO.writerIndex()` | — | `int` |
| `BytesIO.writtenBytes()` | — | `int` |

### 实现类的游标操作 {#api-cursor-implementation}

AbstractBytesIO 给出通用的游标实现。业务代码可以直接通过 BytesIO 接口调用这些方法。

`net.hasor.cobble.io.bytes.AbstractBytesIO`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractBytesIO.markReader()` | — | `BytesIO` |
| `AbstractBytesIO.markWriter()` | — | `BytesIO` |
| `AbstractBytesIO.readableBytes()` | — | `int` |
| `AbstractBytesIO.readerIndex()` | — | `int` |
| `AbstractBytesIO.resetReader()` | — | `BytesIO` |
| `AbstractBytesIO.resetWriter()` | — | `BytesIO` |
| `AbstractBytesIO.skipReadableBytes(int)` | `length` | `BytesIO` |
| `AbstractBytesIO.skipWritableBytes(int)` | `length` | `BytesIO` |
| `AbstractBytesIO.writableBytes()` | — | `int` |
| `AbstractBytesIO.writerIndex()` | — | `int` |
| `AbstractBytesIO.writtenBytes()` | — | `int` |

## 延伸阅读 {#related}

- [读取完整行](buffer-line.md)
- [选择缓冲区类型](bytes-io.md)
- [包装已有数据](wrap.md)
