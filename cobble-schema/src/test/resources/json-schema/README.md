The groups in `validation.jsonl` come from the
[JSON Schema Test Suite](https://github.com/json-schema-org/JSON-Schema-Test-Suite/tree/58cec0539a002c4a3e0706f7a7db9a36fd1fb036/validation/tests)
under the included MIT license. Each test group starts with an opening brace in column one and preserves the original numeric literals. The added `drafts` array lists the releases selected by the suite's compatibility algorithm.

Use the top-level validation files in filename order, with default format annotation semantics. Exclude optional, proposal and format-assertion cases. Groups shared by multiple drafts are stored once. The runner supplies the draft URI when an object schema has no explicit `$schema`.

| Draft   | Cases |
|---------|------:|
| 03      |   641 |
| 04      |   714 |
| 06      |   928 |
| 07      | 1,022 |
| 2019-09 | 1,357 |
| 2020-12 | 1,390 |
