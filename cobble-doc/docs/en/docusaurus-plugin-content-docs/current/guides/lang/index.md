---
slug: /category/utilities
sidebar_position: 2
sidebar_custom_props:
  artifact: cobble-lang
title: "Basic utilities"
sidebar_label: "Basic utilities"
description: "Use cobble-lang on its own for everyday Java tasks such as data conversion, file access, concurrency and internationalization."
keywords: ["Cobble", "Java 17", "Basic utilities", "Maven", "Gradle", "cobble-lang", "StringUtils", "CollectionUtils", "I18nUtils"]
---

import GuideTopics from '@site/src/components/GuideTopics';

For request parameters, start with [splitting strings](strings/split.md) and [converting values](conversion/type-conversion.md). For batches of orders, combine cleanup with [list partitioning](collections/strings-collections.md). For large files, [iterate over lines](streams/line-iterator.md) to avoid reading everything at once.

Start from the [class index](../getting-started/tool-finder.md) if you know the class name. Method references group related overloads and show parameter names and return types. A label marks signatures available only in the release or development build.

## Add the dependency {#dependency}

Use Java 17. For a new project, copy the [complete sample project](../getting-started/index.md#project).

### Maven {#maven}

Add this entry inside `<dependencies>` in `pom.xml`.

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

## Development examples {#development}

The XML, equalsAnyIgnoreCase and selected EventBus examples require a development build. For examples marked as such, run this command from the root of the Cobble checkout.

```bash
./gradlew :cobble-lang:publishToMavenLocal
```

After installation, set this module’s version to `@project.developmentVer@`. For Gradle, also enable `mavenLocal()` in `repositories`.

## Optional logging dependencies {#logging}

Only the [adapter comparison](runtime/logs.md#log-adapters) uses SLF4J and Log4j 2 together. Add these dependencies to a separate demo project to avoid conflicts with application bindings.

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

## In this chapter {#topics}

<GuideTopics />
