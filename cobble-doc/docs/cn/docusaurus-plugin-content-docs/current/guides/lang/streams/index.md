---
slug: /category/streams
sidebar_position: 10
title: "IO流"
sidebar_label: "IO流"
description: "选择字节流和字符流之间的适配方式，逐行处理输入，或在输出达到阈值后切换存储位置。"
keywords: ["Cobble", "Java", "IO流", "IOUtils", "Reader", "Writer", "DeferredFileOutputStream", "ReaderInputStream", "WriterOutputStream", "BlackHoleOutputStream"]
omitLead: true
---

IO 流工具负责在输入端和输出端之间传递数据。它可以直接复制字节、逐行消费文本，也可以在字节流与字符流之间按指定编码转换。

## 工具类和用法 {#usage}

- `IOUtils` — 逐行遍历文本或批量读写多行内容。[逐行读取](line-iterator.md)
- `IOUtils` — 复制、跳过和比较流中的内容，控制读取长度和关闭时机。[复制流](streams.md) · [忽略换行差异](streams.md#comparison)
- `IOUtils` — 按精确长度跳过或读取数据并检查截断。[定长读取和跳过](stream-boundary.md)
- `IOUtils` — 按字符集在流、字节数组和文本之间转换。[转换流和文本](stream-convert.md)
- `ReaderInputStream` — 把字符输入按指定字符集编码为字节。[将 Reader 转为输入流](stream-adapters.md)
- `WriterOutputStream` — 把输出字节解码后写入字符目标。[将输出流接到 Writer](writer-stream.md)
- `DeferredFileOutputStream` — 在内存中积累输出并在超过阈值时切换到文件。[超过阈值后写入文件](deferred-stream.md)
- `ByteArrayOutputStream` — 收集内存输出、复制到下游并复用存储。[复用内存输出流](memory-stream.md)
- `BlackHoleOutputStream` — 接收并丢弃输出，供无需保留结果的调用使用。[丢弃输出](streams.md#discard)
