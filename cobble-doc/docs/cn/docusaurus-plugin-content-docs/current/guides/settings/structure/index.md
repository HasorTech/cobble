---
slug: /category/structure
sidebar_position: 5
title: "配置结构"
sidebar_label: "配置结构"
description: "以订单和账单服务为例，了解 Cobble 如何用 getStringArray 读取多个地区、用 getNode 遍历配置节点，以及用 getSettings 隔离同名端口。"
keywords: ["Cobble", "Java", "配置结构", "Settings", "SettingNode", "getStringArray", "getSettings", "DefaultSettings"]
omitLead: true
---

Cobble 用树形结构组织配置。命名空间划分不同服务的配置范围，节点表示一组有层级关系的配置项，同一个键可以保存多个值。例如，订单和账单服务可以各自使用 `app.port`，订单服务还可以在 `app.region` 下配置多个地区。

## 工具类和用法 {#usage}

- `DefaultSettings` — 在一个键下追加多个值，按写入顺序读取数组。[多值配置](setting-multiple.md) · [逗号分隔文本](setting-multiple.md#list-input)
- `SettingNode` — 按相对路径读取字段、遍历子节点并取得完整路径。[配置节点](setting-nodes.md) · [可选节点](setting-nodes.md#missing-node)
- `Settings` — 通过 getSettings 选择命名空间，隔离不同服务的同名键。[命名空间视图](setting-namespace.md#scope)
