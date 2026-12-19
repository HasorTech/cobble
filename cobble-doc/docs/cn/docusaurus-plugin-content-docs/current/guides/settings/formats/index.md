---
slug: /category/formats
sidebar_position: 4
title: "配置格式"
sidebar_label: "配置格式"
description: "对照 YAML、Properties 和 XML 示例，了解同一类配置值在不同文件中如何表示和读取。"
keywords: ["Cobble", "Java", "配置格式", "DefaultSettings", "YAML", "Properties", "XML", "StreamType"]
omitLead: true
---

cobble-settings 将 YAML、Properties 和 XML 文件读入统一的配置树。应用通过路径取值，文件格式决定了层级、属性和重复值在文件中的写法。

## 工具类和用法 {#usage}

- `DefaultSettings`、`StreamType` — 按指定格式解析文件，把列表、点分键和重复元素映射到配置树。[YAML](yaml.md) · [Properties](properties.md) · [点分路径](properties.md#key-path) · [XML](xml-settings.md) · [根元素](xml-settings.md#root-element)
