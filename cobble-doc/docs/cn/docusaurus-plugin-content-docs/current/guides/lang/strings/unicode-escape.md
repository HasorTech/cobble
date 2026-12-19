---
slug: /guides/unicode-escape
sidebar_position: 26
title: "按码点转义 · JavaUnicodeEscaper"
sidebar_label: "按码点转义"
description: "JavaUnicodeEscaper 可以限定需要转义的码点范围。示例保留 ASCII 可打印字符，只把范围之外的字符写成 Java Unicode 转义。"
keywords: ["Cobble", "Java 17", "cobble-lang", "字符串", "按码点转义", "JavaUnicodeEscaper", "outsideOf", "translate", "按码点范围转义", "CharSequenceTranslator", "hex", "above", "组合解码器"]
---

## 运行示例 {#example}

保存为 `src/main/java/UnicodeEscapeGuide.java`。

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

## 运行结果 {#result}

```text
A\u00E9
```

## 按码点范围转义 {#code-ranges}

分别选择阈值以上、以下、闭区间内和区间外的码点。对照 Unicode 转义和数字实体的输出。

保存为 `src/main/java/CodeRanges.java`。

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

## 组合解码器 {#decoder-chain}

依次处理自定义别名、数字实体、八进制和 Unicode 转义。最后单独检查孤立代理项的清理效果。

保存为 `src/main/java/DecoderChain.java`。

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

## 方法参考 {#api}

### 码点范围 {#api-code-point-ranges}

above、below、between 和 outsideOf 用于选择转换范围。Java Unicode、八进制和数字实体各有独立语法，按目标格式选择对应转换器。

`net.hasor.cobble.text.NumericEntityEscaper`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumericEntityEscaper.above(int)` | `codepoint` | `NumericEntityEscaper` |
| `NumericEntityEscaper.below(int)` | `codepoint` | `NumericEntityEscaper` |
| `NumericEntityEscaper.between(int, int)` | `codepointLow, codepointHigh` | `NumericEntityEscaper` |
| `NumericEntityEscaper.outsideOf(int, int)` | `codepointLow, codepointHigh` | `NumericEntityEscaper` |
| `NumericEntityEscaper.translate(int, Writer)` | `codepoint, out` | `boolean` |

`net.hasor.cobble.text.UnicodeEscaper`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `UnicodeEscaper.above(int)` | `codepoint` | `UnicodeEscaper` |
| `UnicodeEscaper.below(int)` | `codepoint` | `UnicodeEscaper` |
| `UnicodeEscaper.between(int, int)` | `codepointLow, codepointHigh` | `UnicodeEscaper` |
| `UnicodeEscaper.outsideOf(int, int)` | `codepointLow, codepointHigh` | `UnicodeEscaper` |
| `UnicodeEscaper.translate(int, Writer)` | `codepoint, out` | `boolean` |

`net.hasor.cobble.text.JavaUnicodeEscaper`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JavaUnicodeEscaper.above(int)` | `codepoint` | `JavaUnicodeEscaper` |
| `JavaUnicodeEscaper.below(int)` | `codepoint` | `JavaUnicodeEscaper` |
| `JavaUnicodeEscaper.between(int, int)` | `codepointLow, codepointHigh` | `JavaUnicodeEscaper` |
| `JavaUnicodeEscaper.outsideOf(int, int)` | `codepointLow, codepointHigh` | `JavaUnicodeEscaper` |

`net.hasor.cobble.text.CodePointTranslator`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CodePointTranslator.translate(int, Writer)` | `codepoint, out` | `boolean` |
| `CodePointTranslator.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.NumericEntityUnescaper`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `NumericEntityUnescaper.isSet(OPTION)` | `option` | `boolean` |
| `NumericEntityUnescaper.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.EntityArrays`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `EntityArrays.invert(Map<CharSequence, CharSequence>)` | `map` | `Map<CharSequence, CharSequence>` |

`net.hasor.cobble.text.OctalUnescaper`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `OctalUnescaper.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.UnicodeUnescaper`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `UnicodeUnescaper.translate(CharSequence, int, Writer)` | `input, index, out` | `int` |

`net.hasor.cobble.text.UnicodeUnpairedSurrogateRemover`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `UnicodeUnpairedSurrogateRemover.translate(int, Writer)` | `codepoint, out` | `boolean` |

## 延伸阅读 {#related}

- [CSV 字段转义](csv-escape.md)
- [字符串](index.md)
