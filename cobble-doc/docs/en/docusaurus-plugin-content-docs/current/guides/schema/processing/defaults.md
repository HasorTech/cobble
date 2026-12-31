---
slug: /guides/schema-defaults
sidebar_position: 1
title: "Apply defaults"
description: "DefaultProcessor fills missing fields with the defaults declared in the model, preserves existing values and reports which fields it filled."
keywords: ["Cobble", "Java 17", "cobble-schema", "Apply defaults", "DefaultProcessor", "Defaulted"]
---

## Input {#input}

```json
{"name": "Ada"}
```

## Output {#result}

```json
{"name": "Ada", "role": "guest"}
```

The output keeps `name` and adds `role`. If the input already contains `role`, its value stays unchanged, even when it is explicitly `null`.

## Processing {#example}

`setDefaultValue("guest")` declares the default in the model. Pass a `DefaultProcessor` to `visit` to fill missing fields in the input `Map`. Optional fields can also have defaults.

Save as `src/main/java/ApplyDefaults.java`.

```java
import java.util.Map;
import net.hasor.cobble.schema.processor.defaults.DefaultProcessor;
import net.hasor.cobble.schema.processor.defaults.Defaulted;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class ApplyDefaults {
    public static void main(String[] args) {
        // Input · The user supplies only a name
        Map<String, Object> input = Map.of("name", "Ada");

        // Processing · Fill the missing role with guest
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING);
        user.addProperty("role", BasicType.STRING).setDefaultValue("guest");
        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        VisitResult result = reader.visit(input, new DefaultProcessor());

        // Output · Read the complete result and the default report
        System.out.println("output = " + result.data());
        for (var finding : result.findings()) {
            if (Defaulted.FILLED.equals(finding.kind()) && finding instanceof Defaulted change) {
                System.out.println(change.kind() + " " + change.path() + " = " + change.applied());
            }
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ApplyDefaults
```

```text
output = {name=Ada, role=guest}
default.fill /role = guest
```

`result.data()` returns the processed `Map`. The original `input` stays unchanged. The `default.fill` entry in `findings()` identifies the field and the value added.

The processor skips defaults that depend on branch selection. If unconditional defaults disagree for a missing field, the field stays absent and `findings()` contains `default.conflict`.

Continue with [Prune fields](prune.md).

## Method reference {#api}

### DefaultProcessor {#api-default-processor}

`net.hasor.cobble.schema.processor.defaults.DefaultProcessor`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DefaultProcessor.transform(Type, Object, String, VisitContext, Edits)` | `type, value, path, ctx, edits` | `void` |

### Defaulted {#api-defaulted}

`net.hasor.cobble.schema.processor.defaults.Defaulted`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Defaulted.kind()` | `—` | `String` |
| `Defaulted.path()` | `—` | `String` |
| `Defaulted.message()` | `—` | `String` |
| `Defaulted.args()` | `—` | `Object[]` |
| `Defaulted.applied()` | `—` | `Object` |
| `Defaulted.toString()` | `—` | `String` |
