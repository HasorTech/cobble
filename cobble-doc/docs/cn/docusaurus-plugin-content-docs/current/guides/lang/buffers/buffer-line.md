---
slug: /guides/buffer-line
sidebar_position: 7
title: "读取完整行 · BytesIO"
sidebar_label: "读取完整行"
description: "Cobble BytesIO · 网络数据可能分段到达。每次写入后用 markWriter 提交可读范围。用 hasLine 判断行尾是否到齐，再用 readLine 取出完整消息，避免把半行交给业务逻辑。"
keywords: ["Cobble", "Java 17", "基础工具", "缓冲区", "读取完整行", "cobble-lang", "BytesIO", "fixed", "writeBytes", "markWriter", "hasLine"]
---

## 运行示例 {#example}

保存为 `src/main/java/BufferLineDemo.java`。

```java
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.io.bytes.BytesIO;

public class BufferLineDemo {
    public static void main(String[] args) throws Exception {
        try (var buf = BytesIO.fixed(32)) {
            buf.writeBytes("OK".getBytes(StandardCharsets.UTF_8));
            buf.markWriter();
            System.out.println(buf.hasLine());
            buf.writeBytes("\r\n".getBytes(StandardCharsets.UTF_8));
            buf.markWriter();
            System.out.println(buf.hasLine());
            System.out.println(buf.readLine());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BufferLineDemo
```

## 结果说明 {#result}

```text
false
true
OK
```

每次写入后用 markWriter 提交可读范围。用 hasLine 判断行尾是否到齐，再用 readLine 取出完整消息，避免把半行交给业务逻辑。

## 方法参考 {#api}

### 行结束判断 {#api-line-detection}

先检查行尾是否完整，再消费这一行。字符集用于把已收齐的字节解码为文本，分段写入时不要过早解码。

`net.hasor.cobble.io.bytes.BytesIO`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BytesIO.expectLine()` | — | `int` |
| `BytesIO.hasLine()` | — | `boolean` |
| `BytesIO.readLine()` | — | `String` |
| `BytesIO.readLine(Charset)` | `charset` | `String` |

## 延伸阅读 {#related}

- [标记读写位置](cursor.md)
- [选择缓冲区类型](bytes-io.md)
- [包装已有数据](wrap.md)
