---
slug: /guides/schema-output
sidebar_position: 9
title: "Custom output"
description: "Use DataTarget to return a custom value and DataWriter to write objects, fields and arrays one item at a time."
keywords: ["Cobble", "Java 17", "cobble-schema", "Custom output", "DataTree", "DataTarget", "DataWriter"]
---

## Input {#input}

```json
{"name": "Ada", "roles": ["reader", "editor"], "debug": true}
```

## Output {#result}

```text
User
object(2)
  name = Ada
  roles = array(2)
    reader
    editor
```

After pruning `debug`, the object has two fields. `object(2)` counts the retained fields and `array(2)` counts the roles.

## Processing {#example}

`result.output()` returns a read-only tree. `tree.root()` and `result.data()` expose the same value. Objects are maps and arrays are lists. The remaining values are `String`, `BigDecimal`, `Boolean` or `null`.

A `DataTarget<T>` returns a value of type `T`. This example reads the structure name from `tree.type()`. The type refers to the model entry selected by `visit` or `visitAt`. For a stable declaration, freeze a hand-built schema before traversal.

`tree.writeTo(writer)` writes the processed data in order. Each object field starts with a `name` callback followed by its value. Array items have no names. The example adjusts indentation when objects and arrays begin and end.

Save as `src/main/java/Outline.java`.

```java
import java.io.IOException;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.DataTarget;
import net.hasor.cobble.schema.traverse.DataTree;
import net.hasor.cobble.schema.traverse.DataWriter;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class Outline implements DataWriter {
    private int depth;
    private String prefix = "";

    public static void main(String[] args) throws IOException {
        // Input · The user data includes a debug flag
        String input = """
                {"name": "Ada", "roles": ["reader", "editor"], "debug": true}
                """;

        // Processing · Drop debug and keep the resulting tree
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING);
        user.addProperty("roles", new ArrayType(BasicType.STRING));
        JsonTraverser reader = JsonTraverser.of(new StructureType(user));
        DataTree tree = reader.visit(input, PruneProcessor.prune()).output();

        // Output · Indent fields and array items by depth
        DataTarget<String> modelName = data -> ((StructureType) data.type()).getStructure().getName();
        System.out.println(tree.to(modelName));
        tree.writeTo(new Outline());
    }

    @Override
    public void name(String name) {
        prefix = name + " = ";
    }

    @Override
    public void value(Object value) {
        line(value);
    }

    private void line(Object value) {
        System.out.println("  ".repeat(depth) + prefix + value);
        prefix = "";
    }

    @Override
    public void beginObject(int size) {
        line("object(" + size + ")");
        depth++;
    }

    @Override
    public void endObject() {
        depth--;
    }

    @Override
    public void beginArray(int size) {
        line("array(" + size + ")");
        depth++;
    }

    @Override
    public void endArray() {
        depth--;
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=Outline
```

The completed tree stays in memory. Call `writeTo` again with another writer to reuse the data without rereading the input or running the processors again. The caller manages the writer.

Continue with [Validate JSON](../validation/quickstart.md).

## Method reference {#api}

### DataTree {#api-data-tree}

`net.hasor.cobble.schema.traverse.DataTree`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DataTree.type()` | `—` | `Type` |
| `DataTree.to(DataTarget<T>)` | `target` | `T` |
| `DataTree.root()` | `—` | `Object` |
| `DataTree.writeTo(DataWriter)` | `writer` | `void` |

### DataTarget {#api-data-target}

`net.hasor.cobble.schema.traverse.DataTarget`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DataTarget.convert(DataTree)` | `tree` | `T` |

### DataWriter {#api-data-writer}

`net.hasor.cobble.schema.traverse.DataWriter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DataWriter.beginObject(int)` | `size` | `void` |
| `DataWriter.name(String)` | `name` | `void` |
| `DataWriter.endObject()` | `—` | `void` |
| `DataWriter.beginArray(int)` | `size` | `void` |
| `DataWriter.endArray()` | `—` | `void` |
| `DataWriter.value(Object)` | `value` | `void` |
