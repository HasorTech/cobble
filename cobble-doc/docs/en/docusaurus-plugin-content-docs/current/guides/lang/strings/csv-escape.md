---
slug: /guides/csv-escape
sidebar_position: 25
title: "Escape CSV fields · StringEscapeUtils"
sidebar_label: "Escape CSV fields"
description: "Escape one CSV field at a time. A comma requires quoting and embedded quotes are doubled. Use unescapeCsv to recover the original field."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Escape CSV fields", "StringEscapeUtils", "escapeCsv", "unescapeCsv"]
---

## Run the example {#example}

Save as `src/main/java/CsvEscapeGuide.java`.

```java
import net.hasor.cobble.text.StringEscapeUtils;

public class CsvEscapeGuide {
    public static void main(String[] args) throws Exception {
        String field = "A,\"B\"";
        String encoded = StringEscapeUtils.escapeCsv(field);
        System.out.println(encoded);
        System.out.println(StringEscapeUtils.unescapeCsv(encoded).equals(field));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CsvEscapeGuide
```

## Output {#result}

```text
"A,""B"""
true
```

## Method reference {#api}

### Individual CSV fields {#api-individual-csv-fields}

Escape fields before joining them. Parse CSV boundaries before unescaping. A raw comma split cannot handle quoted fields.

`net.hasor.cobble.text.StringEscapeUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringEscapeUtils.escapeCsv(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeCsv(String)` | `input` | `String` |

## Related guides {#related}

- [Escape special characters](text-escape.md)
- [Strings](index.md)
