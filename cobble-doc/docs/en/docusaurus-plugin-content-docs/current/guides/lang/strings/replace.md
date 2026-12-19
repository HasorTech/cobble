---
slug: /guides/replace
sidebar_position: 22
title: "Replace multiple patterns · StringUtils"
sidebar_label: "Replace multiple patterns"
description: "Cobble StringUtils · Use replaceOnce for a single edit. replaceEach pairs rules by index. A newly produced B is not processed again as C in the same pass."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Replace multiple patterns", "cobble-lang", "StringUtils", "replaceOnce", "replaceEach", "Replacement order", "replaceChars", "replace"]
---

## Run the example {#example}

Save the class as `src/main/java/ReplaceDemo.java`.

```java
import net.hasor.cobble.StringUtils;

public class ReplaceDemo {
    public static void main(String[] args) throws Exception {
        String s = "A A B";
        System.out.println(StringUtils.replaceOnce(s, "A", "X"));
        System.out.println(StringUtils.replaceEach(s, new String[]{"A", "B"}, new String[]{"B", "C"}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReplaceDemo
```

## Reading the result {#result}

```text
X A B
B B C
```

replaceEach pairs rules by index. A newly produced B is not processed again as C in the same pass.

## Replacement order {#rewrite-labels}

Normalize paths by character and rename tokens by substring. Repeated rules must converge.

Save as `src/main/java/RewriteLabels.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class RewriteLabels {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                StringUtils.replaceChars("a.b", '.', '/'), StringUtils.replace("old.id", "old", "new")));
        System.out.println(StringUtils.replaceEachRepeatedly("v1", new String[]{"v1", "v2"}, new String[]{"v2", "v3"}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RewriteLabels
```

```text
[a/b, new.id]
v3
```

## Method reference {#api}

### Replacement order {#api-replacement-order}

replaceOnce changes only the first match. replaceEach skips generated text within a pass. The repeated variant makes more passes, so avoid circular rules.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.replace(String, String, String)` | `text, searchString, replacement` | `String` |
| `StringUtils.replace(String, String, String, int)` | `text, searchString, replacement, max` | `String` |
| `StringUtils.replaceChars(String, String, String)` | `str, searchChars, replaceChars` | `String` |
| `StringUtils.replaceChars(String, char, char)` | `str, searchChar, replaceChar` | `String` |
| `StringUtils.replaceEach(String, String[], String[])` | `text, searchList, replacementList` | `String` |
| `StringUtils.replaceEachRepeatedly(String, String[], String[])` | `text, searchList, replacementList` | `String` |
| `StringUtils.replaceOnce(String, String, String)` | `text, searchString, replacement` | `String` |

## Related guides {#related}

- [Match wildcards](match.md)
- [Check for blank strings](strings.md)
- [Classify characters](chars.md)
