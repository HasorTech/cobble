---
slug: /category/environment
sidebar_position: 6
title: "环境配置"
sidebar_label: "环境配置"
description: "以主机名和服务端口为例，介绍 DefaultSettings 如何解析环境变量和合并多个配置来源，以及加载顺序如何影响单值和数组的查询结果。"
keywords: ["Cobble", "Java", "环境配置", "DefaultSettings", "addEnv", "evalSetting", "server.port"]
omitLead: true
---

环境配置让不同部署环境共用一套应用配置。少量变化可以通过变量填入模板，整组差异可以放入单独的配置文件，按加载顺序决定同名键的取值。

## 工具类和用法 {#usage}

- `DefaultSettings` — 用 addEnv 提供变量，用 evalSetting 展开模板并应用默认值。[环境变量](setting-env.md) · [变量优先级](setting-env.md#precedence)
- `DefaultSettings` — 按加载顺序合并多个来源，检查同名键的最终值和历史值。[加载顺序](configuration.md#order) · [配置合并](configuration.md#merge)
