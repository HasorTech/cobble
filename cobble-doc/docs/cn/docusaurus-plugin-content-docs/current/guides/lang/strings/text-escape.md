---
slug: /guides/text-escape
sidebar_position: 24
title: "转义特殊字符 · StringEscapeUtils"
sidebar_label: "转义特殊字符"
description: "Cobble StringEscapeUtils · 写入 XML 文本节点前，escapeXml10 会处理尖括号和 & 符号。JSON 使用另一套规则，按输出格式选择转义方法。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "转义特殊字符", "cobble-lang", "StringEscapeUtils", "escapeXml10", "unescapeXml", "escapeJson", "文本往返", "StringUtils", "escapeEncode", "escapeDecode", "各格式的转义边界"]
---

## 运行示例 {#example}

保存为 `src/main/java/TextEscapeDemo.java`。

```java
import net.hasor.cobble.text.StringEscapeUtils;

public class TextEscapeDemo {
    public static void main(String[] args) throws Exception {
        String s = "A&B <x>";
        String escaped = StringEscapeUtils.escapeXml10(s);
        System.out.println(escaped);
        System.out.println(StringEscapeUtils.unescapeXml(escaped));
        System.out.println(StringEscapeUtils.escapeJson(s));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TextEscapeDemo
```

## 结果说明 {#result}

```text
A&amp;B &lt;x&gt;
A&B <x>
A&B <x>
```

JSON 使用另一套规则，按输出格式选择转义方法。

## 文本往返 {#escape-label}

对包含换行和引号的文本做一次往返，检查解码结果是否与输入相同。

保存为 `src/main/java/EscapeLabel.java`。

```java
import net.hasor.cobble.StringUtils;

public class EscapeLabel {
    public static void main(String[] args) throws Exception {
        String raw = "a\n\"b";
        String encoded = StringUtils.escapeEncode(raw);
        System.out.println(StringUtils.escapeDecode(encoded).equals(raw));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=EscapeLabel
```

```text
true
```

## 各格式的转义边界 {#language-escapes}

比较同一段文本在 Java、脚本、HTML 和 XML 中的表示。各格式使用对应的反转义函数。

保存为 `src/main/java/LanguageEscapes.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.text.StringEscapeUtils;

public class LanguageEscapes {
    public static void main(String[] args) throws Exception {
        String s = "<a>\"&'";
        System.out.println(Arrays.asList(
                StringEscapeUtils.escapeJava(s),
                StringEscapeUtils.unescapeJava(StringEscapeUtils.escapeJava(s)).equals(s)));
        System.out.println(Arrays.asList(
                StringEscapeUtils.escapeEcmaScript(s),
                StringEscapeUtils.unescapeEcmaScript(StringEscapeUtils.escapeEcmaScript(s)).equals(s)));
        System.out.println(Arrays.asList(
                StringEscapeUtils.escapeHtml3(s),
                StringEscapeUtils.unescapeHtml3(StringEscapeUtils.escapeHtml3(s)).equals(s)));
        System.out.println(Arrays.asList(
                StringEscapeUtils.escapeHtml4(s),
                StringEscapeUtils.unescapeHtml4(StringEscapeUtils.escapeHtml4(s)).equals(s)));
        System.out.println(Arrays.asList(
                StringEscapeUtils.escapeXml11(s), StringEscapeUtils.unescapeJson("a\\tb").length()));
        System.out.println(Arrays.asList(
                StringEscapeUtils.escapeXSI("a b"),
                StringEscapeUtils.unescapeXSI(StringEscapeUtils.escapeXSI("a b"))));
        System.out.println(StringEscapeUtils.builder(StringEscapeUtils.ESCAPE_JAVA).append("id=").escape(s).toString());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LanguageEscapes
```

```text
[<a>\"&', true]
[<a>\"&\', true]
[&lt;a&gt;&quot;&amp;', true]
[&lt;a&gt;&quot;&amp;', true]
[&lt;a&gt;&quot;&amp;&apos;, 3]
[a\ b, a b]
id=<a>\"&'
```

## 方法参考 {#api}

### 目标语法 {#api-target-syntax}

选择与输出位置对应的编码方法。XML 1.0 和 1.1 可接受的字符范围不同。Builder 可以交替追加普通内容和需要转义的片段。

<details>
<summary>StringEscapeUtils 的 16 个方法签名</summary>

`net.hasor.cobble.text.StringEscapeUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringEscapeUtils.builder(CharSequenceTranslator)` | `translator` | `Builder` |
| `StringEscapeUtils.escapeEcmaScript(String)` | `input` | `String` |
| `StringEscapeUtils.escapeHtml3(String)` | `input` | `String` |
| `StringEscapeUtils.escapeHtml4(String)` | `input` | `String` |
| `StringEscapeUtils.escapeJava(String)` | `input` | `String` |
| `StringEscapeUtils.escapeJson(String)` | `input` | `String` |
| `StringEscapeUtils.escapeXml10(String)` | `input` | `String` |
| `StringEscapeUtils.escapeXml11(String)` | `input` | `String` |
| `StringEscapeUtils.escapeXSI(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeEcmaScript(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeHtml3(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeHtml4(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeJava(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeJson(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeXml(String)` | `input` | `String` |
| `StringEscapeUtils.unescapeXSI(String)` | `input` | `String` |

</details>

`net.hasor.cobble.text.StringEscapeUtils.Builder`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringEscapeUtils.Builder.append(String)` | `input` | `Builder` |
| `StringEscapeUtils.Builder.escape(String)` | `input` | `Builder` |
| `StringEscapeUtils.Builder.toString()` | — | `String` |

### 转义器组合 {#api-composing-translators}

查表转换器按规则替换字符，聚合转换器把多个策略组合起来。传入 Writer 可以直接写出结果。quote 会为文本加上引号。

`net.hasor.cobble.StringUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `StringUtils.escapeDecode(String)` | `s` | `String` |
| `StringUtils.escapeEncode(String)` | `s` | `String` |
| `StringUtils.quote(String)` | `input` | `String` |
| `StringUtils.quote(Appendable, String)` | `buffer, input` | `void` |
| `StringUtils.toString(Object)` | `object` | `String` |

`net.hasor.cobble.text.CharSequenceTranslator`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CharSequenceTranslator.hex(int)` | `codepoint` | `String` |
| `CharSequenceTranslator.translate(CharSequence)` | `input` | `String` |
| `CharSequenceTranslator.translate(CharSequence, Writer)` | `input, out` | `void` |
| `CharSequenceTranslator.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |
| `CharSequenceTranslator.with(CharSequenceTranslator...)` | `translators` | `CharSequenceTranslator` |

`net.hasor.cobble.text.ThreadLocalCoders`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ThreadLocalCoders.decoderFor(Object)` | `name` | `CharsetDecoder` |
| `ThreadLocalCoders.encoderFor(Object)` | `name` | `CharsetEncoder` |

`net.hasor.cobble.text.AggregateTranslator`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AggregateTranslator.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.LookupTranslator`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `LookupTranslator.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

## 延伸阅读 {#related}

- [写出 XML](../xml/xml-write.md)
- [国际化快速入门](../i18n/i18n.md)
- [判断空白字符串](strings.md)
