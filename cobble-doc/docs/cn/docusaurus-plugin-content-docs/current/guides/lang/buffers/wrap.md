---
slug: /guides/wrap
sidebar_position: 2
title: "包装已有数据 · BytesIO"
sidebar_label: "包装已有数据"
description: "Cobble BytesIO · 用 wrap 包装现有数组后，修改原数组会影响读取结果。需要隔离后续改动时先复制数组。"
keywords: ["Cobble", "Java 17", "基础工具", "缓冲区", "包装已有数据", "cobble-lang", "BytesIO", "wrap", "readableBytes", "readByte"]
---

## 运行示例 {#example}

保存为 `src/main/java/WrapDemo.java`。

```java
import net.hasor.cobble.io.bytes.BytesIO;

public class WrapDemo {
    public static void main(String[] args) throws Exception {
        byte[] bytes = {1, 2};
        try (var buf = BytesIO.wrap(bytes)) {
            bytes[0] = 9;
            System.out.println(buf.readableBytes());
            System.out.println(buf.readByte());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WrapDemo
```

## 结果说明 {#result}

```text
2
9
```

需要隔离后续改动时先复制数组。

## 方法参考 {#api}

### 共享数据和复制 {#api-storage-and-copying}

wrap 直接接收已有存储。需要隔离后续修改时复制数据。取得底层对象前先确认实现类型，不要假定所有缓冲区都由同一种数组支持。

`net.hasor.cobble.io.bytes.BytesIO`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BytesIO.asByteArray()` | — | `byte[]` |
| `BytesIO.copy()` | — | `BytesIO` |
| `BytesIO.target()` | — | `Object` |
| `BytesIO.wrap(ByteBuffer)` | `buffer` | `BytesIO` |
| `BytesIO.wrap(byte[])` | `bytes` | `BytesIO` |
| `BytesIO.wrap(ByteBuffer, boolean)` | `buffer, asWrite` | `BytesIO` |
| `BytesIO.wrap(byte[], boolean)` | `bytes, asWrite` | `BytesIO` |

## 延伸阅读 {#related}

- [选择缓冲区类型](bytes-io.md)
- [标记读写位置](cursor.md)
- [读取完整行](buffer-line.md)
