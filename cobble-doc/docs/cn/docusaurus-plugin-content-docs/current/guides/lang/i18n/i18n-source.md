---
slug: /guides/i18n-source
sidebar_position: 7
title: "自定义消息源 · I18nMessageSource"
sidebar_label: "自定义消息源"
description: "实现 I18nUtils.I18nMessageSource 从已有词典获取译文，按语言选择内容，处理缺失消息，并了解自定义消息源的资源加载限制。"
keywords: ["Cobble", "Java 17", "国际化 (I18n)", "自定义消息源", "cobble-lang", "I18nUtils", "I18nMessageSource", "getLanguage", "getMessage", "按区域查模板", "getLocale"]
---

已有业务词典时，可以实现 `I18nUtils.I18nMessageSource`。回调接收消息键、参数数组和语言，返回对应的消息模板。

## 运行示例 {#example}

保存为 `src/main/java/I18nSourceDemo.java`。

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

## 结果说明 {#result}

```text
Enregistrer
Save
cancel
```

词典只收录了 `save`。查找 `cancel` 时回调返回 null，最终显示消息键本身。需要显示兜底文字时，可由回调直接返回默认模板。

## 选择查询键 {#lookup-key}

示例用 `getLanguage()` 让同一语言的不同地区共用译文。需要区分地区时可以用 `I18nUtils.toI18nKey(locale)`。使用外部消息源的实例不能再加载内置 Properties 词典，需要混合查询时应在回调里安排顺序。

## 按区域查模板 {#locale-lookup}

先创建区域，再用语言和国家组成的键回查缓存。直接调用消息源时，调用方传入完整区域。

保存为 `src/main/java/LocaleLookup.java`。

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

## 方法参考 {#api}

### 词典回调 {#api-dictionary-callback}

回调根据语言和消息键返回模板。返回 null 时要明确调用方希望保留原键还是提供默认文案。

`net.hasor.cobble.i18n.I18nUtils.I18nMessageSource`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `I18nUtils.I18nMessageSource.getMessage(String, Object[], Locale)` | `code, args, locale` | `String` |

## 延伸阅读 {#related}

- [注解加载](i18n-resource.md)
- [变量替换](i18n-variables.md)
