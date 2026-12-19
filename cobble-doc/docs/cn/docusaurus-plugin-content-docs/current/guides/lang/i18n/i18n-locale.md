---
slug: /guides/i18n-locale
sidebar_position: 4
title: "切换消息语言 · Locale"
sidebar_label: "语言切换"
description: "比较 I18nUtils 实例默认语言和单次调用传入的 Locale，验证语言切换、缺少地区译文和消息键不存在时的返回值。"
keywords: ["Cobble", "Java 17", "国际化 (I18n)", "语言切换", "cobble-lang", "I18nUtils", "Locale", "setDefaultI18nKey", "getDefaultI18nKey", "getMessage"]
---

桌面应用可以切换整个实例的默认语言。服务端同时处理不同用户的请求时，把语言作为 `getMessage` 的参数传入，避免更改其他请求的默认值。

## 运行示例 {#example}

以 UTF-8 编码创建 `src/main/resources/labels.properties`。

```properties
save=Save
```

以 UTF-8 编码创建 `src/main/resources/labels_zh_CN.properties`。

```properties
save=保存
```

保存为 `src/main/java/I18nLocaleDemo.java`。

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

## 结果说明 {#result}

```text
zh_CN
保存
Save
保存
missing
```

`setDefaultI18nKey(Locale.CHINA)` 将实例默认值设为 `zh_CN`。显式指定 `Locale.US` 的调用读取基础文件，下一次省略语言时仍输出“保存”。两份文件都没有的键会原样返回。

## 选择语言的范围 {#locale-scope}

实例默认值只影响该实例省略语言参数的查询。临时切换时使用带 `Locale` 的重载，不需要先设置默认值再恢复。可以用 `getDefaultI18nKey()` 检查当前默认语言键。

## 方法参考 {#api}

### 语言选择 {#api-locale-selection}

默认键应用于未显式传语言的调用。使用 getLocale 和 toI18nKey 在语言对象与资源键之间转换，注意地区部分。

`net.hasor.cobble.i18n.I18nUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `I18nUtils.getDefaultI18nKey()` | — | `String` |
| `I18nUtils.getLocale(String)` | `i18nKey` | `Locale` |
| `I18nUtils.getLocale(String, String)` | `language, country` | `Locale` |
| `I18nUtils.setDefaultI18nKey(Locale)` | `defaultLocale` | `void` |
| `I18nUtils.setDefaultI18nKey(String)` | `defaultI18nKey` | `void` |
| `I18nUtils.toI18nKey(Locale)` | `locale` | `String` |
| `I18nUtils.toI18nKey(String, String)` | `language, country` | `String` |

## 延伸阅读 {#related}

- [资源文件](i18n-files.md)
- [消息格式化](i18n-arguments.md)
- [自定义消息源](i18n-source.md)
