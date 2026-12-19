---
slug: /category/files
sidebar_position: 9
title: "文件"
sidebar_label: "文件"
description: "从查找日志文件到定位最近的记录，了解如何解析文件名、遍历目录，以及何时使用文本读取、RandomFile 按字节分段读取或倒序逐行读取。"
keywords: ["Cobble", "Java", "文件", "RandomFile", "IOUtils", "File", "ResourcesUtils", "FilenameUtils", "FileUtils", "ReversedLinesFileReader"]
omitLead: true
---

文件工具处理磁盘上的路径、目录和文件内容。可以从文件名定位目标，按条件遍历目录，也可以只读取大文件的一段或末尾几行。

## 工具类和用法 {#usage}

- `ResourcesUtils` — 通过类加载器定位资源并打开输入流。[类路径中的资源名](filename.md#resource)
- `FilenameUtils` — 拆解文件名和扩展名，合并路径并统一分隔符。[解析文件名](filename.md) · [规范化路径](filename.md#normalize)
- `FileUtils` — 遍历和筛选目录，识别符号链接并清理文件。[遍历目录](files.md)
- `FileUtils` — 清空目录内容或删除整个临时目录。[清理临时目录](clean-dir.md)
- `FileUtils` — 按指定编码读写文本、字节或整行内容。[读写文本文件](file-text.md)
- `FileUtils` — 指定编码、行结束符和按行追加模式。[按行追加文件](file-lines.md)
- `RandomFile` — 从指定字节位置读取文件片段。[分段读取文件](large-files.md)
- `ReversedLinesFileReader` — 从文件末尾开始逐行读取内容。[倒序读取日志](reverse-lines.md)
