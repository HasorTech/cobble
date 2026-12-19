---
slug: /category/objects
sidebar_position: 7
title: "对象"
sidebar_label: "对象"
description: "按对象的使用方式选择元组、对象池和缓存，或查看 JavaBean 属性访问、映射和复制示例。"
keywords: ["Cobble", "Java", "对象", "Provider", "Tuple", "JavaBean", "LRU", "ObjectUtils", "RecycleObjectPool", "SimpleLRU", "BeanUtils", "BeanMap"]
omitLead: true
---

对象工具用于组织返回值、管理实例的创建和复用，以及在 JavaBean 之间传递数据。已有对象可以按属性名访问，也可以直接作为 Map 视图使用。

## 工具类和用法 {#usage}

### 对象和实例管理 {#instances}

- `ObjectUtils` — 提供空值回退、参数检查、比较和哈希计算。[处理空对象](values.md) · [参数校验](values.md#checks)
- `ObjectUtils` — 比较可空对象并计算数组内容的哈希值。[比较对象和数组哈希](object-hash.md)
- `Tuple` — 把不同类型的多个值组合成一个返回结果。[元组类型（Tuple）](tuple.md)
- `Provider` — 按调用、线程或类加载器控制实例的创建和共享范围。[选择实例作用域](providers.md)
- `RecycleObjectPool` — 借用并归还可重复使用的对象。[对象池化](object-pool.md)
- `SimpleLRU` — 限制缓存大小，优先淘汰最久未使用的条目。[LRU 缓存淘汰](cache.md)

### JavaBean 属性 {#properties}

- `BeanUtils` — 检查字段、属性和访问器，按名称读取或修改对象。[读写属性](beans.md)
- `BeanUtils` — 定位属性描述符、注解和访问方法。[检查属性元数据](bean-model.md)
- `BeanUtils` — 检查字段权限并按名称读写字段。[直接访问字段](bean-field.md)
- `BeanUtils`、`Property` — 将字段或属性封装为可复用的读写接口。[复用属性访问器](property-access.md)
- `BeanMap` — 通过 Map 视图读写原对象的属性。[映射为 Map](bean-map.md)
- `BeanUtils` — 在对象之间复制指定属性或全部同名属性。[复制单个属性](copy-one.md) · [批量复制属性](copy-all.md)
