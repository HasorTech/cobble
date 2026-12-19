---
slug: /guides/hex
sidebar_position: 5
title: "十六进制编解码 · HexUtils"
sidebar_label: "十六进制编解码"
description: "Cobble HexUtils · 打印报文字节时，每个字节使用两位十六进制。Java 的 byte 有符号，因此 FF 解码后在数组里显示为 -1。"
keywords: ["Cobble", "Java 17", "编解码", "文本编码", "十六进制编解码", "cobble-lang", "HexUtils", "bytes2hex", "hex2bytes", "MD5", "getBytes", "encodeMD5", "位串和十六进制", "bytes2bit", "bit2hex"]
---

## 运行示例 {#example}

保存为 `src/main/java/HexDemo.java`。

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

## 结果说明 {#result}

```text
000FFF
[0, 15, -1]
```

Java 的 byte 有符号，因此 FF 解码后在数组里显示为 -1。

## 兼容旧格式的摘要文本 {#digest}

旧文件清单如果使用 MD5 字段，可以直接对原始字节计算摘要并取得十六进制文本。

保存为 `src/main/java/HexDigestExample.java`。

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

这里明确指定 UTF-8，使不同平台的输入字节一致。十六进制编码可以还原原始字节，摘要则用于比对。

## 位串和十六进制 {#binary-digits}

位串省略了前导零。转回十六进制和数组后，检查两个字节的值。

保存为 `src/main/java/BinaryDigits.java`。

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

## 方法参考 {#api}

### 三种表示 {#api-three-representations}

按方法名中 2 的左右两侧确定转换方向。bit 表示位文本，hex 表示十六进制文本，bytes 表示原始字节。

`net.hasor.cobble.codec.HexUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `HexUtils.bit2bytes(String)` | `bitString` | `byte[]` |
| `HexUtils.bit2hex(String)` | `bitString` | `String` |
| `HexUtils.bytes2bit(byte[])` | `bytes` | `String` |
| `HexUtils.bytes2hex(byte[])` | `b` | `String` |
| `HexUtils.hex2bit(String)` | `hexStr` | `String` |
| `HexUtils.hex2bytes(String)` | `hexStr` | `byte[]` |

### 旧清单校验 {#api-legacy-manifests}

复现已有清单时，先确认输入字节和摘要文本的大小写约定。文本先用约定字符集编码，再调用字节重载。

`net.hasor.cobble.codec.MD5`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `MD5.encodeMD5(byte[])` | `source` | `String` |
| `MD5.getMD5(String)` | `source` | `String` |
| `MD5.getMD5(byte[])` | `source` | `String` |

## 延伸阅读 {#related}

- [Base64 编解码](codecs.md)
- [流式 Base64](base64-stream.md)
- [位操作](bits.md)
