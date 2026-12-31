---
slug: /guides/match
sidebar_position: 21
title: "通配符匹配"
description: "Cobble MatchUtils · 筛选文件名时把通配模式放在 matchWild 的第一个参数。要求以 .xml 结尾可以排除带 .bak 的备份。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "通配符匹配", "cobble-lang", "MatchUtils", "matchWild", "通配模式转换", "wildToRegex", "matches"]
---

## 运行示例 {#example}

保存为 `src/main/java/MatchDemo.java`。

```java
import net.hasor.cobble.MatchUtils;

public class MatchDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(MatchUtils.matchWild("*.xml", "app.xml"));
        System.out.println(MatchUtils.matchWild("*.xml", "app.xml.bak"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MatchDemo
```

## 结果说明 {#result}

```text
true
false
```

要求以 .xml 结尾可以排除带 .bak 的备份。

## 通配模式转换 {#wild-rules}

把一个通配模式转换成正则表达式后，用相同规则检查两个文件名。

保存为 `src/main/java/WildRules.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.MatchUtils;

public class WildRules {
    public static void main(String[] args) throws Exception {
        String pattern = MatchUtils.wildToRegex("*.java");
        System.out.println(Arrays.asList("Demo.java".matches(pattern), "Demo.txt".matches(pattern)));
        var letters = MatchUtils.compileUnicodePattern("\\p{Letter}+\\.java");
        System.out.println(letters.matcher("订单.java").matches());
        System.out.println(letters.matcher("Demo2.java").matches());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WildRules
```

```text
[true, false]
true
false
```

`*.java` 只限定扩展名。`compileUnicodePattern` 支持 `\p{Letter}`，可将文件名限定为 Unicode 字母。汉字符合条件，数字不符合。

## 方法参考 {#api}

### 匹配和转换 {#api-matching-and-translation}

matchWild 直接判断是否匹配，模式放在前面。需要将相同规则交给正则接口时才使用 wildToRegex。

`net.hasor.cobble.MatchUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `MatchUtils.compileUnicodePattern(String)` | `expression` | `Pattern` |
| `MatchUtils.matchWild(String, String)` | `pattern, str` | `boolean` |
| `MatchUtils.wildToRegex(String)` | `wild` | `String` |
| `MatchUtils.wildToRegex(String, String, MatchTypeEnum)` | `pattern, str, matchType` | `boolean` |

## 延伸阅读 {#related}

- [批量替换文本](replace.md)
- [判断空白](strings.md)
- [判断字符类型](chars.md)
