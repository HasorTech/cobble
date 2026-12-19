---
slug: /category/resource-loaders
sidebar_position: 1
title: "资源加载器"
sidebar_label: "资源加载器"
description: "按资源位置选择类路径、目录或 JAR 加载器，再用前缀、组合或隔离加载器控制路径、优先级和可见性。"
keywords: ["Cobble", "Java", "资源加载器", "ResourceLoader", "MultiResourceLoader", "ExportResourceLoader", "ImportResourceLoader", "ClassPathResourceLoader", "ResourcesUtils", "PathResourceLoader", "JarResourceLoader", "PrefixResourceLoader"]
omitLead: true
---

资源加载器为类路径、外部目录和 JAR 包提供统一的资源访问方式。应用按逻辑路径查找文件，加载器决定从哪里读、同名文件优先用哪份，以及哪些资源可以对外提供。

## 工具类和用法 {#usage}

- `ClassPathResourceLoader`、`ResourcesUtils` — 定位并打开随应用发布的资源。[类路径资源](classpath.md#locate) · [选择资源来源](classpath.md#choose-source)
- `PathResourceLoader` — 在外部目录下解析相对路径。[相对路径](external.md#directory-root)
- `JarResourceLoader` — 按路径或后缀查找独立 JAR 中的条目。[读取条目](resource-loading.md#read-entry) · [按后缀扫描](resource-loading.md#scan-jar) · [嵌套视图](resource-loading.md#archive-layout)
- `PrefixResourceLoader` — 为资源请求统一补上目录前缀。[前缀加载器](prefix.md)
- `MultiResourceLoader` — 组合多个来源，按优先级查找同名文件。[查找顺序](resource-composition.md#lookup-order) · [组合扫描](resource-composition.md#prefixed-sources)
- `ExportResourceLoader`、`ImportResourceLoader` — 控制插件导出和导入的资源范围。[资源可见性](visibility.md#resource-visibility) · [SPI 服务导入](visibility.md#service-imports)
