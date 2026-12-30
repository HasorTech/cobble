---
slug: /guides/schema-transform
sidebar_position: 4
title: "Custom transforms"
description: "A custom Transformer can use field attributes to select values to change. This example trims only the name."
keywords: ["Cobble", "Java 17", "cobble-schema", "Custom transforms", "Transformer", "Transformer.Edits", "ResultProcessor"]
---

## Input {#input}

```json
{"name": " Ada ", "memo": " keep "}
```

## Output {#result}

```json
{"name": "Ada", "memo": " keep "}
```

The leading and trailing spaces disappear from `name`. The text in `memo` keeps both spaces.

## Processing {#example}

Set the `trim` attribute on `name` in the model. During traversal, `ctx.property()` returns the current field declaration. The processor calls `edits.replace(text.strip())` only when `trim` is `true` and the value is a string.

Save as `src/main/java/TrimNames.java`.

```java
import java.util.Map;
import net.hasor.cobble.schema.struct.Property;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.Transformer;
import net.hasor.cobble.schema.traverse.TreeTraverser;
import net.hasor.cobble.schema.traverse.VisitResult;

public class TrimNames {
    public static void main(String[] args) {
        // Input · Both the name and the memo contain surrounding spaces
        Map<String, Object> input = Map.of("name", " Ada ", "memo", " keep ");

        // Processing · Trim only strings marked with the trim attribute
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING).setAttribute("trim", true);
        user.addProperty("memo", BasicType.STRING);

        Transformer trim = (at, value, path, ctx, edits) -> {
            Property field = ctx.property();
            if (field != null && Boolean.TRUE.equals(field.getAttribute("trim"))
                    && value instanceof String text) {
                edits.replace(text.strip());
            }
        };
        TreeTraverser reader = TreeTraverser.of(new StructureType(user));
        VisitResult result = reader.visit(input, trim);

        // Output · Use brackets to show the boundaries of each value
        Map<?, ?> output = (Map<?, ?>) result.data();
        System.out.println("name = [" + output.get("name") + "]");
        System.out.println("memo = [" + output.get("memo") + "]");
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TrimNames
```

```text
name = [Ada]
memo = [ keep ]
```

`edits.drop()` removes the current field or array element. `edits.addProperty()` adds a missing field. Dropping or replacing a container skips its children. The traverser does not expand the replacement value.

`processed` receives the final value of each retained node. Use `ResultProcessor.finish` to process the complete result once at the end. Stateful processors can return a fresh instance from `forVisit()` for each traversal.

Continue with [Map to a Java Bean](/docs/guides/schema-bean-output/).

## Method reference {#api}

### Transformer {#api-transformer}

`net.hasor.cobble.schema.traverse.Transformer`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Transformer.transform(Type, Object, String, VisitContext, Edits)` | `at, value, path, ctx, edits` | `void` |

### Transformer.Edits {#api-transformer-edits}

`net.hasor.cobble.schema.traverse.Transformer.Edits`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Transformer.Edits.replace(Object)` | `value` | `void` |
| `Transformer.Edits.drop()` | `—` | `void` |
| `Transformer.Edits.addProperty(String, Object)` | `name, value` | `void` |
| `Transformer.Edits.reportIfAbsent(String, Finding)` | `name, finding` | `void` |

### ResultProcessor {#api-result-processor}

`net.hasor.cobble.schema.traverse.ResultProcessor`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ResultProcessor.finish(Type, Object, String, VisitContext)` | `root, value, reference, ctx` | `void` |
