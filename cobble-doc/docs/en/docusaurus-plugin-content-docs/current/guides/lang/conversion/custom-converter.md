---
slug: /guides/custom-converter
sidebar_position: 7
title: "Register a converter · Converter"
sidebar_label: "Register a converter"
description: "Register a converter by target type and invoke it through convert. This isolated process removes the registration in a finally block to avoid affecting later calls."
keywords: ["Cobble", "Java 17", "Basic utilities", "Type conversion", "Register a converter", "cobble-lang", "ConverterUtils", "register", "trim", "convert", "deregister", "Converter", "Local converter registry", "ConversionException", "isUseDefault"]
---

## Run the example {#example}

Save the class as `src/main/java/CustomConverterDemo.java`.

```java
import net.hasor.cobble.convert.ConverterUtils;

public class CustomConverterDemo {
    public static void main(String[] args) throws Exception {
        ConverterUtils.register((type, value) -> new StringBuilder(value.toString().trim()), StringBuilder.class);
        try {
            System.out.println(ConverterUtils.convert(StringBuilder.class, "  OK "));
        } finally {
            ConverterUtils.deregister(StringBuilder.class);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CustomConverterDemo
```

## Reading the result {#result}

```text
OK
```

This isolated process removes the registration in a finally block to avoid affecting later calls.

## Local converter registry {#local-registry}

Register a fallback integer converter locally and then remove it. Use shared registries for lookup only.

Save as `src/main/java/LocalRegistry.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.convert.ConversionException;
import net.hasor.cobble.convert.Converter;
import net.hasor.cobble.convert.ConverterBean;
import net.hasor.cobble.convert.ConverterUtils;
import net.hasor.cobble.convert.convert.AbstractConverter;
import net.hasor.cobble.convert.convert.ConverterFacade;
import net.hasor.cobble.convert.convert.IntegerConverter;

public class LocalRegistry {
    public static void main(String[] args) throws Exception {
        var local = new ConverterBean();
        AbstractConverter parser = new IntegerConverter(-1);
        System.out.println(Arrays.asList(parser.isUseDefault(), !parser.toString().isEmpty()));
        var facade = new ConverterFacade(parser);
        System.out.println(Arrays.asList(
                facade.convert(Integer.class, "12"), !facade.toString().isEmpty()));
        local.register(facade, Integer.class);
        Converter converter = local.lookup(Integer.class);
        System.out.println(Arrays.asList(converter.convert(Integer.class, "bad"), local.convert(42)));
        local.deregister(Integer.class);
        System.out.println(local.lookup(Integer.class) == null);
        System.out.println(Arrays.asList(
                ConverterBean.getInstance() != null, ConverterUtils.lookup(Integer.class) != null));
        try {
            Integer.parseInt("bad");
        } catch (NumberFormatException cause) {
            System.out.println(new ConversionException("id", cause).getCause() == cause);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LocalRegistry
```

```text
[true, true]
[12, true]
[-1, 42]
true
[true, true]
true
```

## Method reference {#api}

### Registration scope {#api-registration-scope}

Look up the original converter before replacing it. Shared registrations affect subsequent calls. Use a separate ConverterBean for isolation and distinguish removing one entry from clearing the registry.

`net.hasor.cobble.convert.ConverterBean`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ConverterBean.deregister()` | — | `void` |
| `ConverterBean.deregister(Class<?>)` | `clazz` | `void` |
| `ConverterBean.getInstance()` | — | `ConverterBean` |
| `ConverterBean.lookup(Class<?>)` | `clazz` | `Converter` |
| `ConverterBean.lookup(Class<?>, Class<?>)` | `sourceType, targetType` | `Converter` |
| `ConverterBean.register(Converter, Class<?>)` | `converter, clazz` | `void` |
| `ConverterBean.register(boolean, boolean, int)` | `throwException, defaultNull, defaultArraySize` | `void` |

`net.hasor.cobble.convert.ConverterUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ConverterUtils.deregister()` | — | `void` |
| `ConverterUtils.deregister(Class)` | `clazz` | `void` |
| `ConverterUtils.lookup(Class)` | `clazz` | `Converter` |
| `ConverterUtils.lookup(Class, Class)` | `sourceType, targetType` | `Converter` |
| `ConverterUtils.register(Converter, Class)` | `converter, clazz` | `void` |

`net.hasor.cobble.convert.Converter`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Converter.convert(Class<?>, Object)` | `type, value` | `Object` |

## Related guides {#related}

- [Convert objects safely](convert-fallback.md)
- [Convert request parameters](type-conversion.md)
- [Convert booleans](bool.md)
