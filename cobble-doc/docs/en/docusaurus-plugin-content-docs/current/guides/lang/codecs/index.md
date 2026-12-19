---
slug: /category/codecs
sidebar_position: 15
title: "Codecs"
sidebar_label: "Codecs"
description: "Explore bits and byte arrays, choose between Base64 strings and streams, or convert bytes to hexadecimal text."
keywords: ["Cobble", "Java", "Codecs", "ByteUtils", "Base64", "Hex", "BitUtils", "Base64InputStream", "Base64OutputStream", "HexUtils", "MD5"]
omitLead: true
---

Cobble’s codecs bridge binary fields and text. They inspect flags, encode integers at a chosen width and represent bytes as text for transport or debugging.

## Classes and usage {#usage}

- `BitUtils` — Check all or any of the specified mask bits. [Manipulate bits](bits.md)
- `ByteUtils` — Represent numbers at a specified byte width. [Convert to bytes](byte-array.md)
- `Base64` — Convert byte arrays to and from Base64 text. [Base64 encoding](codecs.md)
- `Base64InputStream`, `Base64OutputStream` — Process arbitrary-length Base64 data during stream I/O. [Stream Base64 data](base64-stream.md)
- `HexUtils` — Convert between bit strings, bytes and hexadecimal text. [Hexadecimal encoding](hex.md)
- `MD5` — Produce MD5 digests for legacy formats. [Legacy digest text](hex.md#digest)
