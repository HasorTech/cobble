---
slug: /guides/bool-output
sidebar_position: 5
title: "布尔值输出格式 · BooleanUtils"
sidebar_label: "布尔值输出格式"
description: "导出配置时可以把布尔值写成开关、是非或数值标志。先决定 null 应使用的默认值，避免混淆未提供和显式关闭。"
keywords: ["Cobble", "Java 17", "cobble-lang", "类型转换", "布尔值输出格式", "BooleanUtils", "toBooleanDefaultIfNull", "toStringOnOff", "toStringYesNo", "toInteger", "negate", "布尔值映射", "toIntegerObject"]
---

## 运行示例 {#example}

保存为 `src/main/java/BoolOutputGuide.java`。

```java
import net.hasor.cobble.BooleanUtils;

public class BoolOutputGuide {
    public static void main(String[] args) throws Exception {
        boolean flag = BooleanUtils.toBooleanDefaultIfNull(null, true);
        System.out.println(BooleanUtils.toStringOnOff(flag));
        System.out.println(BooleanUtils.toStringYesNo(flag));
        System.out.println(BooleanUtils.toInteger(flag));
        System.out.println(BooleanUtils.negate(flag));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BoolOutputGuide
```

## 运行结果 {#result}

```text
on
yes
1
false
```

## 布尔值映射 {#switch-labels}

同一个开关可分别映射为存储编码、界面标签和标准文本。

保存为 `src/main/java/SwitchLabels.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.BooleanUtils;

public class SwitchLabels {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                BooleanUtils.toIntegerObject(true, 1, 0), BooleanUtils.toString(false, "on", "off"),
                BooleanUtils.toStringTrueFalse(true)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SwitchLabels
```

```text
[1, off, true]
```

## 方法参考 {#api}

### 输出和逻辑运算 {#api-formatting-and-logic}

带三个候选值的包装类型重载可以分别表示真、假和未知。negate 取反，xor 用来对一组布尔值做异或判断。

<details>
<summary>BooleanUtils 的 17 个方法签名</summary>

`net.hasor.cobble.BooleanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BooleanUtils.negate(Boolean)` | `bool` | `Boolean` |
| `BooleanUtils.toBooleanDefaultIfNull(Boolean, boolean)` | `bool, valueIfNull` | `boolean` |
| `BooleanUtils.toInteger(boolean)` | `bool` | `int` |
| `BooleanUtils.toInteger(boolean, int, int)` | `bool, trueValue, falseValue` | `int` |
| `BooleanUtils.toInteger(Boolean, int, int, int)` | `bool, trueValue, falseValue, nullValue` | `int` |
| `BooleanUtils.toIntegerObject(boolean, Integer, Integer)` | `bool, trueValue, falseValue` | `Integer` |
| `BooleanUtils.toIntegerObject(Boolean, Integer, Integer, Integer)` | `bool, trueValue, falseValue, nullValue` | `Integer` |
| `BooleanUtils.toString(boolean, String, String)` | `bool, trueString, falseString` | `String` |
| `BooleanUtils.toString(Boolean, String, String, String)` | `bool, trueString, falseString, nullString` | `String` |
| `BooleanUtils.toStringOnOff(Boolean)` | `bool` | `String` |
| `BooleanUtils.toStringOnOff(boolean)` | `bool` | `String` |
| `BooleanUtils.toStringTrueFalse(Boolean)` | `bool` | `String` |
| `BooleanUtils.toStringTrueFalse(boolean)` | `bool` | `String` |
| `BooleanUtils.toStringYesNo(Boolean)` | `bool` | `String` |
| `BooleanUtils.toStringYesNo(boolean)` | `bool` | `String` |
| `BooleanUtils.xor(Boolean[])` | `array` | `Boolean` |
| `BooleanUtils.xor(boolean[])` | `array` | `boolean` |

</details>

## 延伸阅读 {#related}

- [转换布尔值](bool.md)
- [类型转换](index.md)
