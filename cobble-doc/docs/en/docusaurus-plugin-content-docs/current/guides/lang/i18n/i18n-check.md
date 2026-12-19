---
slug: /guides/i18n-check
sidebar_position: 8
title: "Checking translations with checkDifference"
sidebar_label: "Translation completeness checks"
description: "Run I18nUtils.checkDifference on two properties files. Detect missing keys and see why empty translations and extra keys produce no warning."
keywords: ["Cobble", "Java 17", "Internationalization (I18n)", "Translation completeness checks", "cobble-lang", "I18nUtils", "checkDifference", "LoggerFactory", "properties"]
---

A button may still show English because a key is missing from the French file. Compare the files with `checkDifference("fr")` to find gaps hidden by runtime fallback.

## Run the example {#example}

Place both files on the classpath. Pass only the suffix `fr` to `checkDifference`. This standalone demo enables console logging before initialization to show the warning.

Create the following UTF-8 file at `src/main/resources/labels.properties`.

```properties
save=Save
cancel=Cancel
```

Create the following UTF-8 file at `src/main/resources/labels_fr.properties`.

```properties
save=
extra=More
```

Save as `src/main/java/I18nCheckDemo.java`.

```java
import java.util.Locale;
import net.hasor.cobble.i18n.I18nUtils;
import net.hasor.cobble.logging.LoggerFactory;

public class I18nCheckDemo {
    public static void main(String[] args) throws Exception {
        LoggerFactory.useStdOutLogger();
        var messages = I18nUtils.initI18n("labels");
        messages.checkDifference("fr");
        System.out.println(messages.getMessage("cancel", null, Locale.FRENCH));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=I18nCheckDemo
```

## Output {#result}

```text
Logging initialized using 'class net.hasor.cobble.logging.stdout.StdOutImpl' adapter.
I18N: labels_fr.properties not exist cancel entry.
Cancel
```

The warning identifies the missing `cancel` key. A normal lookup still displays `Cancel` from the base file. Add `cancel=Annuler` to the French file and rerun. The warning disappears and the last line becomes `Annuler`.

## What the check covers {#coverage}

The comparison starts from the base keys. The empty `save=` entry still exists and `extra` occurs only in the translation. Neither triggers a warning. The method returns `void` and only logs missing keys. For a CI gate, add explicit assertions for missing keys, empty values and placeholder consistency.

## Method reference {#api}

### Bundle differences {#api-bundle-differences}

Compare translations with a base bundle. Review argument positions and meaning separately from missing or empty values.

`net.hasor.cobble.i18n.I18nUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `I18nUtils.checkDifference(String)` | `localName` | `void` |

## Related guides {#related}

- [Resource files](i18n-files.md)
- [Switching locales](i18n-locale.md)
