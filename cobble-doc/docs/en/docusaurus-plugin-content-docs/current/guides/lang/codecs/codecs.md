---
slug: /guides/codecs
sidebar_position: 3
title: "Base64 encoding · Base64"
sidebar_label: "Base64 encoding"
description: "Cobble Base64 · Use base64EncodeFoArray to represent binary data in a text field. An incomplete three-byte group can trigger an index error in this implementation."
keywords: ["Cobble", "Java 17", "Codecs", "Text encodings", "Base64 encoding", "cobble-lang", "Base64", "base64EncodeFoArray", "base64DecodeToArray", "Text encoding and legacy digests", "MD5", "base64Encode", "base64Decode", "Thread-local encoding and decoding"]
---

## Run the example {#example}

Save the class as `src/main/java/CodecsDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.codec.Base64;

public class CodecsDemo {
    public static void main(String[] args) throws Exception {
        byte[] input = {1, 2, 3};
        String text = Base64.base64EncodeFoArray(input);
        System.out.println(text);
        System.out.println(Arrays.equals(input, Base64.base64DecodeToArray(text)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CodecsDemo
```

## Reading the result {#result}

```text
AQID
true
```

An incomplete three-byte group can trigger an index error in this implementation. Use the streaming API for arbitrary lengths.

## Text encoding and legacy digests {#encoded-text}

Base64 recovers the input. The MD5 example shows the length of a legacy digest only. Do not use it for passwords or tamper protection.

Save as `src/main/java/EncodedText.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.codec.Base64;
import net.hasor.cobble.codec.MD5;

public class EncodedText {
    public static void main(String[] args) throws Exception {
        String encoded = Base64.base64Encode("abc");
        System.out.println(Arrays.asList(encoded, Base64.base64Decode(encoded)));
        System.out.println(MD5.getMD5("abc").length());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EncodedText
```

```text
[YWJj, abc]
32
```

## Thread-local encoding and decoding {#local-charset}

Round-trip text on the current thread. The encoder and decoder are stateful, so keep them on that thread.

Save as `src/main/java/LocalCharset.java`.

```java
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.text.ThreadLocalCoders;

public class LocalCharset {
    public static void main(String[] args) throws Exception {
        var encoder = ThreadLocalCoders.encoderFor(StandardCharsets.UTF_8);
        var decoder = ThreadLocalCoders.decoderFor("UTF-8");
        System.out.println(decoder.decode(encoder.encode(CharBuffer.wrap("café"))).toString());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LocalCharset
```

```text
café
```

## Method reference {#api}

### Text and byte inputs {#api-text-and-byte-inputs}

Choose text or byte overloads to match both endpoints. Keep binary data as bytes and use the streaming implementation for partial trailing groups.

`net.hasor.cobble.codec.Base64`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Base64.base64Decode(String)` | `s` | `String` |
| `Base64.base64DecodeToArray(String)` | `s` | `byte[]` |
| `Base64.base64Encode(String)` | `s` | `String` |
| `Base64.base64EncodeFoArray(byte[])` | `s` | `String` |

## Related guides {#related}

- [Stream Base64 data](base64-stream.md)
- [Hexadecimal encoding](hex.md)
- [Manipulate bits](bits.md)
