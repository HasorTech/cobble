---
slug: /guides/convert-fallback
sidebar_position: 8
title: "Convert objects safely · ObjectUtils"
sidebar_label: "Convert objects safely"
description: "Cobble ObjectUtils · tryCast checks the runtime type. tryCastConvert invokes the callback only on a match, so a length lookup can safely accept unknown input."
keywords: ["Cobble", "Java 17", "Basic utilities", "Type conversion", "Convert objects safely", "cobble-lang", "ObjectUtils", "tryCast", "tryCastConvert"]
---

## Run the example {#example}

Save the class as `src/main/java/ConvertFallbackDemo.java`.

```java
import net.hasor.cobble.ObjectUtils;

public class ConvertFallbackDemo {
    public static void main(String[] args) throws Exception {
        Object data = "abc";
        System.out.println(ObjectUtils.tryCast(data, Integer.class));
        System.out.println(ObjectUtils.tryCastConvert(data, String.class, String::length));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ConvertFallbackDemo
```

## Reading the result {#result}

```text
null
3
```

tryCastConvert invokes the callback only on a match, so a length lookup can safely accept unknown input.

## Method reference {#api}

### Check and map {#api-check-and-map}

tryCast checks the runtime type. tryCastConvert applies a mapping on a match. Use a type converter for parsing numeric text.

`net.hasor.cobble.ObjectUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ObjectUtils.doConvert(T, Function<? super T, ? extends S>)` | `obj, function` | `S` |
| `ObjectUtils.tryCast(Object, Class<T>)` | `obj, clazz` | `T` |
| `ObjectUtils.tryCastConvert(Object, Class<T>, Function<? super T, ? extends S>)` | `obj, clazz, convertor` | `S` |

## Related guides {#related}

- [Register a converter](custom-converter.md)
- [Convert request parameters](type-conversion.md)
- [Convert booleans](bool.md)
