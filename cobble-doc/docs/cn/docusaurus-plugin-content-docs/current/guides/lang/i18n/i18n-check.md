---
slug: /guides/i18n-check
sidebar_position: 8
title: "完整性检查 · checkDifference"
sidebar_label: "完整性检查"
description: "用 I18nUtils.checkDifference 比较基础文件和目标语言文件，复现漏译警告，区分缺失键、空译文和多余键，了解检查范围。"
keywords: ["Cobble", "Java 17", "国际化 (I18n)", "完整性检查", "cobble-lang", "I18nUtils", "checkDifference", "LoggerFactory", "properties"]
---

按钮显示了英语文字，可能是法语文件漏了一个键。用 `checkDifference("fr")` 直接对照文件中的键，可以查到被运行时回退掩盖的漏译。

## 运行示例 {#example}

将两个文件都放在类路径下。传给 `checkDifference` 的是语言后缀 `fr`。为便于观察警告，示例在初始化前开启控制台日志。

以 UTF-8 编码创建 `src/main/resources/labels.properties`。

```properties
save=Save
cancel=Cancel
```

以 UTF-8 编码创建 `src/main/resources/labels_fr.properties`。

```properties
save=
extra=More
```

保存为 `src/main/java/I18nCheckDemo.java`。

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

## 结果说明 {#result}

```text
Logging initialized using 'class net.hasor.cobble.logging.stdout.StdOutImpl' adapter.
I18N: labels_fr.properties not exist cancel entry.
Cancel
```

日志指出法语文件缺少 `cancel`。最后一行仍然显示 `Cancel`，因为普通查询会回退到基础文件。补上 `cancel=Annuler` 后重新运行，警告消失，最后一行变成 `Annuler`。

## 检查范围 {#coverage}

检查以基础文件为准，只报告目标文件缺少的键。示例中 `save=` 的值为空，但键存在；`extra` 只在译文中出现，两者都不会触发警告。该方法返回 `void`，缺键只写日志。用于持续集成时，需另行断言缺键、空值和占位符是否符合要求。

## 方法参考 {#api}

### 差异检查 {#api-bundle-differences}

指定基准资源后对照目标译文。检查缺失键和空值之外，还要人工确认参数位置与实际语言含义。

`net.hasor.cobble.i18n.I18nUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `I18nUtils.checkDifference(String)` | `localName` | `void` |

## 延伸阅读 {#related}

- [资源文件](i18n-files.md)
- [语言切换](i18n-locale.md)
