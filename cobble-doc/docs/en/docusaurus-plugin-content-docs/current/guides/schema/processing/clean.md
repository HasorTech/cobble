---
slug: /guides/schema-clean
sidebar_position: 3
title: "Combine processors"
description: "Use multiple processors in a single traversal to prune fields, fill defaults and validate the resulting data."
keywords: ["Cobble", "Java 17", "cobble-schema", "Combine processors", "VisitResult"]
---

## Input {#input}

```json
{"name": "Ada", "debug": true}
```

## Output {#result}

```json
{"name": "Ada", "role": "guest"}
```

The output keeps `name`, removes `debug` and adds `role`.

## Processing {#example}

Pass all three processors to a single call to `visit`.

- `PruneProcessor` removes `debug` because the model does not declare it.
- `DefaultProcessor` supplies `guest` for the missing `role`.
- `ValidateProcessor` checks the object after processing its fields. Both required fields, `name` and `role`, are present, so validation succeeds.

Save as `src/main/java/CleanUser.java`.

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.defaults.DefaultProcessor;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class CleanUser {
    public static void main(String[] args) {
        // Input · The request includes debug and omits role
        Map<String, Object> input = Map.of("name", "Ada", "debug", true);

        // Processing · Declare required fields, then prune, fill and validate in one traversal
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING).setRequired(true);
        Property role = user.addProperty("role", BasicType.STRING);
        role.setRequired(true);
        role.setDefaultValue("guest");

        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        VisitResult result = reader.visit(input,
                PruneProcessor.prune(), new DefaultProcessor(), ValidateProcessor.validate());

        // Output · Read the data, validation status and change reports separately
        System.out.println("output = " + result.data());
        System.out.println("valid = " + result.isValid());
        for (var finding : result.findings()) {
            System.out.println(finding);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CleanUser
```

```text
output = {name=Ada, role=guest}
valid = true
#/debug [prune.drop] No matching declaration
#/role [default.fill] Default guest applied
```

In this example, `result.data()` returns a read-only `Map`. `result.output()` exposes the same data for [custom output](/docs/guides/schema-output/). `result.findings()` includes changes and validation findings. `result.isValid()` indicates whether validation passed.

Each change record prints the field path, operation code and explanation. `Finding.text()` formats the explanation by replacing the placeholders in `message()` with values from `args()`.

Without `new DefaultProcessor()`, the output contains only `name`. The required field `role` is missing, so `result.isValid()` returns `false`.

Continue with [Custom transforms](transform.md).

## Method reference {#api}

### VisitResult {#api-visit-result}

`net.hasor.cobble.schema.traverse.VisitResult`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `VisitResult.data()` | `—` | `Object` |
| `VisitResult.output()` | `—` | `DataTree` |
| `VisitResult.findings()` | `—` | `List<Finding>` |
| `VisitResult.truncated()` | `—` | `boolean` |
| `VisitResult.isValid()` | `—` | `boolean` |
| `VisitResult.firstError()` | `—` | `Finding` |
