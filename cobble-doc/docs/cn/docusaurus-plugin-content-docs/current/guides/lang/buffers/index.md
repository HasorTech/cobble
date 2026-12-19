---
slug: /category/buffers
sidebar_position: 11
title: "缓冲区"
sidebar_label: "缓冲区"
description: "以分段到达的消息为例，介绍 BytesIO 的容量选择和数组包装方式，说明如何恢复读位置、提交写入范围并用 hasLine 判断一行是否完整。"
keywords: ["Cobble", "Java", "缓冲区", "BytesIO", "markReader", "markWriter", "hasLine"]
omitLead: true
---

BytesIO 在内存中暂存字节，用独立的读写位置跟踪还未消费的数据。它适合处理分段到达的消息，让调用方在数据完整后再读取。

## 工具类和用法 {#usage}

- `BytesIO` — 选择分配策略，包装或复制已有存储。[选择缓冲区类型](bytes-io.md) · [包装已有数据](wrap.md)
- `BytesIO` — 区分按位置访问和顺序读写，控制游标和复制范围。[标记读写位置](cursor.md) · [按位置读取整数](cursor.md#binary) · [传递字节块](buffer-copy.md)
- `BytesIO` — 选择字节序和有符号或无符号字段。[字节序和无符号读取](byte-order.md)
- `ByteBufInputStream`、`ByteBufOutputStream` — 把缓冲区适配为输入或输出流。[缓冲区流适配](buffer-stream.md)
- `BytesIO` — 识别完整消息并按行或分隔符消费。[读取完整行](buffer-line.md) · [按分隔符读取](buffer-delim.md)
