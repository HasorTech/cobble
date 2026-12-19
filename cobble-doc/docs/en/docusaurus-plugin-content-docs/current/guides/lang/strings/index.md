---
slug: /category/strings
sidebar_position: 2
title: "Strings"
sidebar_label: "Strings"
description: "Find StringUtils, CharUtils and StringEscapeUtils examples by task. Compare overloads for validation, matching, splitting, replacement, layout and escaping."
keywords: ["Cobble", "Java", "Strings", "StringUtils", "GenericTokenParser", "MatchUtils", "CharUtils", "StringEscapeUtils"]
omitLead: true
---

Cobble’s string utilities validate, clean and transform text. They preserve fields in delimited input, extract values from logs and prepare text for templates or structured output.

## Classes and usage {#usage}

### Input checks {#input}

- `StringUtils` — Check blank input and choose fallbacks for null, empty or blank text. [Check for blank strings](strings.md) · [Choose fallback text](defaults.md)
- `CharUtils`, `StringUtils` — Validate individual characters or a whole string. [Classify characters](chars.md) · [Validate character sets](text-check.md)
- `StringUtils` — Compare values, common prefixes, positions and edit distance. [Compare strings](text-compare.md)

### Search and extraction {#search}

- `StringUtils` — Test boundaries and find repeated occurrences. [Test prefixes and suffixes](prefixes.md) · [Locate text](text-find.md) · [Locate repeated delimiters](substring.md#search)
- `StringUtils` — Extract a range or the text between markers. [Slice text by position](text-window.md) · [Extract delimited text](substring.md)
- `MatchUtils` — Test wildcard patterns or turn them into regular expressions. [Match wildcards](match.md)

### Cleanup and formatting {#fields}

- `StringUtils` — Strip boundary whitespace, line endings and repeated spaces. [Normalize whitespace](trim.md) · [Remove line endings](line-end.md)
- `StringUtils` — Convert identifier style and letter case. [Convert naming styles](case.md) · [Change letter case](letter-case.md)
- `StringUtils` — Adjust text width and character order. [Pad and abbreviate text](text-layout.md) · [Reverse and repeat](text-reverse.md)
- `StringUtils` — Split on separators or character categories. [Split by delimiter](split.md) · [Split on a complete separator](split-rules.md) · [Split words by character type](split-words.md)
- `StringUtils` — Join fields and replace or remove selected text. [Join strings](join.md) · [Replace multiple patterns](replace.md) · [Remove and overlay text](text-remove.md)

### Templates and escaping {#output}

- `GenericTokenParser` — Resolve placeholders inside custom delimiters. [Expand placeholders](tokens.md)
- `StringEscapeUtils`, `JavaUnicodeEscaper` — Escape text by output format or code point range. [Escape special characters](text-escape.md) · [Escape CSV fields](csv-escape.md) · [Escape selected code points](unicode-escape.md)
