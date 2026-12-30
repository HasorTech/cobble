---
slug: /category/schema-traversal
sidebar_position: 3
omitLead: true
title: "数据遍历"
description: "用 Traverser 遍历 Map、Java Bean、JSON、XML 和 YAML，读取每个节点的原始值、数据路径和结构声明。"
keywords: ["Cobble", "Java 17", "cobble-schema", "数据遍历", "Traverser", "VisitContext", "TreeTraverser", "BeanTraverser", "JsonTraverser", "XmlTraverser", "YmlTraverser"]
---

`Traverser` 沿实际数据逐层访问对象成员和数组元素，同时在[结构模型](../model/index.md)中查找对应的声明。处理器可以在每个节点上同时拿到数据和声明。

```text
Order                     Schema
\-- items                 \-- items[]
    |-- [0]                   \-- quantity
    |   \-- quantity = 2
    \-- [1]
        \-- quantity = 3
```

两条订单明细分别位于 `/items/0` 和 `/items/1`。它们的数量值不同，都由 `items[].quantity` 描述。

## 通用 API {#usage}

- `Traverser` — [遍历器用法](events.md)。用 `visit` 从根类型开始，或用 `visitAt` 指定入口。通过回调跟踪节点路径，对照[原始值与处理结果](events.md#source)。

## 按输入选择遍历器 {#formats}

- `TreeTraverser` — [遍历键值对](inputs.md)。按键访问 Map，按下标读取嵌套的 List。
- `BeanTraverser` — [遍历对象属性](bean-input.md)。通过 getter 或字段读取 Java Bean 的属性。
- `JsonTraverser` — [遍历数组字段](json.md)。解析 JSON 文本，按路径读取数组中的字段。
- `XmlTraverser` — [遍历文档元素](xml.md)。读取 XML 属性和子元素，按数组声明访问重复元素。
- `YmlTraverser` — [映射与序列](yaml.md)。读取 YAML 映射和序列，保留编号的前导零。
