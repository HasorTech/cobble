---
slug: /category/streams
sidebar_position: 10
title: "I/O streams"
sidebar_label: "I/O streams"
description: "Adapt byte and character streams, process input line by line and switch output storage at a threshold."
keywords: ["Cobble", "Java", "I/O streams", "IOUtils", "Reader", "Writer", "DeferredFileOutputStream", "ReaderInputStream", "WriterOutputStream", "BlackHoleOutputStream"]
omitLead: true
---

Cobble’s stream utilities transfer data between sources and destinations. They copy bytes, iterate over lines and bridge byte and character streams with a specified encoding.

## Classes and usage {#usage}

- `IOUtils` — Iterate over lines or read and write groups of lines. [Iterate over lines](line-iterator.md)
- `IOUtils` — Copy, skip and compare stream content and control reads and closing. [Copy streams](streams.md) · [Ignore line-ending differences](streams.md#comparison)
- `IOUtils` — Skip or read exact lengths and detect truncated input. [Read exact lengths](stream-boundary.md)
- `IOUtils` — Convert streams, byte arrays and text using a charset. [Convert streams and text](stream-convert.md)
- `ReaderInputStream` — Encode character input as a byte stream. [Adapt a Reader](stream-adapters.md)
- `WriterOutputStream` — Decode byte output into a character writer. [Adapt a Writer](writer-stream.md)
- `DeferredFileOutputStream` — Buffer output in memory and spill to disk above a threshold. [Spill data to disk](deferred-stream.md)
- `ByteArrayOutputStream` — Collect output, transfer it and reuse storage. [Reuse an in-memory stream](memory-stream.md)
- `BlackHoleOutputStream` — Accept output without retaining its content. [Discard output](streams.md#discard)
