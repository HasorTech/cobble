---
slug: /category/schema-model
sidebar_position: 1
omitLead: true
title: "Data model"
sidebar_label: "Data model"
description: "Explore types, members, constraints and extension attributes in a Schema. Use Searchable to find definitions and their positions in the model."
keywords: ["Cobble", "Java 17", "cobble-schema", "Data model", "Schema", "Structure", "Type", "Member", "Constraint", "AttributeBag", "Searchable", "FindResult"]
---

A `Schema` holds types, structures and global functions. The catalog can designate one root type. A `Type` describes a value, a `Structure` declares the members of an object, and a `StructureType` exposes that structure as a type.

Several members can share a type. The shared type and each field keep their own constraints and extension attributes.

## Model components {#usage}

- `Schema` — [Model structure](model.md). Follow the links between the catalog, root type, object members and shared definitions.
- `Type` — [Type system](types.md). Select a type for the value being described, including scalar, container and function types.
- `Constraint` — [Constraints](constraints.md). Choose where rules belong, map a composite unique constraint and define a foreign key subclass.
- `AttributeBag` — [Attribute bag](attributes.md). Find out which model objects own an attribute bag and how to read and write their attributes.

## Locating declarations {#lookup}

Both `Schema` and `Structure` support lookup. Each path is relative to the starting point of the query. When several members share a definition, you can retrieve a path for each occurrence.

- `Searchable` — [Definition lookup](lookup.md). Find declarations by name, predicate or instance and read each matching position.
