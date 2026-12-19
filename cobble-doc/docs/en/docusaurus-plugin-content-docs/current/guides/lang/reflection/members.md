---
slug: /guides/members
sidebar_position: 6
title: "Invoke a constructor · ConstructorUtils"
sidebar_label: "Invoke a constructor"
description: "invokeConstructor selects a public constructor from the supplied arguments. A string initializes the builder and the reflective result is returned as Object."
keywords: ["Cobble", "Java 17", "Basic utilities", "Reflection", "Invoke a constructor", "cobble-lang", "ConstructorUtils", "invokeConstructor"]
---

## Run the example {#example}

Save the class as `src/main/java/MembersDemo.java`.

```java
import net.hasor.cobble.reflect.ConstructorUtils;

public class MembersDemo {
    public static void main(String[] args) throws Exception {
        Object result = ConstructorUtils.invokeConstructor(StringBuilder.class, "seed");
        System.out.println(result);
        System.out.println(result.getClass().getSimpleName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MembersDemo
```

## Reading the result {#result}

```text
seed
StringBuilder
```

A string initializes the builder and the reflective result is returned as Object.

## Method reference {#api}

### Exact matching {#api-exact-matching}

Choose exact calls for known parameter types or matching lookup for compatible ones. Supply explicit types for null arguments.

`net.hasor.cobble.reflect.ConstructorUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ConstructorUtils.getAccessibleConstructor(Constructor<?>)` | `ctor` | `Constructor<?>` |
| `ConstructorUtils.getAccessibleConstructor(Class<?>, Class<?>)` | `cls, parameterType` | `Constructor<?>` |
| `ConstructorUtils.getAccessibleConstructor(Class<?>, Class<?>[])` | `cls, parameterTypes` | `Constructor<?>` |
| `ConstructorUtils.getMatchingAccessibleConstructor(Class<?>, Class<?>[])` | `cls, parameterTypes` | `Constructor<?>` |
| `ConstructorUtils.invokeConstructor(Class<?>, Object)` | `cls, arg` | `Object` |
| `ConstructorUtils.invokeConstructor(Class<?>, Object[])` | `cls, args` | `Object` |
| `ConstructorUtils.invokeConstructor(Class<?>, Object[], Class<?>[])` | `cls, args, parameterTypes` | `Object` |
| `ConstructorUtils.invokeExactConstructor(Class<?>, Object)` | `cls, arg` | `Object` |
| `ConstructorUtils.invokeExactConstructor(Class<?>, Object[])` | `cls, args` | `Object` |
| `ConstructorUtils.invokeExactConstructor(Class<?>, Object[], Class<?>[])` | `cls, args, parameterTypes` | `Object` |

## Related guides {#related}

- [Access fields](fields.md)
- [Invoke overloaded methods](methods.md)
- [Inspect inheritance](class-inspection.md)
