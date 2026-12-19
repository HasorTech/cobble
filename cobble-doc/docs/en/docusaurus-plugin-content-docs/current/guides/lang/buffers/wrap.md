---
slug: /guides/wrap
sidebar_position: 2
title: "Wrap existing data · BytesIO"
sidebar_label: "Wrap existing data"
description: "Cobble BytesIO · wrap exposes the supplied array. Mutating the first byte affects a later read. Copy the array first when callers need isolated data."
keywords: ["Cobble", "Java 17", "Basic utilities", "Buffers", "Wrap existing data", "cobble-lang", "BytesIO", "wrap", "readableBytes", "readByte"]
---

## Run the example {#example}

Save the class as `src/main/java/WrapDemo.java`.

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

## Reading the result {#result}

```text
2
9
```

Mutating the first byte affects a later read. Copy the array first when callers need isolated data.

## Method reference {#api}

### Storage and copying {#api-storage-and-copying}

wrap accepts existing storage. Copy data to isolate later changes. Check the backing type before using target because implementations need not share one array representation.

`net.hasor.cobble.io.bytes.BytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BytesIO.asByteArray()` | — | `byte[]` |
| `BytesIO.copy()` | — | `BytesIO` |
| `BytesIO.target()` | — | `Object` |
| `BytesIO.wrap(ByteBuffer)` | `buffer` | `BytesIO` |
| `BytesIO.wrap(byte[])` | `bytes` | `BytesIO` |
| `BytesIO.wrap(ByteBuffer, boolean)` | `buffer, asWrite` | `BytesIO` |
| `BytesIO.wrap(byte[], boolean)` | `bytes, asWrite` | `BytesIO` |

## Related guides {#related}

- [Choose a buffer](bytes-io.md)
- [Mark buffer positions](cursor.md)
- [Read complete lines](buffer-line.md)
