---
slug: /category/loaders
sidebar_position: 4
sidebar_custom_props:
  artifact: cobble-loader
title: "加载器"
sidebar_label: "加载器"
description: "cobble-loader 从类路径、外部目录和独立 JAR 读取资源，支持按条件扫描文件、发现插件实现和隔离同名类。"
keywords: ["Cobble", "Java 17", "加载器", "Maven", "Gradle", "cobble-loader", "JarResourceLoader", "CobbleClassLoader"]
---

import GuideTopics from '@site/src/components/GuideTopics';

知道相对路径时，按文件位置选择[类路径加载器](resource-loaders/classpath.md)、[目录加载器](resource-loaders/external.md)或 [JAR 加载器](resource-loaders/resource-loading.md)。只知道文件名规律时，使用[资源扫描](scan-match.md)。开发插件时，用[隔离加载器](resource-loaders/visibility.md)控制文件可见性，用[类隔离](class-isolation.md)处理同名类型。

## 引入依赖 {#dependency}

使用 Java 17。新工程可直接复制[完整示例工程](../getting-started/index.md#project)。本模块会传递引入 `cobble-lang`，无需重复声明。

### Maven {#maven}

放入 `pom.xml` 的 `<dependencies>` 中。

```xml
<dependency>
    <groupId>net.hasor</groupId>
    <artifactId>cobble-loader</artifactId>
    <version>@project.lastReleaseVer@</version>
</dependency>
```

### Gradle {#gradle}

```groovy
dependencies {
    implementation("net.hasor:cobble-loader:@project.lastReleaseVer@")
}
```

## 开发版示例 {#development}

[服务导入](resource-loaders/visibility.md#service-imports)和[归档条目地址](resource-loaders/resource-loading.md#archive-urls)示例需要开发版。仅在运行标明开发版的示例时，从 Cobble 源码根目录执行以下命令。

```bash
./gradlew :cobble-lang:publishToMavenLocal :cobble-loader:publishToMavenLocal
```

安装到 Maven 本地仓库后，将本模块的版本改为 `@project.developmentVer@`。Gradle 工程还需要在 `repositories` 中启用 `mavenLocal()`。

## 本章内容 {#topics}

<GuideTopics />
