---
slug: /guides/overview
sidebar_position: 1
title: "Introduction to the Cobble Java toolkit"
sidebar_label: "What is Cobble?"
description: "Choose Cobble modules for Java utilities, dynamic proxies, resource discovery, configuration or data validation. Start with a Maven example that reads YAML settings."
keywords: ["Cobble", "Java 17", "Getting started", "What is Cobble?", "Java", "Maven", "cobble-lang", "cobble-dynamic", "cobble-loader", "cobble-settings", "cobble-schema", "module selection"]
---

Cobble is a modular Java toolkit for common utilities, dynamic proxies, resource loading, configuration, data modeling and validation. Applications and frameworks can use each module independently.

Start with the [configuration quick start](../settings/quickstart.md). A single module lets you check configured values and defaults.

## Choose an entry point {#choose}

| Task | Module | JAR |
| --- | --- | --- |
| Handle strings, collections and type conversion | [Basic utilities](../lang/index.md) | `cobble-lang` |
| Read application settings | [Configuration files](../settings/index.md) | `cobble-settings` |
| Scan and load resources | [Loaders](../loader/index.md) | `cobble-loader` |
| Create proxies or enhance an object | [Dynamic proxies](../dynamic/index.md) | `cobble-dynamic` |
| Build models, traverse data and validate inputs | [Schema](../schema/index.md) | `cobble-schema` |

## Browse by feature {#features}

If you know the class name, open the [class index](tool-finder.md). For a hands-on task, try [batching order IDs](../lang/collections/strings-collections.md). To combine modules in an existing project, see [Add dependencies](modules.md).
