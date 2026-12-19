---
slug: /category/xml
sidebar_position: 13
title: "XML"
sidebar_label: "XML"
description: "按读取、写入和处理节点的任务查看 XML 示例，并了解命名空间如何影响元素的识别。"
keywords: ["Cobble", "Java", "XML", "XmlParserKit", "Namespace", "XmlReader", "XmlAccept", "XmlWriter", "XmlElementHook", "XmlParserKitManager"]
omitLead: true
---

Cobble 开发版提供流式 XML 读写工具。XmlReader 按文档顺序产生事件，应用可以逐个处理事件，交给 XmlWriter 输出，或只监听指定路径下的元素。

## 工具类和用法 {#usage}

- `XmlReader`、`XmlAccept` — 按顺序读取文档、元素、属性和文本事件。[逐个读取元素](xml-stream.md)
- `XmlWriter` — 将事件写回 XML 输出流。[写出 XML](xml-write.md)
- `XmlParserKit`、`XmlElementHook` — 按节点路径注册元素、属性和文本处理函数。[注册元素回调](xml-hooks.md)
- `XmlParserKitManager` — 按命名空间 URI 分派同名元素。[按命名空间解析](xml-namespace.md)
