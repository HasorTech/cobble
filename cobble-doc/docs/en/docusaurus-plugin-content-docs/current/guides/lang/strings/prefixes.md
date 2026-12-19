---
slug: /guides/prefixes
sidebar_position: 6
title: "Test prefixes and suffixes · StringUtils"
sidebar_label: "Test prefixes and suffixes"
description: "Check complete suffixes when filtering file names. Use endsWithAny for multiple candidates and endsWithIgnoreCase when case may vary."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Test prefixes and suffixes", "StringUtils", "startsWithIgnoreCase", "endsWithIgnoreCase", "endsWithAny", "Path boundaries", "startsWith", "startsWithAny"]
---

## Run the example {#example}

Save as `src/main/java/PrefixesGuide.java`.

```java
import net.hasor.cobble.StringUtils;

public class PrefixesGuide {
    public static void main(String[] args) throws Exception {
        String file = "Order.CSV";
        System.out.println(StringUtils.startsWithIgnoreCase(file, "order"));
        System.out.println(StringUtils.endsWithIgnoreCase(file, ".csv"));
        System.out.println(StringUtils.endsWithAny("order.csv.bak", new String[]{".csv", ".tsv"}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PrefixesGuide
```

## Output {#result}

```text
true
true
false
```

## Path boundaries {#path-edges}

Check candidate schemes and the extension before removing known prefixes and suffixes.

Save as `src/main/java/PathEdges.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class PathEdges {
    public static void main(String[] args) throws Exception {
        String url = "HTTPS://docs.test/a.xml";
        System.out.println(Arrays.asList(
                StringUtils.startsWith(url, "https"), StringUtils.startsWithAny(url, new String[]{"HTTP:",
                "HTTPS:"})));
        System.out.println(StringUtils.endsWith(url, ".xml"));
        System.out.println(StringUtils.removeEnd(StringUtils.removeStartIgnoreCase(url, "https://"), ".xml"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PathEdges
```

```text
[false, true]
true
docs.test/a
```

## Method reference {#api}

### Boundary matches {#api-boundary-matches}

Use the ignore-case variant for one prefix or suffix and Any for several candidates. Boundary tests avoid searching the full text.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.endsWith(String, String)` | `str, suffix` | `boolean` |
| `StringUtils.endsWithAny(String, String[])` | `string, searchStrings` | `boolean` |
| `StringUtils.endsWithIgnoreCase(String, String)` | `str, suffix` | `boolean` |
| `StringUtils.startsWith(String, String)` | `str, prefix` | `boolean` |
| `StringUtils.startsWithAny(String, String[])` | `string, searchStrings` | `boolean` |
| `StringUtils.startsWithIgnoreCase(String, String)` | `str, prefix` | `boolean` |

## Related guides {#related}

- [Compare strings](text-compare.md)
- [Strings](index.md)
