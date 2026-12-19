---
slug: /guides/number-bits
sidebar_position: 8
title: "Integer bit operations · NumberUtils"
sidebar_label: "Integer bit operations"
description: "Use NumberUtils.shiftLeft and and to build a flag and isolate it from a combined integer. Bit positions start at zero."
keywords: ["Cobble", "Java 17", "Basic utilities", "Numbers", "Integer bit operations", "cobble-lang", "NumberUtils", "shiftLeft", "Sign and flag bits", "or", "xor"]
---

## Run the example {#example}

Save as `src/main/java/NumberBitsExample.java`.

```java
import net.hasor.cobble.NumberUtils;

public class NumberBitsExample {
    public static void main(String[] args) throws Exception {
        Number flag = NumberUtils.shiftLeft(1, 2);
        System.out.println(flag);
        System.out.println(NumberUtils.and(5, flag));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumberBitsExample
```

## Result {#result}

```text
4
4
```

Shifting one left twice gives binary 100. Masking 101 with 100 leaves 100, so the flag is set. A zero result would indicate a clear bit.

## Sign and flag bits {#signed-bits}

Combine flags with OR and toggle one with XOR. A negative operand exposes how each right shift fills high bits.

Save as `src/main/java/SignedBits.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.NumberUtils;

public class SignedBits {
    public static void main(String[] args) throws Exception {
        Number flags = NumberUtils.or(4, 2);
        System.out.println(Arrays.asList(flags, NumberUtils.xor(flags, 2)));
        System.out.println(Arrays.asList(
                NumberUtils.shiftRight(-4, 1), NumberUtils.shiftRightWithUnsigned(-4, 1)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SignedBits
```

```text
[6, 4]
[-2, 2147483646]
```

## Method reference {#api}

### Bitwise operations {#api-bitwise-operations}

and masks bits, or combines them and xor marks differences. For negative integers, signed right shift keeps the sign while unsigned shift fills high bits with zeros.

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.and(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.or(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.shiftLeft(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.shiftRight(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.shiftRightWithUnsigned(Number, Number)` | `obj1, obj2` | `Number` |
| `NumberUtils.xor(Number, Number)` | `obj1, obj2` | `Number` |

## Related guides {#related}

- [Round numbers](round.md)
- [Mix numeric types](math.md)
