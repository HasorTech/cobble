---
slug: /category/extensions
sidebar_position: 5
title: "类型扩展"
sidebar_label: "类型扩展"
description: "在生成的类型上添加接口和 JavaBean 属性，或使用动态属性监听器观察值的变化。"
keywords: ["Cobble", "Java", "类型扩展", "JavaBean", "NotifyDynamicProperty", "ProxyFactory", "DynamicConfig", "ReadWriteType"]
omitLead: true
---

类型扩展用于给生成的代理类型增加接口或 JavaBean 属性，原类的声明保持不变。业务代码可以通过新增接口调用方法，也可以按属性名读写代理实例上的数据。

## 工具类和用法 {#usage}

- `DynamicConfig` — 通过 addImplements 添加接口并指定方法处理逻辑。[添加接口](dynamic-interfaces.md) · [多方法接口](dynamic-interfaces.md#interface-handler)
- `DynamicConfig`、`ReadWriteType` — 通过 addProperty 定义属性类型和读写权限。[添加动态属性](dynamic-properties.md)
- `NotifyDynamicProperty` — 监听代理实例上属性值的变化并解除监听。[监听属性变更](property-change.md) · [监听器生命周期](property-change.md#listener-lifecycle)
