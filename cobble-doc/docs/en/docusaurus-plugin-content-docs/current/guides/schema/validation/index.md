---
slug: /category/schema-validation
sidebar_position: 5
omitLead: true
title: "Data validation"
sidebar_label: "Data validation"
description: "Use ValidateProcessor to check types and constraints, locate errors, add business rules, evaluate alternatives and integrate JSR 380."
keywords: ["Cobble", "Java 17", "cobble-schema", "Data validation", "ValidateProcessor", "Validator", "ValidationResult", "Jsr380Processor"]
---

`ValidateProcessor` checks retained values against their declarations on `processed` events. Constraints can be declared in Java or produced by a provider reading a document. The traverser supplies candidates and the validator evaluates combination rules.

Start with `isValid()` and use `firstError()` to locate the first failure. Register a `Validator` through `with` to implement a business rule. Applications with Bean Validation 2.0 can also check annotations on the original bean.

## Usage {#usage}

- `ValidateProcessor` — [Validate JSON](quickstart.md). Order quantities must be at least one. Validate an entire array with one JSON Schema and report the first failing position and rule.
- `Validator` — [Add a validation rule](rules.md). Share a user model between reads and writes. On writes, use a custom validator to reject a client-supplied read-only ID and report its path.
- `ValidationResult` — [Validate alternative shapes](branches.md). Check order IDs, compare three matching rules and apply them to array elements or entire arrays.
- `Jsr380Processor` — [Use Bean Validation](jsr380.md). Pass an existing javax.validation.Validator to Jsr380Processor. Validate annotations on the original Java object and read the failing field path.
