---
slug: /guides/byte-array
sidebar_position: 2
title: "转换为字节数组 · ByteUtils"
sidebar_label: "转换为字节数组"
description: "Cobble ByteUtils · 使用 toByteArray 指定整数字段的字节宽度。用十六进制 0102 对比两字节和四字节输出，可以直接看出字节顺序。"
keywords: ["Cobble", "Java 17", "编解码", "二进制表示", "转换为字节数组", "cobble-lang", "ByteUtils", "toByteArray"]
---

## 运行示例 {#example}

保存为 `src/main/java/ByteArrayDemo.java`。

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

## 结果说明 {#result}

```text
[2, 1]
[2, 1, 0, 0]
```

用十六进制 0102 对比两字节和四字节输出，可以直接看出字节顺序。

## 方法参考 {#api}

### 数字宽度 {#api-number-width}

先校验字段类型与协议宽度，再转换成字节序列。缩短宽度可能丢失高位。

`net.hasor.cobble.ByteUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ByteUtils.isByteType(Class)` | `targetType` | `boolean` |
| `ByteUtils.toByteArray(int, int)` | `iSource, iArrayLen` | `byte[]` |

## 延伸阅读 {#related}

- [位操作](bits.md)
- [Base64 编解码](codecs.md)
- [流式 Base64](base64-stream.md)
