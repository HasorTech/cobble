---
slug: /guides/i18n-files
sidebar_position: 2
title: "I18n resource files in Java"
sidebar_label: "Resource files"
description: "Choose a properties file name for a language or region. See why Locale.FRANCE can return the base text even when labels_fr.properties exists."
keywords: ["Cobble", "Java 17", "Internationalization (I18n)", "Resource files", "cobble-lang", "I18nUtils", "toI18nKey", "properties", "Locale", "fr_FR"]
---

A French user sees an English label even though a French file exists. Print `I18nUtils.toI18nKey(locale)` and compare that suffix with the file name.

## Run the example {#example}

Create the following UTF-8 file at `src/main/resources/labels.properties`.

```properties
save=Save
```

Create the following UTF-8 file at `src/main/resources/labels_fr.properties`.

```properties
save=Enregistrer
```

Save as `src/main/java/I18nFilesDemo.java`.

```java
import java.util.Locale;
import net.hasor.cobble.i18n.I18nUtils;

public class I18nFilesDemo {
    public static void main(String[] args) throws Exception {
        var messages = I18nUtils.initI18n("labels");
        for (Locale locale : new Locale[]{Locale.FRENCH, Locale.FRANCE}) {
            String suffix = I18nUtils.toI18nKey(locale);
            System.out.println(suffix + " -> " + messages.getMessage("save", null, locale));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=I18nFilesDemo
```

## Output {#result}

```text
fr -> Enregistrer
fr_FR -> Save
```

`Locale.FRENCH` matches the `fr` suffix. `Locale.FRANCE` produces `fr_FR`. When the regional file is absent, lookup goes directly to the base text and skips `labels_fr.properties`.

## File naming rules {#file-names}

Omit the extension and locale suffix from the base name. For `src/main/resources/ui/labels.properties`, use `initI18n("ui/labels")`. Save both base and translated files as UTF-8. Rename all files in a bundle together.

## Method reference {#api}

### Resource loading {#api-resource-loading}

Add bundles with loadResources. Verify the classpath location, base name and locale suffix when a resource cannot be found.

`net.hasor.cobble.i18n.I18nUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `I18nUtils.getI18nSources()` | — | `Set<String>` |
| `I18nUtils.loadResources(Class<?>...)` | `i18nResources` | `void` |

## Related guides {#related}

- [Annotation-based loading](i18n-resource.md)
- [Switching locales](i18n-locale.md)
- [Translation completeness checks](i18n-check.md)
