---
slug: /guides/buffer-line
sidebar_position: 7
title: "Read complete lines · BytesIO"
sidebar_label: "Read complete lines"
description: "Cobble BytesIO · Network chunks may split a line. Commit each chunk with markWriter."
keywords: ["Cobble", "Java 17", "Basic utilities", "Buffers", "Read complete lines", "cobble-lang", "BytesIO", "fixed", "writeBytes", "markWriter", "hasLine"]
---

## Run the example {#example}

Save the class as `src/main/java/BufferLineDemo.java`.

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

## Reading the result {#result}

```text
false
true
OK
```

Commit each chunk with markWriter. Check hasLine before calling readLine so the application receives a complete message after the terminator arrives.

## Method reference {#api}

### Line detection {#api-line-detection}

Check for a complete line before consuming it. Decode only the complete bytes using the intended charset.

`net.hasor.cobble.io.bytes.BytesIO`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BytesIO.expectLine()` | — | `int` |
| `BytesIO.hasLine()` | — | `boolean` |
| `BytesIO.readLine()` | — | `String` |
| `BytesIO.readLine(Charset)` | `charset` | `String` |

## Related guides {#related}

- [Mark buffer positions](cursor.md)
- [Choose a buffer](bytes-io.md)
- [Wrap existing data](wrap.md)
