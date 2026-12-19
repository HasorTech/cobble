---
slug: /guides/i18n-arguments
sidebar_position: 5
title: "Formatting messages with MessageFormat"
sidebar_label: "Message formatting"
description: "Format order messages with getMessage and MessageFormat. Reorder numbered placeholders in English and Chinese without changing the Java argument array."
keywords: ["Cobble", "Java 17", "Internationalization (I18n)", "Message formatting", "cobble-lang", "I18nUtils", "MessageFormat", "getMessage", "Object[]"]
---

The order ID and customer name can appear in different positions. Assign `{0}` to the ID and `{1}` to the name, then let each translation choose the order.

## Run the example {#example}

Create the following UTF-8 file at `src/main/resources/labels.properties`.

```properties
order=Order {0} for {1}
```

Create the following UTF-8 file at `src/main/resources/labels_zh_CN.properties`.

```properties
order={1} 的订单 {0}
```

Save as `src/main/java/I18nArgumentsDemo.java`.

```java
import java.util.Locale;
import net.hasor.cobble.i18n.I18nUtils;

public class I18nArgumentsDemo {
    public static void main(String[] args) throws Exception {
        var messages = I18nUtils.initI18n("labels");
        Object[] values = {"A42", "Ada"};
        System.out.println(messages.getMessage("order", values, Locale.US));
        System.out.println(messages.getMessage("order", values, Locale.CHINA));
        System.out.println(messages.getMessage("order", new Object[0], Locale.US));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=I18nArgumentsDemo
```

## Output {#result}

```text
Order A42 for Ada
Ada 的订单 A42
Order {0} for {1}
```

The same array puts the ID first in English and the name first in Chinese. The last call passes an empty array and leaves the numbered placeholders intact.

## Pattern rules {#patterns}

Indexes start at zero. With a nonempty argument array, Java `MessageFormat` interprets the pattern. Double a literal apostrophe in that pattern. Translations may reorder indexes while preserving their meanings.

## Method reference {#api}

### Template arguments {#api-template-arguments}

Select a template by locale and key. Supply positional arguments in the order implied by placeholder indices. Omitting the locale uses the instance default.

`net.hasor.cobble.i18n.I18nUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `I18nUtils.getMessage(String)` | `code` | `String` |
| `I18nUtils.getMessage(String, Object[])` | `code, args` | `String` |
| `I18nUtils.getMessage(String, Object[], Locale)` | `code, args, locale` | `String` |
| `I18nUtils.getMessage(String, Object[], String)` | `code, args, i18nLocal` | `String` |

## Related guides {#related}

- [Variable substitution](i18n-variables.md)
- [Switching locales](i18n-locale.md)
