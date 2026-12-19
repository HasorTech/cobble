---
slug: /guides/i18n-files
sidebar_position: 2
title: "国际化资源文件 · Properties"
sidebar_label: "资源文件"
description: "了解 I18nUtils 如何拼接语言后缀，比较 labels_fr.properties、地区文件和基础文件的匹配顺序，排查译文未生效的问题。"
keywords: ["Cobble", "Java 17", "国际化 (I18n)", "资源文件", "cobble-lang", "I18nUtils", "toI18nKey", "properties", "Locale", "fr_FR"]
---

法国用户看到了英语按钮，尽管已经提供了法语文件。先打印 `I18nUtils.toI18nKey(locale)`，检查生成的后缀是否与文件名一致。

## 运行示例 {#example}

以 UTF-8 编码创建 `src/main/resources/labels.properties`。

```properties
save=Save
```

以 UTF-8 编码创建 `src/main/resources/labels_fr.properties`。

```properties
save=Enregistrer
```

保存为 `src/main/java/I18nFilesDemo.java`。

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

## 结果说明 {#result}

```text
fr -> Enregistrer
fr_FR -> Save
```

`Locale.FRENCH` 的后缀是 `fr`，可以命中法语文件。`Locale.FRANCE` 的后缀是 `fr_FR`。缺少地区文件时直接使用基础文本，不会继续尝试 `labels_fr.properties`。

## 文件命名规则 {#file-names}

基础名不含扩展名或语言后缀。例如把文件放在 `src/main/resources/ui/labels.properties` 时，使用 `initI18n("ui/labels")`。基础文件和译文都使用 UTF-8。更名时一并修改同组文件的基础名。

## 方法参考 {#api}

### 加载资源 {#api-resource-loading}

通过 loadResources 添加消息资源。类路径位置、基础名和语言后缀共同决定能否命中，缺失时检查实际加载结果。

`net.hasor.cobble.i18n.I18nUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `I18nUtils.getI18nSources()` | — | `Set<String>` |
| `I18nUtils.loadResources(Class<?>...)` | `i18nResources` | `void` |

## 延伸阅读 {#related}

- [注解加载](i18n-resource.md)
- [语言切换](i18n-locale.md)
- [完整性检查](i18n-check.md)
