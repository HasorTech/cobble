---
slug: /category/getting-started
sidebar_position: 1
title: "Getting started"
sidebar_label: "Getting started"
description: "Cobble is a modular toolkit for Java 17. Choose a dependency by task, run a sample in a minimal Maven project or find a guide by class name."
keywords: ["Cobble", "Java 17", "Getting started", "Maven", "Gradle", "pom.xml", "cobble-settings"]
---

import GuideTopics from '@site/src/components/GuideTopics';

Start by reading an application name and port from a configuration file. One dependency and two runs let you check YAML values and defaults. For an existing project, go directly to the Maven and Gradle snippets for your module.

## Choose a module {#modules}

Choose [basic utilities](../lang/index.md) for data processing, [configuration files](../settings/index.md) for application settings, [loaders](../loader/index.md) for resources, [dynamic proxies](../dynamic/index.md) for method interception or [Schema](../schema/index.md) for modeling and validation. You can combine modules.

## Create a Maven sample project {#project}

Use JDK 17 and Maven 3.9. Create `pom.xml` in an empty directory. This project runs the [configuration quick start](../settings/quickstart.md). For another module, replace the dependency inside `dependencies` with the Maven snippet on its landing page.

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>example</groupId>
    <artifactId>cobble-demo</artifactId>
    <version>1.0</version>
    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>
    <dependencies>
        <dependency>
            <groupId>net.hasor</groupId>
            <artifactId>cobble-settings</artifactId>
            <version>@project.lastReleaseVer@</version>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.5.0</version>
            </plugin>
        </plugins>
    </build>
</project>
```

## Run an example {#run}

Put Java files in `src/main/java/` and resources in `src/main/resources/`. Run the sample’s `mvn` command in the directory containing `pom.xml`. Each example stands alone. Check for duplicate resource names and main classes when switching examples.

For an existing Gradle project, use the Gradle dependency on the module page and run the sample’s `main` method in your IDE.

## In this chapter {#topics}

<GuideTopics />
