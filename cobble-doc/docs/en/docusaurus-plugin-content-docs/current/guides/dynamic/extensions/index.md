---
slug: /category/extensions
sidebar_position: 5
title: "Type extensions"
sidebar_label: "Type extensions"
description: "Add interfaces and JavaBean properties to a generated type or observe changes with a dynamic property listener."
keywords: ["Cobble", "Java", "Type extensions", "JavaBean", "NotifyDynamicProperty", "ProxyFactory", "DynamicConfig", "ReadWriteType"]
omitLead: true
---

Type extensions add interfaces and JavaBean properties to a generated proxy while leaving the original class unchanged. Clients can invoke the added methods or read and write properties by name.

## Classes and usage {#usage}

- `DynamicConfig` — Add interfaces and dispatch their methods with addImplements. [Add an interface](dynamic-interfaces.md) · [Multiple interface methods](dynamic-interfaces.md#interface-handler)
- `DynamicConfig`, `ReadWriteType` — Define property types and accessor permissions with addProperty. [Add dynamic properties](dynamic-properties.md)
- `NotifyDynamicProperty` — Observe property changes on a proxy instance and remove listeners. [Observe property changes](property-change.md) · [Listener lifetime](property-change.md#listener-lifecycle)
