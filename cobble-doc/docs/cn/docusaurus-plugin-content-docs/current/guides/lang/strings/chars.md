---
slug: /guides/chars
sidebar_position: 4
title: "判断字符类型 · CharUtils"
sidebar_label: "判断字符类型"
description: "Cobble CharUtils · 协议字段只接收 ASCII 数字时，用 isAsciiNumeric 排除全角数字。空格可以打印，换行属于控制字符。"
keywords: ["Cobble", "Java 17", "基础工具", "字符串", "判断字符类型", "cobble-lang", "CharUtils", "isAsciiNumeric", "isAsciiControl", "isAsciiPrintable", "字符分类和数位", "toChar", "isCharType"]
---

## 运行示例 {#example}

保存为 `src/main/java/CharsDemo.java`。

```java
import net.hasor.cobble.CharUtils;

public class CharsDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(CharUtils.isAsciiNumeric('7'));
        System.out.println(CharUtils.isAsciiNumeric('７'));
        System.out.println(CharUtils.isAsciiControl('\n'));
        System.out.println(CharUtils.isAsciiPrintable(' '));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CharsDemo
```

## 结果说明 {#result}

```text
true
false
true
true
```

空格可以打印，换行属于控制字符。

## 字符分类和数位 {#character-kinds}

数字字符的数值与编码不同。先分类，再读取数位或输出 Unicode 转义。

保存为 `src/main/java/CharacterKinds.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.CharUtils;

public class CharacterKinds {
    public static void main(String[] args) throws Exception {
        char c = CharUtils.toChar("7");
        System.out.println(Arrays.asList(
                CharUtils.isCharType(char.class), CharUtils.toCharacterObject("7"),
                CharUtils.toIntValue(c)));
        System.out.println(Arrays.asList(CharUtils.toString(c), CharUtils.unicodeEscaped(c)));
        for (char x : new char[]{'a', 'Z', c, 'é'}) {
            System.out.println(Arrays.asList(
                    x, CharUtils.isAscii(x), CharUtils.isAsciiAlpha(x), CharUtils.isAsciiAlphanumeric(x)));
            System.out.println(Arrays.asList(
                    CharUtils.isAsciiAlphaLower(x), CharUtils.isAsciiAlphaUpper(x)));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CharacterKinds
```

```text
[true, 7, 7]
[7, \u0037]
[a, true, true, true]
[true, false]
[Z, true, true, true]
[false, true]
[7, true, false, true]
[false, false]
[é, false, false, false]
[false, false]
```

## 方法参考 {#api}

### 字符和值 {#api-characters-and-values}

字符分类方法使用 ASCII 边界。把数字字符转为整数可用 toIntValue，转义显示用 unicodeEscaped。对空包装对象选择带默认值的重载。

<details>
<summary>CharUtils 的 23 个方法签名</summary>

`net.hasor.cobble.CharUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CharUtils.isAscii(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiAlpha(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiAlphaLower(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiAlphanumeric(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiAlphaUpper(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiControl(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiNumeric(char)` | `ch` | `boolean` |
| `CharUtils.isAsciiPrintable(char)` | `ch` | `boolean` |
| `CharUtils.isCharType(Class<?>)` | `targetType` | `boolean` |
| `CharUtils.toChar(Character)` | `ch` | `char` |
| `CharUtils.toChar(String)` | `str` | `char` |
| `CharUtils.toChar(Character, char)` | `ch, defaultValue` | `char` |
| `CharUtils.toChar(String, char)` | `str, defaultValue` | `char` |
| `CharUtils.toCharacterObject(String)` | `str` | `Character` |
| `CharUtils.toCharacterObject(char)` | `ch` | `Character` |
| `CharUtils.toIntValue(Character)` | `ch` | `int` |
| `CharUtils.toIntValue(char)` | `ch` | `int` |
| `CharUtils.toIntValue(Character, int)` | `ch, defaultValue` | `int` |
| `CharUtils.toIntValue(char, int)` | `ch, defaultValue` | `int` |
| `CharUtils.toString(Character)` | `ch` | `String` |
| `CharUtils.toString(char)` | `ch` | `String` |
| `CharUtils.unicodeEscaped(Character)` | `ch` | `String` |
| `CharUtils.unicodeEscaped(char)` | `ch` | `String` |

</details>

## 延伸阅读 {#related}

- [判断空白字符串](strings.md)
- [清理空白](trim.md)
- [转换命名风格](case.md)
