---
slug: /category/schema
sidebar_position: 6
sidebar_custom_props:
  artifact: cobble-schema
title: "Schema"
description: "Use cobble-schema to share a model across Java objects and external data. Import schemas, locate validation errors, remove fields and apply defaults."
keywords: ["Cobble", "Java 17", "cobble-schema", "Schema", "JSON Schema", "OpenAPI", "XSD", "Bean Validation", "Maven", "Gradle"]
---

import GuideTopics from '@site/src/components/GuideTopics';

`cobble-schema` provides one model for describing data structures. Declare a model directly or import it from Java types or schema documents. Traversers pair input values with declarations. Processors apply defaults, prune fields or validate data. For a runnable validation example, see [Validate JSON](validation/quickstart.md).

| Section | What you can do |
| --- | --- |
| [Data model](model/index.md) | Explore types, members and constraints and locate declarations in the model. |
| [Building structures](construction/index.md) | Build a model in code or derive it from Java types, JSON Schema, OpenAPI or XSD. |
| [Data traversal](traversal/index.md) | Visit maps, Java beans, JSON, XML and YAML and track each node’s source and declaration. |
| [Data processing](processing/index.md) | Fill defaults, prune and transform fields, then produce Java objects, collections, JSON, XML or YAML. |
| [Data validation](validation/index.md) | Locate errors, extend rules and integrate JSR 380. |

## Add the dependency {#dependency}

Use Java 17. For a new project, copy the [complete sample project](../getting-started/index.md#project). The module includes `cobble-lang` at runtime.

### Maven {#maven}

Add this entry inside `<dependencies>` in `pom.xml`.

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

## Optional dependencies {#optional}

### YAML {#yaml}

Add SnakeYAML to parse YAML text with `YmlTraverser`. You can omit it when using `cobble-all`, which bundles a YAML parser.

```xml
<dependency>
    <groupId>org.yaml</groupId>
    <artifactId>snakeyaml</artifactId>
    <version>2.5</version>
</dependency>
```

### Bean Validation 2.0 {#jsr380}

[Bean modeling](construction/bean.md#return-type) includes a JSR constraint resolver. Reading annotations requires only the corresponding `javax.validation` or `jakarta.validation` API. The dependencies below include both the `javax.validation` API and a validator for [JSR 380 object validation](validation/jsr380.md). Ordinary schema validation requires only `cobble-schema`.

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

## In this chapter {#topics}

<GuideTopics />
