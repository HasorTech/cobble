---
slug: /category/codecs
sidebar_position: 15
title: "编解码"
sidebar_label: "编解码"
description: "从位操作和字节数组开始，按数据规模选择 Base64 字符串或流式处理，也可以查阅十六进制转换。"
keywords: ["Cobble", "Java", "编解码", "ByteUtils", "Base64", "Hex", "BitUtils", "Base64InputStream", "Base64OutputStream", "HexUtils", "MD5"]
omitLead: true
---

编解码工具用于处理二进制字段和文本表示之间的转换。可以按位检查标志、按指定宽度写入整数，也可以将字节转换成便于传输或排查问题的文本。

## 工具类和用法 {#usage}

- `BitUtils` — 判断掩码中的条件是否全部满足或至少满足一项。[位操作](bits.md)
- `ByteUtils` — 把数值写成指定宽度的字节数组。[转换为字节数组](byte-array.md)
- `Base64` — 在字节数组和 Base64 文本之间转换。[Base64 编解码](codecs.md)
- `Base64InputStream`、`Base64OutputStream` — 在读写流时处理任意长度的 Base64 数据。[流式 Base64](base64-stream.md)
- `HexUtils` — 在二进制位、字节数组和十六进制文本之间转换。[十六进制编解码](hex.md)
- `MD5` — 生成兼容既有文件格式的 MD5 摘要。[兼容旧格式的摘要文本](hex.md#digest)
