---
slug: /guides/schema-bean-output
sidebar_position: 5
title: "Map to a Java Bean"
description: "Use JSON Schema to interpret XML attributes and repeated elements, then map the result to a Java bean and write JSON."
keywords: ["Cobble", "Java 17", "cobble-schema", "Map to a Java Bean", "DataTree", "JavaTarget"]
---

## Input {#input}

```xml
<user id="7"><name>Ada</name><roles>reader</roles></user>
```

## Output {#result}

```text
7 Ada [reader]
{"@id":7,"name":"Ada","roles":["reader"]}
```

`XmlTraverser` reads the `id` attribute as `@id`. JSON Schema declares `roles` as an array, so one element still produces a list. `bind("@id", "id")` applies only to the Java target. JSON keeps `@id`.

## Processing {#example}

The `T` in `DataTarget<T>` determines the return type of `DataTree.to(target)`. `JavaTarget<User>` returns `User` and `JsonTarget` returns `String`. Both conversions reuse the same traversal.

Save as `src/main/java/ReadUser.java`.

```java
import java.util.List;
import net.hasor.cobble.schema.processor.validate.ValidateProcessor;
import net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider;
import net.hasor.cobble.schema.struct.Schema;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.xml.XmlTraverser;

public class ReadUser {
    public static class User {
        public int id;
        public String name;
        public List<String> roles;
    }

    public static void main(String[] args) {
        // Input
        String xml = """
                <user id="7"><name>Ada</name><roles>reader</roles></user>
                """;
        Schema schema = JsonSchemaProvider.read("""
                {"type":"object","required":["@id","name"],"properties":{
                  "@id":{"type":"integer"},"name":{"type":"string"},
                  "roles":{"type":"array","items":{"type":"string"}}}}
                """);

        // Processing
        VisitResult result = XmlTraverser.of(schema).visit(xml, ValidateProcessor.validate());
        if (!result.isValid()) {
            throw new IllegalArgumentException(result.firstError().text());
        }
        DataTree tree = result.output();
        JavaTarget<User> target = new JavaTarget<>(User.class).bind("@id", "id");

        // Output
        User user = tree.to(target);
        System.out.println(user.id + " " + user.name + " " + user.roles);
        System.out.println(tree.to(new JsonTarget()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReadUser
```

The bean needs an accessible no-argument constructor. Mapping prefers a public setter and also supports public, mutable instance fields. Missing fields keep their initial values. An explicit `null` can be assigned to a reference type. Assigning it to a primitive raises a [mapping error](/docs/guides/schema-mapping-errors/).

Continue with [Output collections and arrays](/docs/guides/schema-collection-output/).

## Method reference {#api}

### JavaTarget {#api-java-target}

`net.hasor.cobble.schema.traverse.JavaTarget`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JavaTarget.bind(String, String)` | `sourceName, propertyName` | `JavaTarget<T>` |
| `JavaTarget.convert(DataTree)` | `tree` | `T` |
