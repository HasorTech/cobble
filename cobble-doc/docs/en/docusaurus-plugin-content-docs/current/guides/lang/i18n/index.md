---
slug: /category/i18n
sidebar_position: 14
title: "Internationalization (I18n)"
sidebar_label: "Internationalization (I18n)"
description: "Use I18nUtils to load localized messages, choose a default locale, substitute arguments and check translation coverage."
keywords: ["Cobble", "Java", "Internationalization (I18n)", "I18nUtils", "I18nResource", "MessageFormat", "I18nUtils.I18nMessageSource"]
omitLead: true
---

I18nUtils manages localized messages. Application code uses a stable key while language resources define the wording and argument order. Translations can come from bundled files or an existing dictionary.

## Classes and usage {#usage}

- `I18nUtils` — Load base and regional bundles and look up templates by key. [Quick start](i18n.md) · [Resource names](i18n-files.md#file-names)
- `I18nResource` — Declare message resources on a class. [Annotation-based loading](i18n-resource.md) · [Class loader](i18n-resource.md#class-loader)
- `I18nUtils` — Select a default locale or override it for one lookup. [Locale selection](i18n-locale.md#locale-scope)
- `I18nUtils` — Format messages with positional arguments and shared variables. [Message formatting](i18n-arguments.md#patterns) · [Variable substitution](i18n-variables.md)
- `I18nUtils.I18nMessageSource` — Use an external dictionary with custom locale lookup. [Custom message sources](i18n-source.md) · [Lookup keys](i18n-source.md#lookup-key)
- `I18nUtils` — Identify missing, blank and extra translations. [Translation checks](i18n-check.md#coverage)
