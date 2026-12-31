---
slug: /guides/match
sidebar_position: 21
title: "Match wildcards · MatchUtils"
sidebar_label: "Match wildcards"
description: "Cobble MatchUtils · Pass the wildcard pattern first to matchWild. Requiring the .xml suffix excludes backup names ending in .bak."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Match wildcards", "cobble-lang", "MatchUtils", "matchWild", "Converting wildcards", "wildToRegex", "matches"]
---

## Run the example {#example}

Save the class as `src/main/java/MatchDemo.java`.

```java
import net.hasor.cobble.MatchUtils;

public class MatchDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(MatchUtils.matchWild("*.xml", "app.xml"));
        System.out.println(MatchUtils.matchWild("*.xml", "app.xml.bak"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MatchDemo
```

## Reading the result {#result}

```text
true
false
```

Requiring the .xml suffix excludes backup names ending in .bak.

## Converting wildcards {#wild-rules}

Convert a wildcard once and apply it to two filenames.

Save as `src/main/java/WildRules.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.MatchUtils;

public class WildRules {
    public static void main(String[] args) throws Exception {
        String pattern = MatchUtils.wildToRegex("*.java");
        System.out.println(Arrays.asList("Demo.java".matches(pattern), "Demo.txt".matches(pattern)));
        var letters = MatchUtils.compileUnicodePattern("\\p{Letter}+\\.java");
        System.out.println(letters.matcher("订单.java").matches());
        System.out.println(letters.matcher("Demo2.java").matches());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WildRules
```

```text
[true, false]
true
false
```

`*.java` checks the extension. With `compileUnicodePattern`, `\p{Letter}` restricts the base name to Unicode letters. Chinese characters qualify and digits do not.

## Method reference {#api}

### Matching and translation {#api-matching-and-translation}

Pass the pattern first to matchWild. Use wildToRegex when another API needs a regular expression for the same rule.

`net.hasor.cobble.MatchUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MatchUtils.compileUnicodePattern(String)` | `expression` | `Pattern` |
| `MatchUtils.matchWild(String, String)` | `pattern, str` | `boolean` |
| `MatchUtils.wildToRegex(String)` | `wild` | `String` |
| `MatchUtils.wildToRegex(String, String, MatchTypeEnum)` | `pattern, str, matchType` | `boolean` |

## Related guides {#related}

- [Replace multiple patterns](replace.md)
- [Check for blank strings](strings.md)
- [Classify characters](chars.md)
