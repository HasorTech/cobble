---
slug: /category/schema-construction
sidebar_position: 2
omitLead: true
title: "Building structures"
sidebar_label: "Building structures"
description: "Declare a model in code or build one from Java types, JSON Schema, OpenAPI or XSD."
keywords: ["Cobble", "Java 17", "cobble-schema", "Building structures", "Schema", "Structure", "BeanProvider", "SchemaProvider", "JSON Schema", "OpenAPI", "XSD"]
---

To build a [data model](../model/index.md) from scratch, declare members on a `Structure` and set the root of a `Schema`. You can also derive the declarations from existing Java types or schema documents.

```text
Structure                           -- setRootType --> Schema
Class<?> -- BeanProvider.of --> Type -- setRootType --> Schema
JSON Schema / OpenAPI / XSD         -- decode -------> Schema
```

## Modeling options {#usage}

- `Schema` — [Modeling in code](build.md). Declare fields, nested objects and arrays, and share one address structure.
- `BeanProvider` — [Modeling from Java types](bean.md). Derive a model from a Java type or method and retain type arguments and validation constraints.
- `BeanMetadataResolver` — [Metadata resolution](bean.md#annotations). Customize property names, access, descriptions and enum values.
- `JsonSchemaProvider` — [Modeling from JSON Schema](jsonschema.md). Read fields, constraints and references from the root definition and export JSON Schema.
- `OpenApiProvider` — [Modeling from OpenAPI](openapi.md). Select a root component and export one component or a complete document.
- `XsdProvider` — [Modeling from XSD](xsd.md). Map child elements and XML attributes from a global element and export XSD.
