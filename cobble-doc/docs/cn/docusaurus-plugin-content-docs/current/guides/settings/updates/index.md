---
slug: /category/updates
sidebar_position: 7
title: "运行时更新"
sidebar_label: "运行时更新"
description: "解释 DefaultSettings 修改、刷新和重新加载的生效范围，说明如何追加或移除角色，以及为什么调用 refresh 后仍然读到旧文件的值。"
keywords: ["Cobble", "Java", "运行时更新", "DefaultSettings", "setSetting", "refresh", "evalSetting"]
omitLead: true
---

运行时更新用于调整应用已经加载的配置。DefaultSettings 支持直接修改内存中的值，也能展开变量占位符。外部文件发生变化时，需要重新读取文件才能取得新内容。

## 工具类和用法 {#usage}

- `DefaultSettings` — 在内存中追加、替换或删除配置项。[配置修改](setting-updates.md) · [修改范围](setting-updates.md#persistence)
- `DefaultSettings` — 用 refresh 展开占位符，外部文件修改后重新加载配置。[文件重载](setting-refresh.md#reload)
