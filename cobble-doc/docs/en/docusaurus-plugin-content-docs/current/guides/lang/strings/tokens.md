---
slug: /guides/tokens
sidebar_position: 20
title: "Expand placeholders · GenericTokenParser"
sidebar_label: "Expand placeholders"
description: "Set the delimiters of a custom template with GenericTokenParser. The callback receives the enclosed key and supplies a question mark for missing variables."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Expand placeholders", "cobble-lang", "GenericTokenParser", "parse", "Placeholder callback", "TokenHandler"]
---

## Run the example {#example}

Save the class as `src/main/java/TokensDemo.java`.

```java
import java.util.Map;
import net.hasor.cobble.text.token.GenericTokenParser;

public class TokensDemo {
    public static void main(String[] args) throws Exception {
        var vars = Map.of("name", "Ada");
        var parser = new GenericTokenParser(new String[]{"{{"}, "}}", (out, open, close, key) -> vars.getOrDefault(key, "?"));
        System.out.println(parser.parse("Hi {{name}} / {{role}}"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TokensDemo
```

## Reading the result {#result}

```text
Hi Ada / ?
```

The callback receives the enclosed key and supplies a question mark for missing variables.

## Placeholder callback {#token-callback}

The parser supplies a key to the callback. Rebuild unknown tokens from their original delimiters.

Save as `src/main/java/TokenCallback.java`.

```java
import net.hasor.cobble.text.token.GenericTokenParser;
import net.hasor.cobble.text.token.TokenHandler;

public class TokenCallback {
    public static void main(String[] args) throws Exception {
        TokenHandler handler = (out, open, close, key) -> "id".equals(key) ? "42" : open + key + close;
        var parser = new GenericTokenParser(new String[]{"{{"}, "}}", handler);
        System.out.println(parser.parse("{{id}} {{name}}"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TokenCallback
```

```text
42 {{name}}
```

## Method reference {#api}

### Parser callback {#api-parser-callback}

parse scans the template and passes token content to handleToken. The callback resolves the value and handles missing variables.

`net.hasor.cobble.text.token.GenericTokenParser`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `GenericTokenParser.parse(String)` | `text` | `String` |

`net.hasor.cobble.text.token.TokenHandler`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TokenHandler.handleToken(StringBuilder, String, String, String)` | `hasFound, openToken, closeToken, content` | `String` |

## Related guides {#related}

- [Environment variables](../../settings/environment/setting-env.md)
- [Join strings](join.md)
- [Check for blank strings](strings.md)
