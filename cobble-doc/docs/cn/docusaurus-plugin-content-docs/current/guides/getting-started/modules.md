---
slug: /guides/modules
sidebar_position: 2
title: "引入依赖"
description: "在 Java 17 工程中按功能选择 Cobble 依赖，查看 Maven 坐标、Gradle 写法以及配置读取、资源扫描、动态代理和数据校验的最小依赖。"
keywords: ["Cobble", "Java 17", "快速入门", "引入依赖", "Maven", "Gradle", "cobble-lang", "cobble-loader", "cobble-settings", "cobble-dynamic", "cobble-schema"]
---

每个模块可以单独引入。按下面的任务选择模块，点击模块链接查看 Maven 和 Gradle 写法。新项目可以从[完整 Maven 工程](index.md#project)开始。

## cobble-lang {#cobble-lang}

只用字符串、集合、反射或 IO 工具时，单独引入这个模块。查看[基础工具的依赖配置](../lang/index.md#dependency)。

## cobble-settings {#cobble-settings}

读取配置项、设置默认值或按环境覆盖配置时使用。查看[配置文件的依赖配置](../settings/index.md#dependency)。

## cobble-loader {#cobble-loader}

需要按路径查找资源、扫描 JAR 或隔离插件类时使用。查看[加载器的依赖配置](../loader/index.md#dependency)。

## cobble-dynamic {#cobble-dynamic}

需要创建代理对象、拦截方法或给生成的类型添加属性时使用。查看[动态代理的依赖配置](../dynamic/index.md#dependency)。

## cobble-schema {#cobble-schema}

需要在 Java Bean 和 JSON 输入之间共享结构、读取规范文档或清理数据时，查看[数据结构的依赖配置](../schema/index.md#dependency)。

## 多个模块一起使用 {#related}

配置文件、加载器和动态代理都会传递引入 `cobble-lang`。例如，同时读取 YAML 并拦截业务方法时，只需声明 `cobble-settings` 和 `cobble-dynamic`。数据结构模块在运行时引入 `cobble-lang`。在同一工程中统一使用相同版本。
