---
slug: /guides/schema-mapping-errors
sidebar_position: 7
title: "Mapping errors"
description: "Locate a Java mapping failure with DataMappingException and reuse the tree with long when a number exceeds the int range."
keywords: ["Cobble", "Java 17", "cobble-schema", "Mapping errors", "DataTree", "DataMappingException"]
---

## Input {#input}

```json
[7, 2147483648]
```

## Output {#result}

```text
#/1 -> int
2147483648
```

Both numbers meet the integer declaration. The second exceeds the range of `int`. `#/1` identifies the element at index 1.

## Processing {#example}

`result.isValid()` reflects errors reported by processors. A `DataMappingException` occurs during conversion to a Java target. Retry with `long[]` using the same tree.

Save as `src/main/java/ReadIds.java`.

```java
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class ReadIds {
    public static void main(String[] args) {
        // Input
        String input = "[7, 2147483648]";

        // Processing
        ArrayType ids = new ArrayType(BasicType.INTEGER);
        VisitResult result = JsonTraverser.of(ids).visit(input, ValidateProcessor.validate());
        if (!result.isValid()) {
            throw new IllegalArgumentException(result.firstError().text());
        }

        // Output
        DataTree tree = result.output();
        try {
            tree.to(new JavaTarget<>(int[].class));
        } catch (DataMappingException error) {
            System.out.println("#" + error.path() + " -> " + error.targetType().getTypeName());
        }
        long[] values = tree.to(new JavaTarget<>(long[].class));
        System.out.println(values[1]);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReadIds
```

`path()` returns a JSON Pointer into the processed data. The empty string denotes the root. Unwritable properties, duplicate assignments to one property and incompatible values also cause mapping errors.

Continue with [Write JSON, XML and YAML](/docs/guides/schema-text-output/).

## Method reference {#api}

### DataMappingException {#api-data-mapping-exception}

`net.hasor.cobble.schema.traverse.DataMappingException`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DataMappingException.path()` | `—` | `String` |
| `DataMappingException.targetType()` | `—` | `Class<?>` |
