---
slug: /guides/overview
sidebar_position: 1
title: "工具库概览"
description: "按 Java 项目的需求选择 Cobble 模块，处理字符串与集合、生成动态代理、扫描资源、读取配置或校验数据。"
keywords: ["Cobble", "Java 17", "快速入门", "认识 Cobble", "Java", "Maven", "cobble-lang", "cobble-dynamic", "cobble-loader", "cobble-settings", "cobble-schema", "模块选择"]
---

Cobble 是一套可按需引入的 Java 工具库，提供通用工具、动态代理、资源扫描与加载、配置读取、数据建模和校验等能力。各模块可独立使用，适合在 Java 应用和框架中复用。

第一次使用时，可以从[读取配置文件](../settings/quickstart.md)开始。只需引入一个模块，即可验证配置项和默认值。

## 选择入口 {#choose}

| 需求 | 模块 | JAR |
| --- | --- | --- |
| 处理字符串、集合与类型转换 | [基础工具](../lang/index.md) | `cobble-lang` |
| 用统一接口读取配置 | [配置文件](../settings/index.md) | `cobble-settings` |
| 扫描和加载项目资源 | [加载器](../loader/index.md) | `cobble-loader` |
| 生成动态代理或增强已有对象 | [动态代理](../dynamic/index.md) | `cobble-dynamic` |
| 构建结构模型、遍历数据、校验输入 | [数据结构](../schema/index.md) | `cobble-schema` |

## 按功能浏览 {#features}

知道类名时，打开[类名索引](tool-finder.md)。想先体验一个完整任务时，可以试试[拆分与分批](../lang/collections/strings-collections.md)。在已有工程中组合多个模块时，参见[引入依赖](modules.md)。
