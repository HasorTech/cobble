---
slug: /guides/modules
sidebar_position: 2
title: "Add dependencies · Java toolkit"
sidebar_label: "Add dependencies"
description: "Choose Cobble dependencies for a Java 17 project. Find the Maven and Gradle coordinates for utilities, settings, resource scanning, dynamic proxies and data validation."
keywords: ["Cobble", "Java 17", "Getting started", "Add dependencies", "Maven", "Gradle", "cobble-lang", "cobble-loader", "cobble-settings", "cobble-dynamic", "cobble-schema"]
---

Choose modules by task. Each link opens the corresponding Maven and Gradle snippets. Start a new project with the [complete Maven project](index.md#project).

## cobble-lang {#cobble-lang}

Choose this module alone for strings, collections, reflection or I/O. See the [Maven and Gradle setup for Basic utilities](../lang/index.md#dependency).

## cobble-settings {#cobble-settings}

Use this module to read values, provide defaults or override settings by environment. See the [Maven and Gradle setup for Configuration files](../settings/index.md#dependency).

## cobble-loader {#cobble-loader}

Use this module for resource lookup, JAR scanning and plugin isolation. See the [Maven and Gradle setup for Loaders](../loader/index.md#dependency).

## cobble-dynamic {#cobble-dynamic}

Use this module to create proxies, intercept calls and add properties to generated types. See the [Maven and Gradle setup for Dynamic proxies](../dynamic/index.md#dependency).

## cobble-schema {#cobble-schema}

To share a model between Java beans and JSON inputs, read schema documents or clean data, see the [Schema dependency setup](../schema/index.md#dependency).

## Combining modules {#related}

Settings, loaders and dynamic proxies all include `cobble-lang` transitively. For example, to read YAML and intercept service methods, declare `cobble-settings` and `cobble-dynamic`. Schema includes `cobble-lang` at runtime. Keep module versions aligned.
