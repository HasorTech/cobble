---
slug: /category/loaders
sidebar_position: 4
sidebar_custom_props:
  artifact: cobble-loader
title: "Loaders"
sidebar_label: "Loaders"
description: "Use cobble-loader to read classpath, directory and JAR resources, scan files, discover plugin implementations and isolate classes with identical names."
keywords: ["Cobble", "Java 17", "Loaders", "Maven", "Gradle", "cobble-loader", "JarResourceLoader", "CobbleClassLoader"]
---

import GuideTopics from '@site/src/components/GuideTopics';

For a known path, choose a [classpath](resource-loaders/classpath.md), [directory](resource-loaders/external.md) or [JAR loader](resource-loaders/resource-loading.md). For a name pattern, [scan resources](scan-match.md). In a plugin system, control [resource visibility](resource-loaders/visibility.md) separately from [class identity](class-isolation.md).

## Add the dependency {#dependency}

Use Java 17. For a new project, copy the [complete sample project](../getting-started/index.md#project). This module includes `cobble-lang` transitively.

### Maven {#maven}

Add this entry inside `<dependencies>` in `pom.xml`.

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

## Development examples {#development}

The [service import](resource-loaders/visibility.md#service-imports) and [archive URL](resource-loaders/resource-loading.md#archive-urls) examples require a development build. For examples marked as such, run this command from the root of the Cobble checkout.

```bash
./gradlew :cobble-lang:publishToMavenLocal :cobble-loader:publishToMavenLocal
```

After installation, set this module’s version to `@project.developmentVer@`. For Gradle, also enable `mavenLocal()` in `repositories`.

## In this chapter {#topics}

<GuideTopics />
