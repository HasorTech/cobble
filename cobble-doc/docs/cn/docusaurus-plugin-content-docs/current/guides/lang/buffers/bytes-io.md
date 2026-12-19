---
slug: /guides/bytes-io
sidebar_position: 1
title: "选择缓冲区类型 · BytesIO"
sidebar_label: "选择缓冲区类型"
description: "Cobble BytesIO · 已知容量可用 fixed，需要按需扩展用 auto 并给出上限。持续消费后复用空间可选 ring，容量和可读字节数含义不同。"
keywords: ["Cobble", "Java 17", "基础工具", "缓冲区", "选择缓冲区类型", "cobble-lang", "BytesIO", "fixed", "auto", "ring", "capacity", "撤销写入和释放", "AbstractBytesIO", "isOpen"]
---

## 运行示例 {#example}

保存为 `src/main/java/BytesIoDemo.java`。

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class BytesIoDemo {
    public static void main(String[] args) throws Exception {
        try (var fixed = BytesIO.fixed(4);
             var growing = BytesIO.auto(2, 16);
             var ring = BytesIO.ring(4)) {
            System.out.println(fixed.capacity());
            growing.writeBytes(new byte[]{1, 2, 3});
            growing.markWriter();
            System.out.println(growing.readableBytes());
            System.out.println(ring.capacity());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BytesIoDemo
```

## 结果说明 {#result}

```text
4
3
4
```

持续消费后复用空间可选 ring，容量和可读字节数含义不同。

## 撤销写入和释放 {#buffer-lifetime}

当前版本 isOpen 返回 isFree 的值，判断是否释放请直接用 isFree。提交后读取副本，清空原缓冲区，最后检查释放状态。示例用 resetWriter 撤销未提交的写入。

保存为 `src/main/java/BufferLifetime.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.io.bytes.AbstractBytesIO;
import net.hasor.cobble.io.bytes.BytesIO;

public class BufferLifetime {
    public static void main(String[] args) throws Exception {
        BytesIO b = BytesIO.fixed(8);
        try {
            System.out.println(Arrays.asList(
                    b.isOpen(), b.target() != null, ((AbstractBytesIO) b).getMaxCapacity()));
            b.writeByte((byte) 9);
            System.out.println(Arrays.asList(b.writtenBytes(), b.writerIndex(), b.writableBytes()));
            b.resetWriter();
            b.writeBytes(new byte[]{1, 2});
            b.markWriter();
            b.flush();
            try (BytesIO copy = b.copy()) {
                System.out.println(Arrays.toString(copy.asByteArray()));
            }
            b.skipReadableBytes(1);
            ((AbstractBytesIO) b).markReader();
            System.out.println(Arrays.asList(b.readableBytes(), b.toString().isEmpty()));
            b.clear();
            System.out.println(Arrays.asList(b.readerIndex(), b.writerIndex()));
        } finally {
            b.free();
        }
        System.out.println(b.isFree());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BufferLifetime
```

```text
[false, true, 8]
[1, 1, 7]
[1, 2]
[1, false]
[0, 0]
true
```

## 方法参考 {#api}

### 容量选择 {#api-capacity-selection}

已知报文上限时选择固定容量。可增长缓冲区应设置上限；环形缓冲区适合一边消费一边写入。

`net.hasor.cobble.io.bytes.BytesIO`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BytesIO.auto()` | — | `BytesIO` |
| `BytesIO.auto(int)` | `max` | `BytesIO` |
| `BytesIO.auto(byte[], boolean)` | `init, asWrite` | `BytesIO` |
| `BytesIO.auto(int, int)` | `init, max` | `BytesIO` |
| `BytesIO.auto(int, int, int)` | `init, incr, max` | `BytesIO` |
| `BytesIO.auto(byte[], int, int, boolean)` | `init, incr, max, asWrite` | `BytesIO` |
| `BytesIO.capacity()` | — | `int` |
| `BytesIO.fixed(int)` | `capacity` | `BytesIO` |
| `BytesIO.ring(int)` | `capacity` | `BytesIO` |
| `BytesIO.ring(byte[], boolean)` | `bytes, asWrite` | `BytesIO` |

### 重用和释放 {#api-reuse-and-release}

复用之前区分清理读写状态与释放底层资源。结束使用后关闭缓冲区，检查 isOpen 或 isFree 后再决定是否可用。

`net.hasor.cobble.io.bytes.BytesIO`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BytesIO.clear()` | — | `void` |
| `BytesIO.close()` | — | `void` |
| `BytesIO.flush()` | — | `BytesIO` |
| `BytesIO.free()` | — | `void` |
| `BytesIO.isFree()` | — | `boolean` |
| `BytesIO.isOpen()` | — | `boolean` |

### 底层存储状态 {#api-underlying-storage}

实现类提供容量上限和资源释放状态。关闭或释放后不再从旧实例读取内容。

`net.hasor.cobble.io.bytes.AbstractBytesIO`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractBytesIO.close()` | — | `void` |
| `AbstractBytesIO.free()` | — | `void` |
| `AbstractBytesIO.getMaxCapacity()` | — | `int` |
| `AbstractBytesIO.isFree()` | — | `boolean` |
| `AbstractBytesIO.toString()` | — | `String` |

## 延伸阅读 {#related}

- [包装已有数据](wrap.md)
- [标记读写位置](cursor.md)
- [读取完整行](buffer-line.md)
