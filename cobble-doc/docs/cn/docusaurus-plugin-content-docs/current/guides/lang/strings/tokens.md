---
slug: /guides/tokens
sidebar_position: 20
title: "替换模板占位符 · GenericTokenParser"
sidebar_label: "替换模板占位符"
description: "自定义模板可以用 GenericTokenParser 指定起止符。回调拿到标记内部的键，这里用问号显示缺失变量。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "替换模板占位符", "cobble-lang", "GenericTokenParser", "parse", "占位符回调", "TokenHandler"]
---

## 运行示例 {#example}

保存为 `src/main/java/TokensDemo.java`。

```java
import java.util.Map;
import net.hasor.cobble.text.token.GenericTokenParser;

public class TokensDemo {
    public static void main(String[] args) throws Exception {
        var vars = Map.of("name", "Ada");
        var parser = new GenericTokenParser(new String[]{"{{"}, "}}", (out, open, close, key) -> vars.getOrDefault(key, "?"));
        System.out.println(parser.parse("Hi {{name}} / {{role}}"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TokensDemo
```

## 结果说明 {#result}

```text
Hi Ada / ?
```

回调拿到标记内部的键，这里用问号显示缺失变量。

## 占位符回调 {#token-callback}

解析器把键传入回调，未知键可以利用原始边界还原。

保存为 `src/main/java/TokenCallback.java`。

```java
import net.hasor.cobble.text.token.GenericTokenParser;
import net.hasor.cobble.text.token.TokenHandler;

public class TokenCallback {
    public static void main(String[] args) throws Exception {
        TokenHandler handler = (out, open, close, key) -> "id".equals(key) ? "42" : open + key + close;
        var parser = new GenericTokenParser(new String[]{"{{"}, "}}", handler);
        System.out.println(parser.parse("{{id}} {{name}}"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TokenCallback
```

```text
42 {{name}}
```

## 方法参考 {#api}

### 解析回调 {#api-parser-callback}

parse 扫描模板，把起止标记之间的内容交给 handleToken。回调负责查找值和定义变量缺失时的输出。

`net.hasor.cobble.text.token.GenericTokenParser`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `GenericTokenParser.parse(String)` | `text` | `String` |

`net.hasor.cobble.text.token.TokenHandler`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TokenHandler.handleToken(StringBuilder, String, String, String)` | `hasFound, openToken, closeToken, content` | `String` |

## 延伸阅读 {#related}

- [环境变量](../../settings/environment/setting-env.md)
- [拼接字符串](join.md)
- [判断空白字符串](strings.md)
