---
slug: /guides/bool-output
sidebar_position: 5
title: "Format boolean flags · BooleanUtils"
sidebar_label: "Format boolean flags"
description: "Convert a boolean flag to on/off, yes/no or an integer. Choose a default for null before formatting a missing setting."
keywords: ["Cobble", "Java 17", "cobble-lang", "Type conversion", "Format boolean flags", "BooleanUtils", "toBooleanDefaultIfNull", "toStringOnOff", "toStringYesNo", "toInteger", "negate", "Mapping boolean values", "toIntegerObject"]
---

## Run the example {#example}

Save as `src/main/java/BoolOutputGuide.java`.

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

## Output {#result}

```text
on
yes
1
false
```

## Mapping boolean values {#switch-labels}

Map a switch to a storage code, a display label and standard text.

Save as `src/main/java/SwitchLabels.java`.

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

## Method reference {#api}

### Formatting and logic {#api-formatting-and-logic}

Boxed overloads can encode true, false and unknown separately. negate inverts a flag and xor applies an exclusive choice to a group.

<details>
<summary>BooleanUtils · 17 signatures</summary>

`net.hasor.cobble.BooleanUtils`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Convert booleans](bool.md)
- [Type conversion](index.md)
