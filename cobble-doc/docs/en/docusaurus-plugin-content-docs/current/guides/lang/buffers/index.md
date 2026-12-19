---
slug: /category/buffers
sidebar_position: 11
title: "Buffers"
sidebar_label: "Buffers"
description: "Choose a buffer, wrap existing bytes, control read and write positions and extract lines from buffered data."
keywords: ["Cobble", "Java", "Buffers", "BytesIO", "markReader", "markWriter", "hasLine"]
omitLead: true
---

BytesIO holds bytes in memory and tracks unread data with separate read and write positions. It lets a reader wait for a complete message when input arrives in chunks.

## Classes and usage {#usage}

- `BytesIO` — Choose an allocation strategy or wrap existing storage. [Choose a buffer](bytes-io.md) · [Wrap existing data](wrap.md)
- `BytesIO` — Control positions and copy bounds for indexed and sequential access. [Mark buffer positions](cursor.md) · [Read integers by position](cursor.md#binary) · [Transfer byte blocks](buffer-copy.md)
- `BytesIO` — Read and write numeric fields with the required byte order. [Byte order and unsigned reads](byte-order.md)
- `ByteBufInputStream`, `ByteBufOutputStream` — Expose buffer data through stream interfaces. [Use buffer-backed streams](buffer-stream.md)
- `BytesIO` — Recognize complete records and consume delimited data. [Read complete lines](buffer-line.md) · [Read delimited messages](buffer-delim.md)
