---
slug: /category/resource-loaders
sidebar_position: 1
title: "Resource loaders"
sidebar_label: "Resource loaders"
description: "Choose a loader for a classpath, directory or JAR. Configure path prefixes, lookup order and resource visibility."
keywords: ["Cobble", "Java", "Resource loaders", "ResourceLoader", "MultiResourceLoader", "ExportResourceLoader", "ImportResourceLoader", "ClassPathResourceLoader", "ResourcesUtils", "PathResourceLoader", "JarResourceLoader", "PrefixResourceLoader"]
omitLead: true
---

Resource loaders give classpath entries, directories and JARs a common lookup interface. A logical path identifies the resource. Loaders control its source, lookup order and visibility.

## Classes and usage {#usage}

- `ClassPathResourceLoader`, `ResourcesUtils` — Locate and open resources bundled with the application. [Classpath resources](classpath.md#locate) · [Choose a source](classpath.md#choose-source)
- `PathResourceLoader` — Resolve relative paths against an external directory. [Relative paths](external.md#directory-root)
- `JarResourceLoader` — Access entries in a separate JAR by path or suffix. [Read entries](resource-loading.md#read-entry) · [Scan by suffix](resource-loading.md#scan-jar) · [Nested views](resource-loading.md#archive-layout)
- `PrefixResourceLoader` — Apply a common directory prefix to lookups. [Prefix loader](prefix.md)
- `MultiResourceLoader` — Combine sources and resolve duplicate names in priority order. [Lookup order](resource-composition.md#lookup-order) · [Combined scans](resource-composition.md#prefixed-sources)
- `ExportResourceLoader`, `ImportResourceLoader` — Control which resources plugins expose and import. [Resource visibility](visibility.md#resource-visibility) · [SPI imports](visibility.md#service-imports)
