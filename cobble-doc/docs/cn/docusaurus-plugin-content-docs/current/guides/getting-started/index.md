---
slug: /category/getting-started
sidebar_position: 1
title: "快速入门"
description: "Cobble 是面向 Java 17 的模块化工具库。按任务选择依赖，在一个最小 Maven 工程中运行示例，或从类名直接定位用法。"
keywords: ["Cobble", "Java 17", "快速入门", "Maven", "Gradle", "pom.xml", "cobble-settings"]
---

import GuideTopics from '@site/src/components/GuideTopics';

第一次使用时，可以先从配置文件中读取应用名和端口。这个示例只需要一个依赖，运行两次就能验证 YAML 取值和默认值。已有项目可以直接查看各模块的 Maven 和 Gradle 写法。

## 先选模块 {#modules}

处理数据用[基础工具](../lang/index.md)，读取配置用[配置文件](../settings/index.md)，查找资源用[加载器](../loader/index.md)，增强方法用[动态代理](../dynamic/index.md)，建模和校验用[数据结构](../schema/index.md)。多个模块可以一起使用。

## 创建 Maven 示例工程 {#project}

准备 JDK 17 和 Maven 3.9。在空目录中创建 `pom.xml`。下面的完整工程可直接运行[读取配置文件](../settings/quickstart.md)。运行其他模块的示例时，将 `dependencies` 中的依赖替换为该模块首页提供的 Maven 片段。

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

## 运行示例 {#run}

将 Java 文件放在 `src/main/java/`，资源文件放在 `src/main/resources/`，在 `pom.xml` 所在目录执行示例给出的 `mvn` 命令。各示例可独立运行，切换示例时注意同名资源文件和主类。

已有 Gradle 工程时，使用各模块首页的 Gradle 依赖，在 IDE 中运行示例的 `main` 方法。

## 本章内容 {#topics}

<GuideTopics />
