---
slug: /guides/i18n-source
sidebar_position: 7
title: "Custom translations with I18nMessageSource"
sidebar_label: "Custom message sources"
description: "Implement I18nUtils.I18nMessageSource to use an existing dictionary. Select translations by language and handle missing keys in a custom source."
keywords: ["Cobble", "Java 17", "Internationalization (I18n)", "Custom message sources", "cobble-lang", "I18nUtils", "I18nMessageSource", "getLanguage", "getMessage", "Template lookup by locale", "getLocale"]
---

Use `I18nUtils.I18nMessageSource` to connect an existing dictionary. The callback receives the message key, arguments and locale and returns a message template.

## Run the example {#example}

Save as `src/main/java/I18nSourceDemo.java`.

```java
import java.util.Locale;
import java.util.Map;
import net.hasor.cobble.i18n.I18nUtils;

public class I18nSourceDemo {
    public static void main(String[] args) {
        var labels = Map.of("en", "Save", "fr", "Enregistrer");
        I18nUtils.I18nMessageSource source = (code, values, locale) ->
                "save".equals(code) ? labels.get(locale.getLanguage()) : null;
        var messages = new I18nUtils(source);
        System.out.println(messages.getMessage("save", null, Locale.FRANCE));
        System.out.println(messages.getMessage("save", null, Locale.US));
        System.out.println(messages.getMessage("cancel", null, Locale.US));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=I18nSourceDemo
```

## Output {#result}

```text
Enregistrer
Save
cancel
```

The dictionary defines only `save`. The callback returns null for `cancel`, so the key itself is displayed. Return a default template from the callback if the UI needs fallback text.

## Choosing a lookup key {#lookup-key}

Using `getLanguage()` shares a translation across regions. For region-specific keys, use `I18nUtils.toI18nKey(locale)`. An instance with an external source cannot load built-in properties bundles. Implement any fallback chain inside the callback.

## Template lookup by locale {#locale-lookup}

Create a locale and look it up by language and country. When invoking the source directly, pass the complete locale.

Save as `src/main/java/LocaleLookup.java`.

```java
import java.util.Locale;
import net.hasor.cobble.i18n.I18nUtils;

public class LocaleLookup {
    public static void main(String[] args) throws Exception {
        Locale us = I18nUtils.getLocale("en", "US");
        System.out.println(us.equals(I18nUtils.getLocale("en_US")));
        I18nUtils.I18nMessageSource labels = (key, values, locale) -> key + "." + locale.getLanguage();
        System.out.println(labels.getMessage("save", new Object[0], us));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LocaleLookup
```

```text
true
save.en
```

## Method reference {#api}

### Dictionary callback {#api-dictionary-callback}

Resolve a template using the locale and key. Decide whether a missing value should retain the key or use a fallback message.

`net.hasor.cobble.i18n.I18nUtils.I18nMessageSource`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `I18nUtils.I18nMessageSource.getMessage(String, Object[], Locale)` | `code, args, locale` | `String` |

## Related guides {#related}

- [Annotation-based loading](i18n-resource.md)
- [Variable substitution](i18n-variables.md)
