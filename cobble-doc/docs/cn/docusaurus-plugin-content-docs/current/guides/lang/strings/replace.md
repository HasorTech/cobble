---
slug: /guides/replace
sidebar_position: 22
title: "批量替换文本 · StringUtils"
sidebar_label: "批量替换文本"
description: "Cobble StringUtils · 只改第一次命中用 replaceOnce。replaceEach 按数组下标配对规则，在同一轮中生成的 B 不会再变成 C。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "批量替换文本", "cobble-lang", "StringUtils", "replaceOnce", "replaceEach", "替换次序", "replaceChars", "replace"]
---

## 运行示例 {#example}

保存为 `src/main/java/ReplaceDemo.java`。

```java
import net.hasor.cobble.StringUtils;

public class ReplaceDemo {
    public static void main(String[] args) throws Exception {
        String s = "A A B";
        System.out.println(StringUtils.replaceOnce(s, "A", "X"));
        System.out.println(StringUtils.replaceEach(s, new String[]{"A", "B"}, new String[]{"B", "C"}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReplaceDemo
```

## 结果说明 {#result}

```text
X A B
B B C
```

replaceEach 按数组下标配对规则，在同一轮中生成的 B 不会再变成 C。

## 替换次序 {#rewrite-labels}

逐字符替换适合统一路径，整串替换适合改名。循环替换要保证规则最终停止。

保存为 `src/main/java/RewriteLabels.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.StringUtils;

public class RewriteLabels {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                StringUtils.replaceChars("a.b", '.', '/'), StringUtils.replace("old.id", "old", "new")));
        System.out.println(StringUtils.replaceEachRepeatedly("v1", new String[]{"v1", "v2"}, new String[]{"v2", "v3"}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RewriteLabels
```

```text
[a/b, new.id]
v3
```

## 方法参考 {#api}

### 替换顺序 {#api-replacement-order}

replaceOnce 只处理第一次匹配。replaceEach 同轮生成的文本不再参与匹配，Repeatedly 版本会继续执行，规则之间应避免循环替换。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.replace(String, String, String)` | `text, searchString, replacement` | `String` |
| `StringUtils.replace(String, String, String, int)` | `text, searchString, replacement, max` | `String` |
| `StringUtils.replaceChars(String, String, String)` | `str, searchChars, replaceChars` | `String` |
| `StringUtils.replaceChars(String, char, char)` | `str, searchChar, replaceChar` | `String` |
| `StringUtils.replaceEach(String, String[], String[])` | `text, searchList, replacementList` | `String` |
| `StringUtils.replaceEachRepeatedly(String, String[], String[])` | `text, searchList, replacementList` | `String` |
| `StringUtils.replaceOnce(String, String, String)` | `text, searchString, replacement` | `String` |

## 延伸阅读 {#related}

- [通配符匹配](match.md)
- [判断空白字符串](strings.md)
- [判断字符类型](chars.md)
