---
slug: /guides/byte-array
sidebar_position: 2
title: "Convert to bytes · ByteUtils"
sidebar_label: "Convert to bytes"
description: "Cobble ByteUtils · Specify the field width in bytes with toByteArray. Comparing two and four bytes for hexadecimal 0102 makes the byte order and padding visible."
keywords: ["Cobble", "Java 17", "Codecs", "Binary representation", "Convert to bytes", "cobble-lang", "ByteUtils", "toByteArray"]
---

## Run the example {#example}

Save the class as `src/main/java/ByteArrayDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ByteUtils;

public class ByteArrayDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.toString(ByteUtils.toByteArray(0x0102, 2)));
        System.out.println(Arrays.toString(ByteUtils.toByteArray(0x0102, 4)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ByteArrayDemo
```

## Reading the result {#result}

```text
[2, 1]
[2, 1, 0, 0]
```

Comparing two and four bytes for hexadecimal 0102 makes the byte order and padding visible.

## Method reference {#api}

### Number width {#api-number-width}

Check the type and protocol width before encoding. Reducing the width may discard high bits.

`net.hasor.cobble.ByteUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ByteUtils.isByteType(Class)` | `targetType` | `boolean` |
| `ByteUtils.toByteArray(int, int)` | `iSource, iArrayLen` | `byte[]` |

## Related guides {#related}

- [Manipulate bits](bits.md)
- [Base64 encoding](codecs.md)
- [Stream Base64 data](base64-stream.md)
