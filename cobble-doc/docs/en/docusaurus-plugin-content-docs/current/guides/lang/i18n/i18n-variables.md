---
slug: /guides/i18n-variables
sidebar_position: 6
title: "Named variables in I18nUtils"
sidebar_label: "Variable substitution"
description: "Define shared names with addVariables and putVariables, then combine them with positional arguments. See which values persist across calls."
keywords: ["Cobble", "Java 17", "Internationalization (I18n)", "Variable substitution", "cobble-lang", "I18nUtils", "addVariables", "putVariables", "getMessage"]
---

Product and section names are shared across users. Store them as named variables and pass the current user name in the argument array for each call.

## Run the example {#example}

Create the following UTF-8 file at `src/main/resources/labels.properties`.

```properties
welcome=${product} / ${area} / {0}
```

Save as `src/main/java/I18nVariablesDemo.java`.

```java
import java.util.Map;
import net.hasor.cobble.i18n.I18nUtils;

public class I18nVariablesDemo {
    public static void main(String[] args) throws Exception {
        var messages = I18nUtils.initI18n("labels");
        messages.addVariables("product", "Cobble");
        messages.putVariables(Map.of("area", "Docs"));
        System.out.println(messages.getMessage("welcome", new Object[]{"Ada"}));
        System.out.println(messages.getMessage("welcome", new Object[]{"Bo"}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=I18nVariablesDemo
```

## Output {#result}

```text
Cobble / Docs / Ada
Cobble / Docs / Bo
```

The resolver expands `${product}` and `${area}` before substituting the current name for `{0}`. Only the name changes between calls.

## Variable scope {#variable-scope}

Use `addVariables` for one name and `putVariables` for a map. Both write to the instance’s built-in variable store. With an external lookup function, maintain values outside the instance. These setters then throw `UnsupportedOperationException`.

## Method reference {#api}

### Shared values {#api-shared-values}

Variables belong to the instance. Keep request-specific values in call arguments so later messages do not inherit them.

`net.hasor.cobble.i18n.I18nUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `I18nUtils.addVariables(String, String)` | `varName, varValue` | `void` |
| `I18nUtils.putVariables(Map<String, String>)` | `variables` | `void` |

## Related guides {#related}

- [Message formatting](i18n-arguments.md)
- [Custom message sources](i18n-source.md)
