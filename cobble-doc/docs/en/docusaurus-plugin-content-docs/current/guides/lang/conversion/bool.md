---
slug: /guides/bool
sidebar_position: 4
title: "Convert booleans · BooleanUtils"
sidebar_label: "Convert booleans"
description: "Cobble BooleanUtils · Use toBooleanObject to distinguish an unknown switch value from an explicit false. Decide the fallback before converting to a primitive."
keywords: ["Cobble", "Java 17", "Basic utilities", "Type conversion", "Convert booleans", "cobble-lang", "BooleanUtils", "toBoolean", "toBooleanObject", "toBooleanDefaultIfNull", "toInteger", "Nullable switches", "isBooleanType", "isTrue"]
---

## Run the example {#example}

Save the class as `src/main/java/BoolDemo.java`.

```java
import net.hasor.cobble.BooleanUtils;

public class BoolDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(BooleanUtils.toBoolean("yes"));
        System.out.println(BooleanUtils.toBooleanObject("unknown"));
        System.out.println(BooleanUtils.toBooleanDefaultIfNull(null, true));
        System.out.println(BooleanUtils.toInteger(false));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BoolDemo
```

## Reading the result {#result}

```text
true
null
true
0
```

Decide the fallback before converting to a primitive.

## Nullable switches {#nullable-flag}

An unset flag is neither true nor false. Compare the four predicates and apply XOR to a pair of switches.

Save as `src/main/java/NullableFlag.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.BooleanUtils;

public class NullableFlag {
    public static void main(String[] args) throws Exception {
        System.out.println(BooleanUtils.isBooleanType(Boolean.class));
        for (Boolean flag : new Boolean[]{true, false, null}) {
            System.out.println(Arrays.asList(
                    BooleanUtils.isTrue(flag), BooleanUtils.isNotTrue(flag), BooleanUtils.isFalse(flag),
                    BooleanUtils.isNotFalse(flag)));
        }
        System.out.println(BooleanUtils.xor(new boolean[]{true, false}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NullableFlag
```

```text
true
[true, false, false, true]
[false, true, true, false]
[false, true, false, true]
true
```

## Method reference {#api}

### Recognizing flags {#api-recognizing-flags}

Preserve unknown states with a boxed result. isNotTrue accepts null while isFalse requires an explicit false. Check the order of custom mappings.

<details>
<summary>BooleanUtils · 18 signatures</summary>

`net.hasor.cobble.BooleanUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BooleanUtils.isBooleanType(Class)` | `targetType` | `boolean` |
| `BooleanUtils.isFalse(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.isNotFalse(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.isNotTrue(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.isTrue(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.toBoolean(Boolean)` | `bool` | `boolean` |
| `BooleanUtils.toBoolean(String)` | `str` | `boolean` |
| `BooleanUtils.toBoolean(int)` | `value` | `boolean` |
| `BooleanUtils.toBoolean(Integer, Integer, Integer)` | `value, trueValue, falseValue` | `boolean` |
| `BooleanUtils.toBoolean(String, String, String)` | `str, trueString, falseString` | `boolean` |
| `BooleanUtils.toBoolean(int, int, int)` | `value, trueValue, falseValue` | `boolean` |
| `BooleanUtils.toBooleanObject(Integer)` | `value` | `Boolean` |
| `BooleanUtils.toBooleanObject(String)` | `str` | `Boolean` |
| `BooleanUtils.toBooleanObject(boolean)` | `bool` | `Boolean` |
| `BooleanUtils.toBooleanObject(int)` | `value` | `Boolean` |
| `BooleanUtils.toBooleanObject(Integer, Integer, Integer, Integer)` | `value, trueValue, falseValue, nullValue` | `Boolean` |
| `BooleanUtils.toBooleanObject(String, String, String, String)` | `str, trueString, falseString, nullString` | `Boolean` |
| `BooleanUtils.toBooleanObject(int, int, int, int)` | `value, trueValue, falseValue, nullValue` | `Boolean` |

</details>

## Related guides {#related}

- [Convert request parameters](type-conversion.md)
- [Box array elements](boxing.md)
- [Register a converter](custom-converter.md)
