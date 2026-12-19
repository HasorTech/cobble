---
slug: /category/conversion
sidebar_position: 6
title: "Type conversion"
sidebar_label: "Type conversion"
description: "Convert common Java values, parse booleans, register a custom converter and supply a fallback when conversion fails."
keywords: ["Cobble", "Java", "Type conversion", "Converter", "ObjectUtils", "tryCast", "ConverterUtils", "ConverterBean", "BooleanUtils", "ArrayUtils"]
omitLead: true
---

Cobble adapts request parameters, arrays and runtime objects to the Java types required by an API. Built-in rules cover common types and custom converters cover domain types.

## Classes and usage {#usage}

- `ConverterUtils`, `ConverterBean` — Convert input to the requested Java type including numbers, dates and arrays. [Convert request parameters](type-conversion.md)
- `ArrayConverter`, `IntegerConverter` — Parse arrays with a delimiter and an element converter. [Convert delimited lists](convert-list.md)
- `DateConverter`, `IntegerConverter` — Customize patterns, time zones and numeric fallbacks. [Formats and conversion defaults](convert-format.md)
- `ConverterUtils`, `ConverterBean` — Register, look up and remove conversion rules for a target type. [Register a converter](custom-converter.md)
- `BooleanUtils` — Parse flags, handle unknown values and convert to numbers or text. [Convert booleans](bool.md)
- `BooleanUtils` — Format flags as text or numbers. [Format boolean flags](bool-output.md)
- `ArrayUtils` — Box and unbox arrays. [Box array elements](boxing.md)
- `ObjectUtils` — Check the runtime type before converting a value. [Convert objects safely](convert-fallback.md)
