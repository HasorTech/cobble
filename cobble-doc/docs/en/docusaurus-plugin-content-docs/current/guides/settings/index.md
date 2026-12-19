---
slug: /category/settings
sidebar_position: 3
sidebar_custom_props:
  artifact: cobble-settings
title: "Configuration files"
sidebar_label: "Configuration files"
description: "Use cobble-settings to read YAML, Properties and XML with one API, supply defaults, separate namespaces and refresh settings at runtime."
keywords: ["Cobble", "Java 17", "Configuration files", "Maven", "Gradle", "cobble-settings", "DefaultSettings", "YAML", "Properties", "XML"]
---

import GuideTopics from '@site/src/components/GuideTopics';

Start with [app.yaml](quickstart.md) and check the default when the port is missing. For external files, strings or streams, see [file loading](settings-sources.md). If a deployed value is unexpected, check [merge order](environment/configuration.md) and [when settings refresh](updates/setting-refresh.md).

## Add the dependency {#dependency}

Use Java 17. For a new project, copy the [complete sample project](../getting-started/index.md#project). This module includes `cobble-lang` transitively.

### Maven {#maven}

Add this entry inside `<dependencies>` in `pom.xml`.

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

## In this chapter {#topics}

<GuideTopics />
