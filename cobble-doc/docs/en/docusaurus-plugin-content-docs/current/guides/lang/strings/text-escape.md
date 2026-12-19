---
slug: /guides/text-escape
sidebar_position: 24
title: "Escape special characters · StringEscapeUtils"
sidebar_label: "Escape special characters"
description: "Cobble StringEscapeUtils · Escape angle brackets and ampersands with escapeXml10 for XML text. JSON uses different rules, so select the encoder for the destination format."
keywords: ["Cobble", "Java 17", "Basic utilities", "Strings", "Escape special characters", "cobble-lang", "StringEscapeUtils", "escapeXml10", "unescapeXml", "escapeJson", "Text round trip", "StringUtils", "escapeEncode", "escapeDecode", "Escaping by target format"]
---

## Run the example {#example}

Save the class as `src/main/java/TextEscapeDemo.java`.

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

## Reading the result {#result}

```text
A&amp;B &lt;x&gt;
A&B <x>
A&B <x>
```

JSON uses different rules, so select the encoder for the destination format.

## Text round trip {#escape-label}

Round-trip a line break and a quote and compare the decoded text to the input.

Save as `src/main/java/EscapeLabel.java`.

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

## Escaping by target format {#language-escapes}

Compare Java, script, HTML and XML representations of the same text. Decode each with its matching function.

Save as `src/main/java/LanguageEscapes.java`.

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

## Method reference {#api}

### Target syntax {#api-target-syntax}

Select the output syntax. XML 1.0 and 1.1 permit different character ranges. The builder combines literal output with fragments to escape.

<details>
<summary>StringEscapeUtils · 16 signatures</summary>

`net.hasor.cobble.text.StringEscapeUtils`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringEscapeUtils.Builder.append(String)` | `input` | `Builder` |
| `StringEscapeUtils.Builder.escape(String)` | `input` | `Builder` |
| `StringEscapeUtils.Builder.toString()` | — | `String` |

### Composing translators {#api-composing-translators}

Lookup translators map characters and aggregate translators combine strategies. Supply a Writer to stream the result. quote adds surrounding quotes.

`net.hasor.cobble.StringUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `StringUtils.escapeDecode(String)` | `s` | `String` |
| `StringUtils.escapeEncode(String)` | `s` | `String` |
| `StringUtils.quote(String)` | `input` | `String` |
| `StringUtils.quote(Appendable, String)` | `buffer, input` | `void` |
| `StringUtils.toString(Object)` | `object` | `String` |

`net.hasor.cobble.text.CharSequenceTranslator`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CharSequenceTranslator.hex(int)` | `codepoint` | `String` |
| `CharSequenceTranslator.translate(CharSequence)` | `input` | `String` |
| `CharSequenceTranslator.translate(CharSequence, Writer)` | `input, out` | `void` |
| `CharSequenceTranslator.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |
| `CharSequenceTranslator.with(CharSequenceTranslator...)` | `translators` | `CharSequenceTranslator` |

`net.hasor.cobble.text.ThreadLocalCoders`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ThreadLocalCoders.decoderFor(Object)` | `name` | `CharsetDecoder` |
| `ThreadLocalCoders.encoderFor(Object)` | `name` | `CharsetEncoder` |

`net.hasor.cobble.text.AggregateTranslator`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AggregateTranslator.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.LookupTranslator`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `LookupTranslator.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

## Related guides {#related}

- [Write XML](../xml/xml-write.md)
- [Getting started with I18nUtils](../i18n/i18n.md)
- [Check for blank strings](strings.md)
