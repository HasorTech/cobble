---
slug: /category/schema-traversal
sidebar_position: 3
omitLead: true
title: "Data traversal"
description: "Use Traverser with maps, Java beans, JSON, XML and YAML. Read the original value, data path and declaration of each node."
keywords: ["Cobble", "Java 17", "cobble-schema", "Data traversal", "Traverser", "VisitContext", "TreeTraverser", "BeanTraverser", "JsonTraverser", "XmlTraverser", "YmlTraverser"]
---

A `Traverser` follows object members and array elements in the input and looks up their declarations in the [data model](../model/index.md). A processor can inspect both the value and the declaration at each node.

```text
Order                     Schema
\-- items                 \-- items[]
    |-- [0]                   \-- quantity
    |   \-- quantity = 2
    \-- [1]
        \-- quantity = 3
```

The two line items are at `/items/0` and `/items/1`. Their quantities differ, but both use the same `items[].quantity` declaration.

## Common API {#usage}

- `Traverser` — [API usage](events.md). Start at the root with `visit` or select a named definition with `visitAt`. Use callbacks to track paths and compare [original and processed values](events.md#source).

## Choose a traverser by input {#formats}

- `TreeTraverser` — [Traverse a Map](inputs.md). Read fields by key and nested lists by index.
- `BeanTraverser` — [Traverse a Java Bean](bean-input.md). Read properties through getters or fields.
- `JsonTraverser` — [Traverse JSON data](json.md). Parse JSON text and locate fields in array elements by path.
- `XmlTraverser` — [Traverse XML data](xml.md). Read attributes and child elements and visit repeated elements as an array.
- `YmlTraverser` — [Traverse YAML data](yaml.md). Read mappings and sequences and preserve leading zeros in identifiers.
