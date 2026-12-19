---
slug: /guides/i18n-arguments
sidebar_position: 5
title: "消息格式化 · MessageFormat"
sidebar_label: "消息格式化"
description: "用 getMessage 和 MessageFormat 将订单号、用户名填入位置占位符。比较中英文模板的参数顺序，了解空参数数组的行为。"
keywords: ["Cobble", "Java 17", "国际化 (I18n)", "消息格式化", "cobble-lang", "I18nUtils", "MessageFormat", "getMessage", "Object[]"]
---

订单号和用户名的顺序随语言变化。约定 `{0}` 表示订单号，`{1}` 表示用户名，让译者在模板中决定两者出现的位置。

## 运行示例 {#example}

以 UTF-8 编码创建 `src/main/resources/labels.properties`。

```properties
order=Order {0} for {1}
```

以 UTF-8 编码创建 `src/main/resources/labels_zh_CN.properties`。

```properties
order={1} 的订单 {0}
```

保存为 `src/main/java/I18nArgumentsDemo.java`。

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

## 结果说明 {#result}

```text
Order A42 for Ada
Ada 的订单 A42
Order {0} for {1}
```

同一个数组在英语模板中先显示订单号，在中文模板中先显示用户名。最后一次传入空数组，位置标记保持原样。

## 模板规则 {#patterns}

位置下标从零开始。参数非空时使用 Java `MessageFormat`，因此模板里需要显示的单引号要写成两个连续的单引号。译文可以调整位置顺序，但不能改变各下标的含义。

## 方法参考 {#api}

### 模板参数 {#api-template-arguments}

按语言和键定位模板，位置参数应与模板下标对应。省略语言时使用实例默认语言。

`net.hasor.cobble.i18n.I18nUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `I18nUtils.getMessage(String)` | `code` | `String` |
| `I18nUtils.getMessage(String, Object[])` | `code, args` | `String` |
| `I18nUtils.getMessage(String, Object[], Locale)` | `code, args, locale` | `String` |
| `I18nUtils.getMessage(String, Object[], String)` | `code, args, i18nLocal` | `String` |

## 延伸阅读 {#related}

- [变量替换](i18n-variables.md)
- [语言切换](i18n-locale.md)
