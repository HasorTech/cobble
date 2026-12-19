---
slug: /category/formats
sidebar_position: 4
title: "File formats"
sidebar_label: "File formats"
description: "Compare YAML, Properties and XML examples to see how configuration values are represented and retrieved in each format."
keywords: ["Cobble", "Java", "File formats", "DefaultSettings", "YAML", "Properties", "XML", "StreamType"]
omitLead: true
---

cobble-settings reads YAML, Properties and XML into a common tree. Applications query paths while each file format defines how to express nesting, attributes and repeated values.

## Classes and usage {#usage}

- `DefaultSettings`, `StreamType` — Parse lists, dotted keys and repeated elements into a common settings tree. [YAML](yaml.md) · [Properties](properties.md) · [Dotted paths](properties.md#key-path) · [XML](xml-settings.md) · [Root element](xml-settings.md#root-element)
