---
slug: /guides/codecs
sidebar_position: 3
title: "Base64 编解码 · Base64"
sidebar_label: "Base64 编解码"
description: "把二进制数据放入文本字段时，使用 base64EncodeFoArray 直接编码字节。此实现处理非三字节整倍数的尾组时可能抛出下标异常。任意长度输入请用流式 Base64。"
keywords: ["Cobble", "Java 17", "编解码", "文本编码", "Base64 编解码", "cobble-lang", "Base64", "base64EncodeFoArray", "base64DecodeToArray", "文本编码和旧摘要", "MD5", "base64Encode", "base64Decode", "线程内编解码"]
---

## 运行示例 {#example}

保存为 `src/main/java/CodecsDemo.java`。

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

## 结果说明 {#result}

```text
AQID
true
```

此实现处理非三字节整倍数的尾组时可能抛出下标异常。任意长度输入请用流式 Base64。

## 文本编码和旧摘要 {#encoded-text}

Base64 可以还原输入。MD5 示例仅展示旧数据摘要长度，不能用于密码存储或防篡改。

保存为 `src/main/java/EncodedText.java`。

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

## 线程内编解码 {#local-charset}

在当前线程内使用同一编码往返转换文本。编码器和解码器都有状态，避免跨线程共享。

保存为 `src/main/java/LocalCharset.java`。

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

## 方法参考 {#api}

### 文本和字节入口 {#api-text-and-byte-inputs}

根据输入输出选择字符串或字节数组版本。原始二进制数据直接走字节接口，未对齐的尾组使用流式版本。

`net.hasor.cobble.codec.Base64`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Base64.base64Decode(String)` | `s` | `String` |
| `Base64.base64DecodeToArray(String)` | `s` | `byte[]` |
| `Base64.base64Encode(String)` | `s` | `String` |
| `Base64.base64EncodeFoArray(byte[])` | `s` | `String` |

## 延伸阅读 {#related}

- [流式 Base64](base64-stream.md)
- [十六进制编解码](hex.md)
- [位操作](bits.md)
