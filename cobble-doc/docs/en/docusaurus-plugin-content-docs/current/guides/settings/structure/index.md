---
slug: /category/structure
sidebar_position: 5
title: "Configuration structure"
sidebar_label: "Configuration structure"
description: "Read multiple values, navigate nested nodes and use namespaces to separate groups of settings."
keywords: ["Cobble", "Java", "Configuration structure", "Settings", "SettingNode", "getStringArray", "getSettings", "DefaultSettings"]
omitLead: true
---

Cobble organizes settings as trees. Namespaces separate services, nodes group related keys and a key can hold several values. Orders and billing can each define `app.port`, while orders can also list several regions under `app.region`.

## Classes and usage {#usage}

- `DefaultSettings` — Append several values to a key and retrieve them in insertion order. [Multiple values](setting-multiple.md) · [Delimited text](setting-multiple.md#list-input)
- `SettingNode` — Read relative fields, traverse children and inspect full paths. [Configuration nodes](setting-nodes.md) · [Optional nodes](setting-nodes.md#missing-node)
- `Settings` — Select a namespace with getSettings to isolate keys shared by services. [Namespace views](setting-namespace.md#scope)
