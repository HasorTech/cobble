---
slug: /guides/schema-prune
sidebar_position: 2
title: "Prune fields"
description: "PruneProcessor keeps fields declared in the model and reports the path of each field it removes."
keywords: ["Cobble", "Java 17", "cobble-schema", "Prune fields", "PruneProcessor", "Pruned"]
---

## Input {#input}

```json
{"name": "Ada", "debug": true}
```

## Output {#result}

```json
{"name": "Ada"}
```

The model declares only `name`, so the output contains just the name. The original input still contains `debug`.

## Processing {#example}

Pass `PruneProcessor.prune()` to `visit`. When the processor reaches `debug`, it finds no declaration and removes the field from the result. The `prune.drop` entry in `findings()` gives the path of the removed field.

Save as `src/main/java/PruneRequest.java`.

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.processor.prune.Pruned;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class PruneRequest {
    public static void main(String[] args) {
        // Input · The request includes a debug flag
        Map<String, Object> input = Map.of("name", "Ada", "debug", true);

        // Processing · Declare only the name field to keep
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING);
        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        VisitResult result = reader.visit(input, PruneProcessor.prune());

        // Output · Read the pruned data and the removal report
        System.out.println("output = " + result.data());
        for (var finding : result.findings()) {
            if (finding instanceof Pruned change) {
                System.out.println(change.kind() + " " + change.path());
            }
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PruneRequest
```

```text
output = {name=Ada}
prune.drop /debug
```

Pruning keeps a field if any candidate structure declares it. For example, `name` would survive even if its value were a number. Add [ValidateProcessor](../validation/quickstart.md) to check field types.

Use the default `FULL` traversal mode for pruning. `SCHEMA_ONLY` skips undeclared fields, so the processor cannot remove them.

Continue with [Combine processors](clean.md).

## Method reference {#api}

### PruneProcessor {#api-prune-processor}

`net.hasor.cobble.schema.processor.prune.PruneProcessor`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `PruneProcessor.prune()` | `—` | `PruneProcessor` |
| `PruneProcessor.transform(Type, Object, String, VisitContext, Edits)` | `type, value, path, ctx, edits` | `void` |

### Pruned {#api-pruned}

`net.hasor.cobble.schema.processor.prune.Pruned`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Pruned.kind()` | `—` | `String` |
| `Pruned.path()` | `—` | `String` |
| `Pruned.message()` | `—` | `String` |
| `Pruned.args()` | `—` | `Object[]` |
| `Pruned.toString()` | `—` | `String` |
