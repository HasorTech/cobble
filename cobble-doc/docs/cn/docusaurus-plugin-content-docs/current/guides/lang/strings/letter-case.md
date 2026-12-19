---
slug: /guides/letter-case
sidebar_position: 11
title: "首字母和大小写 · StringUtils"
sidebar_label: "首字母和大小写"
description: "显示标签只需修改首字母时可以使用 capitalize。swapCase 会反转每个字母的大小写，缩写中的大写字母也会被改变。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "首字母和大小写", "StringUtils", "capitalize", "uncapitalize", "swapCase", "首字母和整串", "firstCharToUpperCase", "firstCharToLowerCase"]
---

## 运行示例 {#example}

保存为 `src/main/java/LetterCaseGuide.java`。

```java
import net.hasor.cobble.StringUtils;

public class LetterCaseGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(StringUtils.capitalize("userID"));
        System.out.println(StringUtils.uncapitalize("UserID"));
        System.out.println(StringUtils.swapCase("userID"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LetterCaseGuide
```

## 运行结果 {#result}

```text
UserID
userID
USERid
```

## 首字母和整串 {#case-forms}

对比属性名首字母转换与整串转换。混合大小写名称无法通过全大写或全小写检查。

保存为 `src/main/java/CaseForms.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class CaseForms {
    public static void main(String[] args) throws Exception {
        String name = "userName";
        System.out.println(Arrays.asList(
                StringUtils.firstCharToUpperCase(name), StringUtils.firstCharToLowerCase("UserName")));
        System.out.println(Arrays.asList(StringUtils.lowerCase(name), StringUtils.upperCase(name)));
        System.out.println(Arrays.asList(
                StringUtils.isAllLowerCase(name), StringUtils.isAllUpperCase(name)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CaseForms
```

```text
[UserName, userName]
[username, USERNAME]
[false, false]
```

## 方法参考 {#api}

### 大小写范围 {#api-scope-of-case-conversion}

首字符转换保留余下字符。全文转换如果涉及特定语言，使用带 Locale 的重载显式指定语言区域。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.capitalize(String)` | `str` | `String` |
| `StringUtils.firstCharToLowerCase(String)` | `value` | `String` |
| `StringUtils.firstCharToUpperCase(String)` | `value` | `String` |
| `StringUtils.lowerCase(String)` | `str` | `String` |
| `StringUtils.lowerCase(String, Locale)` | `str, locale` | `String` |
| `StringUtils.swapCase(String)` | `str` | `String` |
| `StringUtils.uncapitalize(String)` | `str` | `String` |
| `StringUtils.upperCase(String)` | `str` | `String` |
| `StringUtils.upperCase(String, Locale)` | `str, locale` | `String` |

## 延伸阅读 {#related}

- [转换命名风格](case.md)
- [字符串](index.md)
