---
slug: /category/schema-processing
sidebar_position: 4
omitLead: true
title: "数据处理"
description: "补值、裁剪和转换字段，将结果映射为 Java 对象、集合或数组，或写成 JSON、XML 和 YAML 文本。"
keywords: ["Cobble", "Java 17", "cobble-schema", "数据处理", "DefaultProcessor", "PruneProcessor", "VisitResult", "Transformer", "DataTree", "DataTarget"]
---

`visit()` 处理数据，原始输入保持不变。`result.output()` 返回只读数据树。调用 `tree.to(target)` 可将同一份数据转换为不同的结果。

## 用法 {#usage}

- `DefaultProcessor` — [填充默认值](defaults.md)。只补全缺失字段，保留显式传入的 `null`。
- `PruneProcessor` — [裁剪字段](prune.md)。移除模型未声明的字段。
- `VisitResult` — [组合处理器](clean.md)。在一次遍历中完成补值、裁剪和校验。
- `Transformer` — [自定义转换](transform.md)。按字段属性转换数据，例如去除姓名首尾的空格。
- `JavaTarget` — [对象映射](/docs/guides/schema-bean-output/)。按字段名或别名为 Java Bean 赋值。
- `JavaTarget` — [集合与数组](/docs/guides/schema-collection-output/)。按元素类型组合 List、Map 和数组。
- `DataMappingException` — [映射错误](/docs/guides/schema-mapping-errors/)。定位转换失败的字段。
- `JsonTarget`、`XmlTarget`、`YmlTarget` — [文本序列化](/docs/guides/schema-text-output/)。将同一份数据写成 JSON、XML 或 YAML。
- `DataTarget` — [自定义输出](/docs/guides/schema-output/)。返回自定义结果，或用 `DataWriter` 逐项写出。
