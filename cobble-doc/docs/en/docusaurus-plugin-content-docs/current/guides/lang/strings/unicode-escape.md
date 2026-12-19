---
slug: /guides/unicode-escape
sidebar_position: 26
title: "Escape selected code points · JavaUnicodeEscaper"
sidebar_label: "Escape selected code points"
description: "Choose which code points require Java Unicode escaping. Keep printable ASCII unchanged while representing characters outside that range with escape sequences."
keywords: ["Cobble", "Java 17", "cobble-lang", "Strings", "Escape selected code points", "JavaUnicodeEscaper", "outsideOf", "translate", "Escaping code point ranges", "CharSequenceTranslator", "hex", "above", "Composing decoders"]
---

## Run the example {#example}

Save as `src/main/java/UnicodeEscapeGuide.java`.

```java
import net.hasor.cobble.text.JavaUnicodeEscaper;

public class UnicodeEscapeGuide {
    public static void main(String[] args) throws Exception {
        var escaper = JavaUnicodeEscaper.outsideOf(32, 126);
        System.out.println(escaper.translate("Aé"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=UnicodeEscapeGuide
```

## Output {#result}

```text
A\u00E9
```

## Escaping code point ranges {#code-ranges}

Select code points above, below, inside and outside a range. Compare Unicode escapes with numeric entities.

Save as `src/main/java/CodeRanges.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.text.CharSequenceTranslator;
import net.hasor.cobble.text.JavaUnicodeEscaper;
import net.hasor.cobble.text.NumericEntityEscaper;
import net.hasor.cobble.text.UnicodeEscaper;

public class CodeRanges {
    public static void main(String[] args) throws Exception {
        String s = "Azé";
        System.out.println(CharSequenceTranslator.hex('é'));
        System.out.println(Arrays.asList(
                UnicodeEscaper.above(127).translate(s), UnicodeEscaper.below(97).translate(s)));
        System.out.println(Arrays.asList(
                UnicodeEscaper.between(65, 90).translate(s), UnicodeEscaper.outsideOf(65, 90).translate(s)));
        System.out.println(Arrays.asList(
                JavaUnicodeEscaper.above(127).translate(s), JavaUnicodeEscaper.below(97).translate(s)));
        System.out.println(JavaUnicodeEscaper.between(65, 90).translate(s));
        System.out.println(Arrays.asList(
                NumericEntityEscaper.above(127).translate(s), NumericEntityEscaper.below(97).translate(s)));
        System.out.println(Arrays.asList(
                NumericEntityEscaper.between(65, 90).translate(s), NumericEntityEscaper.outsideOf(65,
                90).translate(s)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CodeRanges
```

```text
E9
[Az\u00E9, \u0041zé]
[\u0041zé, A\u007A\u00E9]
[Az\u00E9, \u0041zé]
\u0041zé
[Az&#233;, &#65;zé]
[&#65;zé, A&#122;&#233;]
```

## Composing decoders {#decoder-chain}

Combine aliases, numeric entities, octal and Unicode escapes. Test removal of an isolated surrogate separately.

Save as `src/main/java/DecoderChain.java`.

```java
import java.util.Map;
import net.hasor.cobble.text.EntityArrays;
import net.hasor.cobble.text.LookupTranslator;
import net.hasor.cobble.text.NumericEntityUnescaper;
import net.hasor.cobble.text.OctalUnescaper;
import net.hasor.cobble.text.UnicodeUnescaper;
import net.hasor.cobble.text.UnicodeUnpairedSurrogateRemover;

public class DecoderChain {
    public static void main(String[] args) throws Exception {
        Map<CharSequence, CharSequence> aliases = Map.of("&x;", "X");
        var lookup = new LookupTranslator(aliases);
        var numeric = new NumericEntityUnescaper();
        System.out.println(numeric.isSet(NumericEntityUnescaper.OPTION.semiColonRequired));
        var chain = lookup.with(numeric, new OctalUnescaper(), new UnicodeUnescaper());
        System.out.println(chain.translate("&x;&#65;\\102\\u0043"));
        System.out.println(EntityArrays.invert(aliases).get("X"));
        System.out.println(new UnicodeUnpairedSurrogateRemover().translate("a" + (char) 0xd800 + "b"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DecoderChain
```

```text
true
XABC
&x;
ab
```

## Method reference {#api}

### Code point ranges {#api-code-point-ranges}

Use above, below, between and outsideOf to select a range. Java Unicode, octal escapes and numeric entities use distinct syntaxes.

`net.hasor.cobble.text.NumericEntityEscaper`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumericEntityEscaper.above(int)` | `codepoint` | `NumericEntityEscaper` |
| `NumericEntityEscaper.below(int)` | `codepoint` | `NumericEntityEscaper` |
| `NumericEntityEscaper.between(int, int)` | `codepointLow, codepointHigh` | `NumericEntityEscaper` |
| `NumericEntityEscaper.outsideOf(int, int)` | `codepointLow, codepointHigh` | `NumericEntityEscaper` |
| `NumericEntityEscaper.translate(int, Writer)` | `codepoint, out` | `boolean` |

`net.hasor.cobble.text.UnicodeEscaper`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `UnicodeEscaper.above(int)` | `codepoint` | `UnicodeEscaper` |
| `UnicodeEscaper.below(int)` | `codepoint` | `UnicodeEscaper` |
| `UnicodeEscaper.between(int, int)` | `codepointLow, codepointHigh` | `UnicodeEscaper` |
| `UnicodeEscaper.outsideOf(int, int)` | `codepointLow, codepointHigh` | `UnicodeEscaper` |
| `UnicodeEscaper.translate(int, Writer)` | `codepoint, out` | `boolean` |

`net.hasor.cobble.text.JavaUnicodeEscaper`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JavaUnicodeEscaper.above(int)` | `codepoint` | `JavaUnicodeEscaper` |
| `JavaUnicodeEscaper.below(int)` | `codepoint` | `JavaUnicodeEscaper` |
| `JavaUnicodeEscaper.between(int, int)` | `codepointLow, codepointHigh` | `JavaUnicodeEscaper` |
| `JavaUnicodeEscaper.outsideOf(int, int)` | `codepointLow, codepointHigh` | `JavaUnicodeEscaper` |

`net.hasor.cobble.text.CodePointTranslator`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CodePointTranslator.translate(int, Writer)` | `codepoint, out` | `boolean` |
| `CodePointTranslator.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.NumericEntityUnescaper`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumericEntityUnescaper.isSet(OPTION)` | `option` | `boolean` |
| `NumericEntityUnescaper.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.EntityArrays`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EntityArrays.invert(Map<CharSequence, CharSequence>)` | `map` | `Map<CharSequence, CharSequence>` |

`net.hasor.cobble.text.OctalUnescaper`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `OctalUnescaper.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.UnicodeUnescaper`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `UnicodeUnescaper.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.UnicodeUnpairedSurrogateRemover`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `UnicodeUnpairedSurrogateRemover.translate(int, Writer)` | `codepoint, out` | `boolean` |

## Related guides {#related}

- [Escape CSV fields](csv-escape.md)
- [Strings](index.md)
