---
slug: /category/schema
sidebar_position: 6
sidebar_custom_props:
  artifact: cobble-schema
title: "数据结构"
description: "cobble-schema 用一份结构描述 Java 对象和外部数据。可以从规范生成模型，定位校验错误，裁剪字段并填充默认值。"
keywords: ["Cobble", "Java 17", "cobble-schema", "数据结构", "Schema", "JSON Schema", "OpenAPI", "XSD", "Bean Validation", "Maven", "Gradle"]
---

import GuideTopics from '@site/src/components/GuideTopics';

`cobble-schema` 用同一套模型描述数据结构。模型可以手工声明，也可以从 Java 类型或规范文档导入。遍历器将输入数据与模型声明关联，处理器按需补值、裁剪或校验。要直接运行校验示例，请看[内置校验规则](validation/quickstart.md)。

| 章节 | 解决的问题 |
| --- | --- |
| [结构模型](model/index.md) | 模型如何组织类型、成员和约束？如何查找定义及其位置？ |
| [构建结构](construction/index.md) | 如何用代码、Java 类型、JSON Schema、OpenAPI 或 XSD 构建结构模型？ |
| [数据遍历](traversal/index.md) | 遍历 Map、Java Bean、JSON、XML 和 YAML，跟踪节点的原始值和结构声明。 |
| [数据处理](processing/index.md) | 补值、裁剪和转换字段，输出 Java 对象、集合、JSON、XML 或 YAML。 |
| [数据校验](validation/index.md) | 如何执行校验、定位错误、扩展规则和接入 JSR 380？ |

## 引入依赖 {#dependency}

使用 Java 17。新工程可直接复制[完整示例工程](../getting-started/index.md#project)。本模块在运行时会传递引入 `cobble-lang`，无需重复声明。

### Maven {#maven}

放入 `pom.xml` 的 `<dependencies>` 中。

```xml
<dependency>
    <groupId>net.hasor</groupId>
    <artifactId>cobble-schema</artifactId>
    <version>@project.lastReleaseVer@</version>
</dependency>
```

### Gradle {#gradle}

```groovy
dependencies {
    implementation("net.hasor:cobble-schema:@project.lastReleaseVer@")
}
```

## 可选依赖 {#optional}

### YAML {#yaml}

使用 `YmlTraverser` 读取 YAML 文本时，额外引入 SnakeYAML。使用已包含 YAML 解析器的 `cobble-all` 时可省略。

```xml
<dependency>
    <groupId>org.yaml</groupId>
    <artifactId>snakeyaml</artifactId>
    <version>2.5</version>
</dependency>
```

### Bean Validation 2.0 {#jsr380}

[反射建模](construction/bean.md#return-type)内置 JSR 约束解析器。使用 `javax.validation` 或 `jakarta.validation` 注解时，引入对应的 API 即可。下方依赖供 [JSR 380 对象校验](validation/jsr380.md)使用，包含 `javax.validation` API 和校验器实现。普通结构校验只需 `cobble-schema`。

```xml
<dependency>
    <groupId>javax.validation</groupId>
    <artifactId>validation-api</artifactId>
    <version>2.0.1.Final</version>
</dependency>
<dependency>
    <groupId>org.hibernate.validator</groupId>
    <artifactId>hibernate-validator</artifactId>
    <version>6.2.5.Final</version>
    <exclusions>
        <exclusion>
            <groupId>jakarta.validation</groupId>
            <artifactId>jakarta.validation-api</artifactId>
        </exclusion>
    </exclusions>
</dependency>
<dependency>
    <groupId>org.glassfish</groupId>
    <artifactId>javax.el</artifactId>
    <version>3.0.1-b12</version>
</dependency>
```

## 本章内容 {#topics}

<GuideTopics />
