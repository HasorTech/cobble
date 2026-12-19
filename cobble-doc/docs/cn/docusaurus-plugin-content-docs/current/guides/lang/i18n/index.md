---
slug: /category/i18n
sidebar_position: 14
title: "国际化 (I18n)"
sidebar_label: "国际化 (I18n)"
description: "使用 I18nUtils 读取多语言消息，配置资源来源和默认语言，替换参数并检查翻译是否完整。"
keywords: ["Cobble", "Java", "国际化 (I18n)", "I18nUtils", "I18nResource", "MessageFormat", "I18nUtils.I18nMessageSource"]
omitLead: true
---

I18nUtils 负责管理应用中的多语言消息。业务代码用固定的消息键取文案，语言资源决定显示的文字和参数顺序。译文可以来自随应用发布的文件，也可以来自已有词典。

## 工具类和用法 {#usage}

- `I18nUtils` — 加载基础资源和地区译文，按消息键查找模板。[快速入门](i18n.md) · [资源命名](i18n-files.md#file-names)
- `I18nResource` — 在类上声明资源名称和加载方式。[注解加载](i18n-resource.md) · [类加载器](i18n-resource.md#class-loader)
- `I18nUtils` — 选择默认语言和单次查询使用的地区。[语言切换](i18n-locale.md#locale-scope)
- `I18nUtils` — 将位置参数和共享变量填入消息模板。[消息格式化](i18n-arguments.md#patterns) · [变量替换](i18n-variables.md)
- `I18nUtils.I18nMessageSource` — 接入外部词典并自定义语言查询规则。[自定义消息源](i18n-source.md) · [查询键](i18n-source.md#lookup-key)
- `I18nUtils` — 对比消息键，定位缺失、空白或多余的译文。[完整性检查](i18n-check.md#coverage)
