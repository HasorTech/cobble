---
slug: /guides/schema-collection-output
sidebar_position: 6
title: "Output collections and arrays"
description: "Combine list() and map() on a JavaTarget to map groups to nested maps, lists and Java arrays."
keywords: ["Cobble", "Java 17", "cobble-schema", "Output collections and arrays", "DataTree", "JavaTarget"]
---

## Input {#input}

```json
{"east":[{"id":7},{"id":8}],"west":[]}
```

## Output {#result}

```text
east = 7, 8
west = 0
```

Both outputs keep the group names. `east` contains two users and `west` is empty.

## Processing {#example}

The `MapType` declares an `ArrayType` for each group, with `User` as its element model. `target.list()` builds a target for `List<User>`. Calling `.map()` on it applies that target to each group. Use `User[].class` for arrays.

Save as `src/main/java/ReadGroups.java`.

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.DataTree;
import net.hasor.cobble.schema.traverse.JavaTarget;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class ReadGroups {
    public static class User {
        public int id;
    }

    public static void main(String[] args) {
        // Input
        String input = """
                {"east":[{"id":7},{"id":8}],"west":[]}
                """;

        // Processing
        Structure user = new Structure("User");
        user.addProperty("id", BasicType.INTEGER);
        ArrayType members = new ArrayType("LIST", new StructureType(user));
        MapType groups = new MapType(BasicType.STRING, members);
        DataTree tree = JsonTraverser.of(groups).visit(input).output();

        // Output
        JavaTarget<User> target = new JavaTarget<>(User.class);
        Map<String, List<User>> lists = tree.to(target.list().map());
        Map<String, User[]> arrays = tree.to(new JavaTarget<>(User[].class).map());
        List<User> east = lists.get("east");
        System.out.println("east = " + east.get(0).id + ", " + east.get(1).id);
        System.out.println("west = " + arrays.get("west").length);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReadGroups
```

For a list root, `tree.to(target.list())` returns `List<User>`. Use `target.list().list()` for a list of lists. Both `list()` and `map()` return new targets and preserve field bindings.

Map keys are strings. For fields of different types, `tree.to(new JavaTarget<>(Object.class).map())` returns a `Map<String, Object>` with the values from the tree. A root collection needs an explicit element target. Passing `List.class` or `Map.class` directly raises an error.

Continue with [Mapping errors](/docs/guides/schema-mapping-errors/).

## Method reference {#api}

### JavaTarget {#api-java-collections}

`net.hasor.cobble.schema.traverse.JavaTarget`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JavaTarget.list()` | `—` | `JavaTarget<List<T>>` |
| `JavaTarget.map()` | `—` | `JavaTarget<Map<String, T>>` |
