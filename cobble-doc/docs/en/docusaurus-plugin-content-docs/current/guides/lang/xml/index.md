---
slug: /category/xml
sidebar_position: 13
title: "XML"
sidebar_label: "XML"
description: "Read and write XML streams, handle nodes through callbacks and distinguish elements by namespace."
keywords: ["Cobble", "Java", "XML", "XmlParserKit", "Namespace", "XmlReader", "XmlAccept", "XmlWriter", "XmlElementHook", "XmlParserKitManager"]
omitLead: true
---

The development build supports streaming XML. XmlReader emits events in document order. Applications can process events individually, forward them to XmlWriter or register handlers for selected paths.

## Classes and usage {#usage}

- `XmlReader`, `XmlAccept` — Consume document, element, attribute and text events in order. [Read XML elements](xml-stream.md)
- `XmlWriter` — Write events to an XML output stream. [Write XML](xml-write.md)
- `XmlParserKit`, `XmlElementHook` — Register element, attribute and text handlers by path. [Register element hooks](xml-hooks.md)
- `XmlParserKitManager` — Route elements sharing a name by namespace URI. [Parse by namespace](xml-namespace.md)
