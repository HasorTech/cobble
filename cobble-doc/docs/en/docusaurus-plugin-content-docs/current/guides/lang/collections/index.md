---
slug: /category/collections
sidebar_position: 5
title: "Collections"
sidebar_label: "Collections"
description: "Batch lists, group elements, build trees and combine iterators. Explore map implementations for different key types."
keywords: ["Cobble", "Java", "Collections", "CollectionUtils", "SpaceHashMap", "ConcurrentReferenceHashMap", "LinkedCaseInsensitiveMap", "IntHashMap", "WeakHashSet", "WeakArrayList", "BufferedIterator", "CursorArrayList"]
omitLead: true
---

CollectionUtils partitions lists, groups records and builds trees. Specialized maps and sets let you control key types, lookup rules and how entries are referenced.

## Classes and usage {#usage}

### Data organization {#processing}

- `CollectionUtils` — Inspect collections, partition batches, group by key and build trees. [Partition a list](collections.md) · [Batch order IDs](strings-collections.md) · [Group by key](group.md) · [Build a tree](tree.md)
- `CollectionUtils` — Create lists and maps and test for shared values. [Create lists and maps](collection-create.md)
- `CollectionUtils` — Chain iterators, transform elements lazily and adapt enumerations. [Merge iterators](merge-iterator.md) · [Transform an iterator](convert-iterator.md)
- `CollectionUtils` — Adapt iterators and chain enumerations. [Adapt enumerations](enumerations.md)

### Maps and references {#containers}

- `LinkedCaseInsensitiveMap` — Keep insertion order and look up keys without case sensitivity. [Ignore key case](maps.md)
- `IntHashMap` — Look up and remove values by primitive integer keys. [Use integer keys](int-map.md)
- `SpaceHashMap` — Separate identical keys by namespace and query across spaces. [Use namespaced keys](space-map.md)
- `ConcurrentReferenceHashMap` — Store reclaimable entries in a concurrent map. [Store entries by reference](ref-map.md)
- `WeakHashSet`, `WeakArrayList` — Track objects without retaining them strongly. [Use a weak set](weak-set.md)
- `WeakArrayList` — Access weak entries by index and purge stale references. [Weak reference lists](weak-list.md)
- `BufferedIterator`, `CursorArrayList` — Replay buffered items or consume a list from the head. [Replay and consume elements](iteration.md)
