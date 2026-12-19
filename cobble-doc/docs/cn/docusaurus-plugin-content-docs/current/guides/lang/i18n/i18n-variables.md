---
slug: /guides/i18n-variables
sidebar_position: 6
title: "消息变量替换 · I18nUtils"
sidebar_label: "变量替换"
description: "通过 addVariables 和 putVariables 定义共享命名变量，配合位置参数生成用户消息，区分实例共享值和单次调用传入的数据。"
keywords: ["Cobble", "Java 17", "国际化 (I18n)", "变量替换", "cobble-lang", "I18nUtils", "addVariables", "putVariables", "getMessage"]
---

产品名和栏目名由多个用户共用，用户名随请求变化。把前两项定义为命名变量，用户名保留在本次调用的参数数组中。

## 运行示例 {#example}

以 UTF-8 编码创建 `src/main/resources/labels.properties`。

```properties
welcome=${product} / ${area} / {0}
```

保存为 `src/main/java/I18nVariablesDemo.java`。

```java
import java.util.Map;
import net.hasor.cobble.i18n.I18nUtils;

public class I18nVariablesDemo {
    public static void main(String[] args) throws Exception {
        var messages = I18nUtils.initI18n("labels");
        messages.addVariables("product", "Cobble");
        messages.putVariables(Map.of("area", "Docs"));
        System.out.println(messages.getMessage("welcome", new Object[]{"Ada"}));
        System.out.println(messages.getMessage("welcome", new Object[]{"Bo"}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=I18nVariablesDemo
```

## 结果说明 {#result}

```text
Cobble / Docs / Ada
Cobble / Docs / Bo
```

先替换 `${product}` 和 `${area}`，再把本次传入的用户名填入 `{0}`。连续调用时，只有用户名改变。

## 变量的作用范围 {#variable-scope}

`addVariables` 写入一个变量，`putVariables` 一次写入多个。两者都修改当前实例的内置变量表。若构造时传入了外部变量查询函数，应在外部维护数据，调用这两个写入方法会抛出 `UnsupportedOperationException`。

## 方法参考 {#api}

### 共享数据 {#api-shared-values}

共享变量属于消息实例。只在本次请求有效的值应放进调用参数，避免影响下一次格式化。

`net.hasor.cobble.i18n.I18nUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `I18nUtils.addVariables(String, String)` | `varName, varValue` | `void` |
| `I18nUtils.putVariables(Map<String, String>)` | `variables` | `void` |

## 延伸阅读 {#related}

- [消息格式化](i18n-arguments.md)
- [自定义消息源](i18n-source.md)
