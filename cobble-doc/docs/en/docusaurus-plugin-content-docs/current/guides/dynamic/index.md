---
slug: /category/proxies
sidebar_position: 5
sidebar_custom_props:
  artifact: cobble-dynamic
title: "Dynamic proxies"
sidebar_label: "Dynamic proxies"
description: "Use cobble-dynamic to implement interfaces, wrap objects and reuse proxy factories. Intercept selected calls or add behavior and properties to a generated type."
keywords: ["Cobble", "Java 17", "Dynamic proxies", "Maven", "Gradle", "cobble-dynamic", "Proxy", "ProxyFactory", "MethodInterceptor"]
---

import GuideTopics from '@site/src/components/GuideTopics';

Start with a [dynamic proxy](proxy-class.md) for an interface or base class. Use an [object proxy](dynamic-proxy.md) to preserve an initialized target’s state or a [proxy factory](proxy-factory.md) for multiple targets. Then use [method interception](method-interception.md) to select calls for the chain.

## Add the dependency {#dependency}

Use Java 17. For a new project, copy the [complete sample project](../getting-started/index.md#project). This module includes `cobble-lang` transitively.

### Maven {#maven}

Add this entry inside `<dependencies>` in `pom.xml`.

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

## Development examples {#development}

The [property change example](extensions/property-change.md) requires a development build. For examples marked as such, run this command from the root of the Cobble checkout.

```bash
./gradlew :cobble-lang:publishToMavenLocal :cobble-dynamic:publishToMavenLocal
```

After installation, set this module’s version to `@project.developmentVer@`. For Gradle, also enable `mavenLocal()` in `repositories`.

## In this chapter {#topics}

<GuideTopics />
