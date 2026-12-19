---
slug: /category/utilities
sidebar_position: 2
sidebar_custom_props:
  artifact: cobble-lang
title: "基础工具"
sidebar_label: "基础工具"
description: "cobble-lang 提供 Java 常用数据处理、文件读写、并发和国际化工具。只需要这些能力时，项目可以单独引入这个模块。"
keywords: ["Cobble", "Java 17", "基础工具", "Maven", "Gradle", "cobble-lang", "StringUtils", "CollectionUtils", "I18nUtils"]
---

import GuideTopics from '@site/src/components/GuideTopics';

处理请求参数时，先看[字符串拆分](strings/split.md)和[类型转换](conversion/type-conversion.md)。处理一批订单时，可以把清理输入和[列表分批](collections/strings-collections.md)放在一起。读大文件时从[逐行读取](streams/line-iterator.md)开始，避免一次装入全部内容。

已知类名时，从[查找索引](../getting-started/tool-finder.md)进入对应专题。方法参考按用途合并重载，列出参数名和返回类型。接口仅在正式版或开发版提供时，签名旁会标明适用范围。

## 引入依赖 {#dependency}

使用 Java 17。新工程可直接复制[完整示例工程](../getting-started/index.md#project)。

### Maven {#maven}

放入 `pom.xml` 的 `<dependencies>` 中。

```xml
<dependency>
    <groupId>net.hasor</groupId>
    <artifactId>cobble-lang</artifactId>
    <version>@project.lastReleaseVer@</version>
</dependency>
```

### Gradle {#gradle}

```groovy
dependencies {
    implementation("net.hasor:cobble-lang:@project.lastReleaseVer@")
}
```

## 开发版示例 {#development}

XML 读写、equalsAnyIgnoreCase 和部分 EventBus 示例需要开发版。仅在运行标明开发版的示例时，从 Cobble 源码根目录执行以下命令。

```bash
./gradlew :cobble-lang:publishToMavenLocal
```

安装到 Maven 本地仓库后，将本模块的版本改为 `@project.developmentVer@`。Gradle 工程还需要在 `repositories` 中启用 `mavenLocal()`。

## 日志示例的可选依赖 {#logging}

仅[日志适配器示例](runtime/logs.md#log-adapters)需要同时演示 SLF4J 和 Log4j 2。请在独立示例工程里加入以下依赖，避免与应用已有的日志绑定冲突。

```xml
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-api</artifactId>
    <version>1.7.36</version>
</dependency>
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-jdk14</artifactId>
    <version>1.7.36</version>
</dependency>
<dependency>
    <groupId>org.apache.logging.log4j</groupId>
    <artifactId>log4j-api</artifactId>
    <version>2.25.2</version>
</dependency>
<dependency>
    <groupId>org.apache.logging.log4j</groupId>
    <artifactId>log4j-core</artifactId>
    <version>2.25.2</version>
</dependency>
```

```groovy
dependencies {
    implementation("org.slf4j:slf4j-api:1.7.36")
    implementation("org.slf4j:slf4j-jdk14:1.7.36")
    implementation("org.apache.logging.log4j:log4j-api:2.25.2")
    implementation("org.apache.logging.log4j:log4j-core:2.25.2")
}
```

## 本章内容 {#topics}

<GuideTopics />
