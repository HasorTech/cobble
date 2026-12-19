---
slug: /guides/buffer-delim
sidebar_position: 8
title: "Read delimited messages · BytesIO"
sidebar_label: "Read delimited messages"
description: "Use expect to locate a semicolon and readExpect to consume the field and delimiter. Keep incomplete input available until the next message arrives."
keywords: ["Cobble", "Java 17", "cobble-lang", "Buffers", "Read delimited messages", "BytesIO", "expect", "readExpect", "Last delimiter", "fixed", "setString"]
---

## Run the example {#example}

Save as `src/main/java/BufferDelimGuide.java`.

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

## Output {#result}

```text
2
ok
4
```

## Last delimiter {#last-separator}

Leave a partial record after complete ones. Locate the last delimiter, consume the complete prefix and inspect the remainder.

Save as `src/main/java/LastSeparator.java`.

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

## Method reference {#api}

### Search and consumption {#api-search-and-consumption}

expect and expectLast locate delimiters. readExpect consumes the delimiter on success and returns null if absent. String lengths in buffer operations are byte counts.

`net.hasor.cobble.io.bytes.BytesIO`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Read complete lines](buffer-line.md)
- [Buffers](index.md)
