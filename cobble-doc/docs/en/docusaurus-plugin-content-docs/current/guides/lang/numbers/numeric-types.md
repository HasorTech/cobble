---
slug: /guides/numeric-types
sidebar_position: 2
title: "Inspect numeric types · NumberUtils"
sidebar_label: "Inspect numeric types"
description: "Inspect declared field types with isIntType. Check primitive and boxed integers together while distinguishing long values from int values."
keywords: ["Cobble", "Java 17", "cobble-lang", "Numbers", "Inspect numeric types", "NumberUtils", "isIntType", "Numeric wrappers", "ByteUtils", "isByteType", "isByteNumber"]
---

## Run the example {#example}

Save as `src/main/java/NumericTypesGuide.java`.

```java
import net.hasor.cobble.NumberUtils;

public class NumericTypesGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(NumberUtils.isIntType(int.class));
        System.out.println(NumberUtils.isIntType(Integer.class));
        System.out.println(NumberUtils.isIntType(Long.class));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumericTypesGuide
```

## Output {#result}

```text
true
true
false
```

## Numeric wrappers {#numeric-kinds}

Use the Type predicates for declared field types and the Number predicates for boxed values. The last line distinguishes booleans, characters and decimals.

Save as `src/main/java/NumericKinds.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ByteUtils;
import net.hasor.cobble.NumberUtils;

public class NumericKinds {
    public static void main(String[] args) throws Exception {
        System.out.println(Arrays.asList(
                NumberUtils.isByteType(byte.class), NumberUtils.isByteNumber((byte) 1),
                ByteUtils.isByteType(Byte.class)));
        System.out.println(Arrays.asList(
                NumberUtils.isShortType(Short.class), NumberUtils.isShortNumber((short) 1)));
        System.out.println(Arrays.asList(NumberUtils.isIntegerNumber(2), NumberUtils.getNumericType(2)));
        System.out.println(Arrays.asList(NumberUtils.isLongType(long.class), NumberUtils.isLongNumber(2L)));
        System.out.println(Arrays.asList(
                NumberUtils.isFloatType(Float.class), NumberUtils.isFloatNumber(2f)));
        System.out.println(Arrays.asList(
                NumberUtils.isDoubleType(double.class), NumberUtils.isDoubleNumber(2d)));
        System.out.println(Arrays.asList(
                NumberUtils.isBoolean(true), NumberUtils.isCharacter('2'), NumberUtils.isDecimal(2.5)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NumericKinds
```

```text
[true, true, true]
[true, true]
[true, 5]
[true, true]
[true, true]
[true, true]
[true, true, true]
```

## Method reference {#api}

### Classes and values {#api-classes-and-values}

Type predicates inspect a Class. Number predicates inspect values. getNumericType supplies an arithmetic type code and isDecimal recognizes floating types and BigDecimal.

<details>
<summary>NumberUtils · 16 signatures</summary>

`net.hasor.cobble.NumberUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `NumberUtils.getNumericType(Object)` | `value` | `int` |
| `NumberUtils.isBoolean(Object)` | `object` | `boolean` |
| `NumberUtils.isByteNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isByteType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isCharacter(Object)` | `number` | `boolean` |
| `NumberUtils.isDecimal(Number)` | `tester` | `boolean` |
| `NumberUtils.isDoubleNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isDoubleType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isFloatNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isFloatType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isIntegerNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isIntType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isLongNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isLongType(Class<?>)` | `targetType` | `boolean` |
| `NumberUtils.isShortNumber(Object)` | `number` | `boolean` |
| `NumberUtils.isShortType(Class<?>)` | `targetType` | `boolean` |

</details>

## Related guides {#related}

- [Validate numeric text](numcheck.md)
- [Numbers](index.md)
