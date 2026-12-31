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

When a method parameter defines the target type, pass its `java.lang.reflect.Parameter` to `JavaTarget.forParameter(parameter)` to preserve type arguments such as `User` in `List<User>`.

<details>
<summary>Map a list of users to a method parameter</summary>

`BeanProvider.of` reads the input model from the parameter. `JavaTarget.forParameter` uses the same parameter to map the result to `List<User>`. Save as `src/main/java/ImportUsers.java`.

```java
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.List;
import net.hasor.cobble.schema.provider.bean.BeanProvider;
import net.hasor.cobble.schema.provider.bean.BeanSemantics;
import net.hasor.cobble.schema.traverse.DataTree;
import net.hasor.cobble.schema.traverse.JavaTarget;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class ImportUsers {
    public static class User {
        public String name;
    }

    public void accept(List<User> users) {
        users.forEach(user -> System.out.println(user.name));
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        String input = """
                [{"name":"Ada"},{"name":"Lin"}]
                """;
        Method method = ImportUsers.class.getMethod("accept", List.class);
        Parameter parameter = method.getParameters()[0];
        BeanSemantics.Options options = BeanSemantics.Options.defaults();
        DataTree tree = JsonTraverser.of(BeanProvider.of(parameter, options)).visit(input).output();
        Object users = tree.to(JavaTarget.forParameter(parameter, options));
        method.invoke(new ImportUsers(), users);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ImportUsers
```

```text
Ada
Lin
```

</details>

With a [metadata resolver](../construction/bean.md#annotations), pass the modeling options to `new JavaTarget<>(User.class, options)` or `JavaTarget.forParameter(parameter, options)`. Matching uses external property names by default. The second argument of `bind` specifies the Java property name. Writing to an `IGNORE` or `READ_ONLY` property throws `DataMappingException`.

Continue with [Output collections and arrays](/docs/guides/schema-collection-output/).

## Method reference {#api}

### JavaTarget {#api-java-target}

`net.hasor.cobble.schema.traverse.JavaTarget`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JavaTarget.forParameter(Parameter)` | `parameter` | `JavaTarget<?>` |
| `JavaTarget.forParameter(Parameter, BeanSemantics.Options)` | `parameter, options` | `JavaTarget<?>` |
| `JavaTarget.bind(String, String)` | `sourceName, propertyName` | `JavaTarget<T>` |
| `JavaTarget.convert(DataTree)` | `tree` | `T` |
