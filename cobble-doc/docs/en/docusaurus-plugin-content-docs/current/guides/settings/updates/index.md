---
slug: /category/updates
sidebar_position: 7
title: "Runtime updates"
sidebar_label: "Runtime updates"
description: "Compare editing a setting with refreshing its source and check how a running application reads updated values."
keywords: ["Cobble", "Java", "Runtime updates", "DefaultSettings", "setSetting", "refresh", "evalSetting"]
omitLead: true
---

Runtime updates change settings already held by the application. DefaultSettings supports in-memory edits and placeholder expansion. Changes to external files require a fresh read.

## Classes and usage {#usage}

- `DefaultSettings` — Append, replace or remove settings in memory. [Modifying settings](setting-updates.md) · [Persistence](setting-updates.md#persistence)
- `DefaultSettings` — Expand placeholders with refresh and reload sources after file changes. [File reloads](setting-refresh.md#reload)
