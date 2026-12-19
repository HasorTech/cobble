---
slug: /category/environment
sidebar_position: 6
title: "Environment settings"
sidebar_label: "Environment settings"
description: "Read deployment values from the environment and check which value wins when several configuration sources are merged."
keywords: ["Cobble", "Java", "Environment settings", "DefaultSettings", "addEnv", "evalSetting", "server.port"]
omitLead: true
---

Environment settings let deployments share a common configuration. Templates substitute individual values, while separate files supply groups of overrides in load order.

## Classes and usage {#usage}

- `DefaultSettings` — Supply variables with addEnv and resolve templates and defaults with evalSetting. [Environment variables](setting-env.md) · [Variable precedence](setting-env.md#precedence)
- `DefaultSettings` — Merge sources in order and inspect the selected value and all contributing values. [Load order](configuration.md#order) · [Merge settings](configuration.md#merge)
