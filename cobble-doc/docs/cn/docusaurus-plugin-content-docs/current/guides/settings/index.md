---
slug: /category/settings
sidebar_position: 3
sidebar_custom_props:
  artifact: cobble-settings
title: "配置文件"
sidebar_label: "配置文件"
description: "cobble-settings 用同一套 API 读取 YAML、Properties 和 XML 配置，支持默认值、命名空间、环境覆盖和运行时刷新。"
keywords: ["Cobble", "Java 17", "配置文件", "Maven", "Gradle", "cobble-settings", "DefaultSettings", "YAML", "Properties", "XML"]
---

import GuideTopics from '@site/src/components/GuideTopics';

从[读取 app.yaml](quickstart.md)开始，先验证端口缺失时的默认值。配置放在外部目录、字符串或输入流中时，查看[文件加载](settings-sources.md)。如果线上值与预期不同，先查[配置合并顺序](environment/configuration.md)，再看[刷新时机](updates/setting-refresh.md)。

## 引入依赖 {#dependency}

使用 Java 17。新工程可直接复制[完整示例工程](../getting-started/index.md#project)。本模块会传递引入 `cobble-lang`，无需重复声明。

### Maven {#maven}

放入 `pom.xml` 的 `<dependencies>` 中。

```xml
<dependency>
    <groupId>net.hasor</groupId>
    <artifactId>cobble-settings</artifactId>
    <version>@project.lastReleaseVer@</version>
</dependency>
```

### Gradle {#gradle}

```groovy
dependencies {
    implementation("net.hasor:cobble-settings:@project.lastReleaseVer@")
}
```

## 本章内容 {#topics}

<GuideTopics />
