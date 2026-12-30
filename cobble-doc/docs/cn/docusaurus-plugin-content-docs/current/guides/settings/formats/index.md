---
slug: /category/formats
sidebar_position: 4
title: "配置格式"
description: "对照 YAML、Properties 和 XML 示例，了解同一类配置值在不同文件中如何表示和读取。"
keywords: ["Cobble", "Java", "配置格式", "DefaultSettings", "YAML", "Properties", "XML", "StreamType"]
omitLead: true
---

cobble-settings 将 YAML、Properties 和 XML 文件读入统一的配置树。应用通过路径取值，文件格式决定了层级、属性和重复值在文件中的写法。

## 工具类和用法 {#usage}

- `YAML` — [嵌套配置](yaml.md)。读取对象中的字段和列表。
- `Properties` — [点分键配置](properties.md)。用[点分路径](properties.md#key-path)访问多级配置。
- `XML` — [元素与属性](xml-settings.md)。从[根元素](xml-settings.md#root-element)下一级开始读取属性和重复元素。
