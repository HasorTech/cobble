---
slug: /category/collections
sidebar_position: 5
title: "集合"
sidebar_label: "集合"
description: "按任务查找列表分批、集合分组、树形结构和迭代器示例，或选择适合键类型的映射容器。"
keywords: ["Cobble", "Java", "集合", "CollectionUtils", "SpaceHashMap", "ConcurrentReferenceHashMap", "LinkedCaseInsensitiveMap", "IntHashMap", "WeakHashSet", "WeakArrayList", "BufferedIterator", "CursorArrayList"]
omitLead: true
---

集合工具负责组织和遍历多条数据。CollectionUtils 可以把列表分批、按键分组或构建树，专用的 Map 和 Set 则支持不同的键类型、查找规则和引用方式。

## 工具类和用法 {#usage}

### 数据组织 {#processing}

- `CollectionUtils` — 检查集合、按批次拆分、按键分组并构建树形结构。[列表分批](collections.md) · [分批处理订单号](strings-collections.md) · [按键分组](group.md) · [构建树形结构](tree.md)
- `CollectionUtils` — 构造列表和映射，检查集合交集。[构造列表和映射](collection-create.md)
- `CollectionUtils` — 合并多个迭代器，遍历时转换元素或适配 Enumeration。[合并迭代器](merge-iterator.md) · [转换遍历结果](convert-iterator.md)
- `CollectionUtils` — 将迭代器转为枚举并串联多个数据源。[适配 Enumeration](enumerations.md)

### 映射和引用 {#containers}

- `LinkedCaseInsensitiveMap` — 按插入顺序保存键值并忽略键名大小写。[忽略键的大小写](maps.md)
- `IntHashMap` — 直接使用整数键查找和移除对象。[使用整数键](int-map.md)
- `SpaceHashMap` — 按命名空间分隔同名键，支持跨空间读取。[使用命名空间](space-map.md)
- `ConcurrentReferenceHashMap` — 让并发映射中的缓存条目可被回收。[按引用保存映射](ref-map.md)
- `WeakHashSet`、`WeakArrayList` — 以弱引用跟踪对象，避免集合本身延长对象寿命。[弱引用集合](weak-set.md)
- `WeakArrayList` — 按下标访问弱引用元素，清理已失效的引用。[弱引用列表](weak-list.md)
- `BufferedIterator`、`CursorArrayList` — 缓存迭代结果以便回退，或从列表头部连续消费元素。[回退读取和队首消费](iteration.md)
