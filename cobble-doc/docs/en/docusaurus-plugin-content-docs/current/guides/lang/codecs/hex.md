---
slug: /guides/hex
sidebar_position: 5
title: "Hexadecimal encoding · HexUtils"
sidebar_label: "Hexadecimal encoding"
description: "Cobble HexUtils · Display a packet using two hex digits per byte. Java bytes are signed, so decoding FF shows -1 in the array."
keywords: ["Cobble", "Java 17", "Codecs", "Text encodings", "Hexadecimal encoding", "cobble-lang", "HexUtils", "bytes2hex", "hex2bytes", "MD5", "getBytes", "encodeMD5", "Bit strings and hex", "bytes2bit", "bit2hex"]
---

## Run the example {#example}

Save the class as `src/main/java/HexDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.codec.HexUtils;

public class HexDemo {
    public static void main(String[] args) throws Exception {
        byte[] data = {0, 15, -1};
        String text = HexUtils.bytes2hex(data);
        System.out.println(text);
        System.out.println(Arrays.toString(HexUtils.hex2bytes(text)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=HexDemo
```

## Reading the result {#result}

```text
000FFF
[0, 15, -1]
```

Java bytes are signed, so decoding FF shows -1 in the array.

## Legacy digest text {#digest}

For a legacy manifest with an MD5 field, compute the hexadecimal digest of the original bytes.

Save as `src/main/java/HexDigestExample.java`.

```java
import net.hasor.cobble.codec.MD5;

public class HexDigestExample {
    public static void main(String[] args) throws Exception {
        byte[] bytes = "abc".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        System.out.println(MD5.encodeMD5(bytes));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=HexDigestExample
```

```text
900150983cd24fb0d6963f7d28e17f72
```

Explicit UTF-8 encoding keeps the input bytes consistent across platforms. Hex encoding preserves the original bytes, while a digest is used for comparison.

## Bit strings and hex {#binary-digits}

The bit string omits leading zeros. Inspect the two byte values after converting back to hex and bytes.

Save as `src/main/java/BinaryDigits.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.codec.HexUtils;

public class BinaryDigits {
    public static void main(String[] args) throws Exception {
        String bits = HexUtils.bytes2bit(new byte[]{1, 15});
        System.out.println(Arrays.asList(bits, HexUtils.bit2hex(bits)));
        System.out.println(Arrays.asList(
                HexUtils.hex2bit("010f"), Arrays.toString(HexUtils.bit2bytes(bits))));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BinaryDigits
```

```text
[100001111, 010F]
[100001111, [1, 15]]
```

## Method reference {#api}

### Three representations {#api-three-representations}

Read the conversion direction on either side of 2. bit denotes bit text, hex hexadecimal text and bytes raw data.

`net.hasor.cobble.codec.HexUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `HexUtils.bit2bytes(String)` | `bitString` | `byte[]` |
| `HexUtils.bit2hex(String)` | `bitString` | `String` |
| `HexUtils.bytes2bit(byte[])` | `bytes` | `String` |
| `HexUtils.bytes2hex(byte[])` | `b` | `String` |
| `HexUtils.hex2bit(String)` | `hexStr` | `String` |
| `HexUtils.hex2bytes(String)` | `hexStr` | `byte[]` |

### Legacy manifests {#api-legacy-manifests}

To reproduce a legacy manifest, check the input bytes and required letter case. Encode text in the agreed charset before using a byte overload.

`net.hasor.cobble.codec.MD5`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MD5.encodeMD5(byte[])` | `source` | `String` |
| `MD5.getMD5(String)` | `source` | `String` |
| `MD5.getMD5(byte[])` | `source` | `String` |

## Related guides {#related}

- [Base64 encoding](codecs.md)
- [Stream Base64 data](base64-stream.md)
- [Manipulate bits](bits.md)
