---
slug: /category/objects
sidebar_position: 7
title: "Objects"
sidebar_label: "Objects"
description: "Explore tuples, pools and caches, or use the JavaBean guides to access, map and copy properties."
keywords: ["Cobble", "Java", "Objects", "Provider", "Tuple", "JavaBean", "LRU", "ObjectUtils", "RecycleObjectPool", "SimpleLRU", "BeanUtils", "BeanMap"]
omitLead: true
---

Cobble’s object utilities organize return values, manage instance reuse and transfer data between JavaBeans. A bean’s properties are accessible by name or through a map view.

## Classes and usage {#usage}

### Values and instance management {#instances}

- `ObjectUtils` — Supply null defaults, validate inputs, compare values and calculate hashes. [Handle null objects](values.md) · [Validate arguments](values.md#checks)
- `ObjectUtils` — Compare nullable values and hash array contents. [Compare objects and hash arrays](object-hash.md)
- `Tuple` — Return multiple typed values together. [Tuple](tuple.md)
- `Provider` — Scope instances to calls, threads or class loaders. [Choose a provider scope](providers.md)
- `RecycleObjectPool` — Borrow and return reusable objects. [Object pooling](object-pool.md)
- `SimpleLRU` — Bound a cache by evicting least recently used entries. [Evict LRU entries](cache.md)

### JavaBean properties {#properties}

- `BeanUtils` — Inspect fields, properties and accessors and read or write values by name. [Access bean properties](beans.md)
- `BeanUtils` — Find property descriptors, annotations and accessors. [Inspect bean metadata](bean-model.md)
- `BeanUtils` — Inspect field access and read or write fields by name. [Access fields by name](bean-field.md)
- `BeanUtils`, `Property` — Reuse accessors for fields and properties. [Reuse property accessors](property-access.md)
- `BeanMap` — Expose bean properties as a live map. [Expose a bean as a map](bean-map.md)
- `BeanUtils` — Copy one property or matching properties between beans. [Copy one property](copy-one.md) · [Copy bean properties](copy-all.md)
