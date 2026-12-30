---
slug: /guides/schema-text-output
sidebar_position: 8
title: "Write JSON, XML and YAML"
description: "Write one result as JSON, XML and YAML. Set an XML root name and map attributes, text and repeated children."
keywords: ["Cobble", "Java 17", "cobble-schema", "Write JSON, XML and YAML", "DataTree", "JsonTarget", "XmlTarget", "YmlTarget"]
---

## Input {#input}

```json
{"@id":7,"name":"Ada","roles":["reader","editor"]}
```

## Output {#result}

```text
{"@id":7,"name":"Ada","roles":["reader","editor"]}
<user id="7"><name>Ada</name><roles>reader</roles><roles>editor</roles></user>
"@id": 7
"name": "Ada"
"roles":
  - "reader"
  - "editor"
```

The first line is JSON, the second is XML and the remaining lines are YAML. All three targets return `String`.

## Processing {#example}

`AnyType` accepts any data shape. Each target writes the processed values in the field order retained by `DataTree`.

Save as `src/main/java/WriteFormats.java`.

```java
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class WriteFormats {
    public static void main(String[] args) {
        // Input
        String input = """
                {"@id":7,"name":"Ada","roles":["reader","editor"]}
                """;

        // Processing
        DataTree tree = JsonTraverser.of(new AnyType()).visit(input).output();

        // Output
        String json = tree.to(new JsonTarget());
        String xml = tree.to(new XmlTarget("user"));
        String yaml = tree.to(new YmlTarget());
        System.out.println(json);
        System.out.println(xml);
        System.out.print(yaml);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WriteFormats
```

- `JsonTarget` preserves field names and numeric precision.
- `XmlTarget` takes a root name. `@id` becomes an attribute and `#text` becomes text. A list field repeats the child element name. Empty list fields are omitted. A root list uses `item` children. Null elements use `xsi:nil`.
- `YmlTarget` double-quotes strings and keys to preserve text such as `"007"` and `"yes"`. Writing YAML requires only `cobble-schema` and its transitive dependencies. [Reading YAML](../traversal/yaml.md) requires SnakeYAML.

XML text alone does not distinguish numbers from strings. When reading `<ref code="01">007</ref>` back, declare `#text` as a string to preserve the leading zeros. Declare a repeated element as an array to keep a single occurrence in a list.

Continue with [Custom output](/docs/guides/schema-output/).

## Method reference {#api}

### JsonTarget {#api-json-target}

`net.hasor.cobble.schema.traverse.JsonTarget`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JsonTarget.convert(DataTree)` | `tree` | `String` |

### XmlTarget {#api-xml-target}

`net.hasor.cobble.schema.traverse.XmlTarget`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlTarget.convert(DataTree)` | `tree` | `String` |

### YmlTarget {#api-yml-target}

`net.hasor.cobble.schema.traverse.YmlTarget`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `YmlTarget.convert(DataTree)` | `tree` | `String` |
