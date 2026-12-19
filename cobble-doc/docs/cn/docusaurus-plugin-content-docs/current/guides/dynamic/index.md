---
slug: /category/proxies
sidebar_position: 5
sidebar_custom_props:
  artifact: cobble-dynamic
title: "动态代理"
sidebar_label: "动态代理"
description: "cobble-dynamic 可以为接口提供实现、包装已有对象或批量创建代理。通过方法拦截和类型扩展，为业务对象添加行为或属性。"
keywords: ["Cobble", "Java 17", "动态代理", "Maven", "Gradle", "cobble-dynamic", "Proxy", "ProxyFactory", "MethodInterceptor"]
---

import GuideTopics from '@site/src/components/GuideTopics';

只有接口或父类时，从[动态代理](proxy-class.md)开始。已有初始化好的实例时，用[对象代理](dynamic-proxy.md)保留其状态。多个实例共用一套规则时，用[代理工厂](proxy-factory.md)。创建完成后，再用[方法拦截](method-interception.md)控制哪些调用进入拦截器链。

## 引入依赖 {#dependency}

使用 Java 17。新工程可直接复制[完整示例工程](../getting-started/index.md#project)。本模块会传递引入 `cobble-lang`，无需重复声明。

### Maven {#maven}

放入 `pom.xml` 的 `<dependencies>` 中。

```xml
<dependency>
    <groupId>net.hasor</groupId>
    <artifactId>cobble-dynamic</artifactId>
    <version>@project.lastReleaseVer@</version>
</dependency>
```

### Gradle {#gradle}

```groovy
dependencies {
    implementation("net.hasor:cobble-dynamic:@project.lastReleaseVer@")
}
```

## 开发版示例 {#development}

[监听属性变更](extensions/property-change.md)示例需要开发版。仅在运行标明开发版的示例时，从 Cobble 源码根目录执行以下命令。

```bash
./gradlew :cobble-lang:publishToMavenLocal :cobble-dynamic:publishToMavenLocal
```

安装到 Maven 本地仓库后，将本模块的版本改为 `@project.developmentVer@`。Gradle 工程还需要在 `repositories` 中启用 `mavenLocal()`。

## 本章内容 {#topics}

<GuideTopics />
