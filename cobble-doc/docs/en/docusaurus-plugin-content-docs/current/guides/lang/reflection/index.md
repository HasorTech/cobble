---
slug: /category/reflection
sidebar_position: 8
title: "Reflection"
sidebar_label: "Reflection"
description: "Inspect class hierarchies, generic types and annotations before accessing fields or invoking methods through reflection."
keywords: ["Cobble", "Java", "Reflection", "Class", "JavaBean", "Annotation", "ClassUtils", "ResolvableType", "Annotations", "ConstructorUtils", "FieldUtils", "MethodUtils"]
omitLead: true
---

Cobble’s reflection utilities inspect Java types and access objects at runtime. Frameworks and plugins can examine inheritance, generics and annotations before selecting a member.

## Classes and usage {#usage}

- `ClassUtils` — Resolve class names, inspect type hierarchies and test assignability. [Inspect inheritance](class-inspection.md) · [Inspect a class name](class-inspection.md#names)
- `ClassUtils` — Test assignability and map primitives to wrappers. [Assignability and boxing](type-match.md)
- `ByteCodeTools` — Build and parse JVM type and method descriptors. [JVM type descriptors](bytecode.md)
- `ResolvableType` — Resolve generic arguments from supertypes, fields and methods. [Resolve generic types](generics.md)
- `Annotations` — Inspect annotations and their values on types and members. [Read annotations](annotations.md)
- `ConstructorUtils` — Find and invoke constructors by parameter type. [Invoke a constructor](members.md)
- `FieldUtils` — Read and write instance and static fields. [Access fields](fields.md)
- `MethodUtils` — Match overloads and invoke instance or static methods. [Invoke overloaded methods](methods.md)
