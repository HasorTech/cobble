---
slug: /guides/i18n-locale
sidebar_position: 4
title: "Switching locales with I18nUtils"
sidebar_label: "Switching locales"
description: "Switch the default locale of an I18nUtils instance and override it for one lookup. Check fallback behavior for a missing translation or unknown key."
keywords: ["Cobble", "Java 17", "Internationalization (I18n)", "Switching locales", "cobble-lang", "I18nUtils", "Locale", "setDefaultI18nKey", "getDefaultI18nKey", "getMessage"]
---

A desktop application can change the default for an entire instance. In a shared service, pass the request locale to `getMessage` so other requests keep their own language.

## Run the example {#example}

Create the following UTF-8 file at `src/main/resources/labels.properties`.

```properties
save=Save
```

Create the following UTF-8 file at `src/main/resources/labels_zh_CN.properties`.

```properties
save=保存
```

Save as `src/main/java/I18nLocaleDemo.java`.

```java
import java.util.Locale;
import net.hasor.cobble.i18n.I18nUtils;

public class I18nLocaleDemo {
    public static void main(String[] args) throws Exception {
        var messages = I18nUtils.initI18n("labels");
        messages.setDefaultI18nKey(Locale.CHINA);
        System.out.println(messages.getDefaultI18nKey());
        System.out.println(messages.getMessage("save"));
        System.out.println(messages.getMessage("save", null, Locale.US));
        System.out.println(messages.getMessage("save"));
        System.out.println(messages.getMessage("missing"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=I18nLocaleDemo
```

## Output {#result}

```text
zh_CN
保存
Save
保存
missing
```

The instance defaults to `zh_CN`. Passing `Locale.US` selects the base text for one call. The next call still uses Chinese. A key absent from both files is returned verbatim.

## Locale scope {#locale-scope}

The instance default applies to lookups that omit the locale. For a temporary switch, use the `Locale` overload without changing and restoring the default. Inspect it with `getDefaultI18nKey()`.

## Method reference {#api}

### Locale selection {#api-locale-selection}

The default key applies when no locale is supplied. Convert between Locale and resource keys with getLocale and toI18nKey, preserving regional distinctions when required.

`net.hasor.cobble.i18n.I18nUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `I18nUtils.getDefaultI18nKey()` | — | `String` |
| `I18nUtils.getLocale(String)` | `i18nKey` | `Locale` |
| `I18nUtils.getLocale(String, String)` | `language, country` | `Locale` |
| `I18nUtils.setDefaultI18nKey(Locale)` | `defaultLocale` | `void` |
| `I18nUtils.setDefaultI18nKey(String)` | `defaultI18nKey` | `void` |
| `I18nUtils.toI18nKey(Locale)` | `locale` | `String` |
| `I18nUtils.toI18nKey(String, String)` | `language, country` | `String` |

## Related guides {#related}

- [Resource files](i18n-files.md)
- [Message formatting](i18n-arguments.md)
- [Custom message sources](i18n-source.md)
