---
slug: /guides/type-conversion
sidebar_position: 1
title: "Convert request parameters · ConverterUtils"
sidebar_label: "Convert request parameters"
description: "Use ConverterUtils to turn a page number into an integer and repeated order IDs into an array of primitive long values."
keywords: ["Cobble", "Java 17", "Basic utilities", "Type conversion", "Convert request parameters", "cobble-lang", "ConverterUtils", "convert", "Integer", "long[]"]
---

The query `?page=3&id=101&id=102` has one page number and two order IDs. After parsing the query, the page is a string and the IDs are an array of strings.

## Specify the target types {#convert-parameters}

Use `Integer.class` for the page and `long[].class` for the IDs. Both `convert` overloads return `Object`, so cast each result to its target type.

Save this as `src/main/java/ConversionDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.convert.ConverterUtils;

public class ConversionDemo {
    public static void main(String[] args) {
        int page = (Integer) ConverterUtils.convert("3", Integer.class);
        String[] values = {"101", "102"};
        long[] ids = (long[]) ConverterUtils.convert(values, long[].class);

        System.out.println("page = " + page);
        System.out.println("ids = " + Arrays.toString(ids));
    }
}
```

## Check the result {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=ConversionDemo
```

```text
page = 3
ids = [101, 102]
```

If page numbers start at 1, check `page >= 1` after converting it. Type conversion alone cannot enforce that constraint.

## Method reference {#api}

### Target and failure policy {#api-target-and-failure-policy}

The target type selects the rule. The string and generic object overloads use different argument orders. A configured default may be returned on failure. Inspect the cause of conversion errors.

`net.hasor.cobble.convert.ConverterBean`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ConverterBean.convert(Object)` | `value` | `String` |
| `ConverterBean.convert(String, Class<?>)` | `value, clazz` | `Object` |
| `ConverterBean.convert(String[], Class<?>)` | `values, clazz` | `Object` |
| `ConverterBean.convert(T, Class<? extends T>)` | `value, targetType` | `T` |

`net.hasor.cobble.convert.ConverterUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ConverterUtils.convert(Object)` | `value` | `String` |
| `ConverterUtils.convert(Class<?>, Object)` | `targetType, value` | `Object` |
| `ConverterUtils.convert(String, Class)` | `value, clazz` | `Object` |
| `ConverterUtils.convert(String[], Class)` | `values, clazz` | `Object` |

`net.hasor.cobble.convert.convert.AbstractConverter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractConverter.convert(Class<?>, Object)` | `type, value` | `Object` |
| `AbstractConverter.isUseDefault()` | — | `boolean` |
| `AbstractConverter.toString()` | — | `String` |
| `AbstractConverter.toString(Class<?>)` | `type` | `String` |

`net.hasor.cobble.convert.convert.ConverterFacade`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ConverterFacade.convert(Class<?>, Object)` | `type, value` | `Object` |
| `ConverterFacade.toString()` | — | `String` |

`net.hasor.cobble.convert.ConversionException`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ConversionException.getCause()` | — | `Throwable` |

## Related guides {#related}

- [Register a converter](custom-converter.md)
- [Convert booleans](bool.md)
- [Box array elements](boxing.md)
