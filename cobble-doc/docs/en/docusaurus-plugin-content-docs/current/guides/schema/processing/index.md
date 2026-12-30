---
slug: /category/schema-processing
sidebar_position: 4
omitLead: true
title: "Data processing"
description: "Fill defaults, prune fields and transform values. Map the result to Java objects or write JSON, XML and YAML."
keywords: ["Cobble", "Java 17", "cobble-schema", "Data processing", "DefaultProcessor", "PruneProcessor", "VisitResult", "Transformer", "DataTree", "DataTarget"]
---

`visit()` processes the input without changing it. `result.output()` returns a read-only tree. Use `tree.to(target)` to produce different results from the same data.

## Usage {#usage}

- `DefaultProcessor` — [Apply defaults](defaults.md). Fill missing fields and preserve explicit `null` values.
- `PruneProcessor` — [Prune fields](prune.md). Remove fields the model does not declare.
- `VisitResult` — [Combine processors](clean.md). Apply defaults, prune fields and validate the result in one traversal.
- `Transformer` — [Custom transforms](transform.md). Use field attributes to select values to change, such as names to trim.
- `JavaTarget` — [Map to a Java Bean](/docs/guides/schema-bean-output/). Bind fields by name or alias.
- `JavaTarget` — [Output collections and arrays](/docs/guides/schema-collection-output/). Build nested lists, maps and arrays.
- `DataMappingException` — [Mapping errors](/docs/guides/schema-mapping-errors/). Locate a field that failed to convert.
- `JsonTarget` — [Write JSON, XML and YAML](/docs/guides/schema-text-output/). Write the same data in three formats.
- `DataTarget` — [Custom output](/docs/guides/schema-output/). Return a value or write each item with `DataWriter`.
