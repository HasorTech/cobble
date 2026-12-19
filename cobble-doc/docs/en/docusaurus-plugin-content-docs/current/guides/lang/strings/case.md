---
slug: /guides/case
sidebar_position: 10
title: "Convert naming styles · StringUtils"
sidebar_label: "Convert naming styles"
description: "Cobble StringUtils · Turn the column order_id into a Java property with lineToHump. Pass the result back to humpToLine to check the round trip."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Convert naming styles", "cobble-lang", "StringUtils", "lineToHump", "humpToLine"]
---

## Run the example {#example}

Save the class as `src/main/java/CaseDemo.java`.

```java
import net.hasor.cobble.StringUtils;

public class CaseDemo {
    public static void main(String[] args) throws Exception {
        String key = StringUtils.lineToHump("order_id");
        System.out.println(key);
        System.out.println(StringUtils.humpToLine(key));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CaseDemo
```

## Reading the result {#result}

```text
orderId
order_id
```

Pass the result back to humpToLine to check the round trip.

## Method reference {#api}

### Identifier mapping {#api-identifier-mapping}

Choose lineToHump for underscore names and humpToLine for the reverse. Check round trips for acronyms and consecutive capitals.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.humpToLine(String)` | `str` | `String` |
| `StringUtils.lineToHump(String)` | `name` | `String` |

## Related guides {#related}

- [Normalize whitespace](trim.md)
- [Check for blank strings](strings.md)
- [Classify characters](chars.md)
