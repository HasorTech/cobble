---
slug: /category/runtime
sidebar_position: 17
title: "Runtime"
sidebar_label: "Runtime"
description: "Inspect the Java runtime, register shutdown tasks and find examples for logging, exception handling and function adapters."
keywords: ["Cobble", "Java", "Runtime", "LoggerFactory", "EFunction", "JVM", "SystemUtils", "ExceptionUtils", "EConsumer", "ESupplier"]
omitLead: true
---

Runtime utilities read JVM properties, initialize logging and register cleanup tasks. They also expose underlying failures and carry checked exceptions across functional interfaces.

## Classes and usage {#usage}

- `SystemUtils` — Inspect the JVM and operating system, read properties and manage shutdown hooks. [Read system properties](system.md) · [Register shutdown hooks](shutdown.md)
- `LoggerFactory` — Select a logging backend and obtain a logger. [Select a logger](logs.md)
- `ExceptionUtils` — Trace exception chains and extract messages and stack frames. [Inspect exception causes](exceptions.md)
- `ExceptionUtils` — Locate causes by exact class or assignable type. [Locate a cause in a chain](error-chain.md)
- `EFunction`, `EConsumer`, `ESupplier` — Carry checked exceptions across functions, consumers and suppliers. [Propagate callback exceptions](functions.md)
