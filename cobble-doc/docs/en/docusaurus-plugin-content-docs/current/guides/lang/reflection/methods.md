---
slug: /guides/methods
sidebar_position: 8
title: "Invoke overloaded methods · MethodUtils"
sidebar_label: "Invoke overloaded methods"
description: "Cobble MethodUtils · invokeMethod accepts explicit int.class parameter types to distinguish primitives from boxed arguments."
keywords: ["Cobble", "Java 17", "Basic utilities", "Reflection", "Invoke overloaded methods", "cobble-lang", "MethodUtils", "invokeMethod", "Exact invocation and compatible lookup", "ConstructorUtils", "getConstructor", "getAccessibleConstructor"]
---

## Run the example {#example}

Save the class as `src/main/java/MethodsDemo.java`.

```java
import net.hasor.cobble.reflect.MethodUtils;

public class MethodsDemo {
    public static void main(String[] args) throws Exception {
        var text = new StringBuilder("abc");
        System.out.println(MethodUtils.invokeMethod(text, "substring", new Object[]{1}, new Class<?>[]{int.class}));
        System.out.println(MethodUtils.invokeMethod(text, "substring", new Object[]{1, 2}, new Class<?>[]{int.class, int.class}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MethodsDemo
```

## Reading the result {#result}

```text
bc
b
```

Compare substring with a single start index against the two-index form.

## Exact invocation and compatible lookup {#exact-calls}

Resolve accessible constructors and methods first. Use matching argument types for exact calls and compare regular static invocation.

Save as `src/main/java/ExactCalls.java`.

```java
import net.hasor.cobble.reflect.ConstructorUtils;
import net.hasor.cobble.reflect.MethodUtils;
import net.hasor.cobble.reflect.SFunction;

public class ExactCalls {
    public static void main(String[] args) throws Exception {
        var ctor = String.class.getConstructor(String.class);
        System.out.println(ConstructorUtils.getAccessibleConstructor(ctor) != null);
        System.out.println(ConstructorUtils.getMatchingAccessibleConstructor(String.class, new Class<?>[]{String.class}) != null);
        Object s = ConstructorUtils.invokeExactConstructor(String.class, "abc");
        var m = String.class.getMethod("concat", String.class);
        System.out.println(MethodUtils.getAccessibleMethod(m) != null);
        System.out.println(MethodUtils.getMatchingAccessibleMethod(String.class, "concat", new Class<?>[]{String.class}) != null);
        System.out.println(MethodUtils.invokeExactMethod(s, "concat", "d"));
        System.out.println(MethodUtils.invokeStaticMethod(Integer.class, "valueOf", "12"));
        System.out.println(MethodUtils.invokeExactStaticMethod(Integer.class, "valueOf", "13"));
        System.out.println(MethodUtils.lambdaMethodName((SFunction<String>) String::length).getName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ExactCalls
```

```text
true
true
true
true
abcd
12
13
length
```

## Method reference {#api}

### Method selection {#api-method-selection}

Pass declared parameter types for exact matching. Static calls take a class and instance calls take a target. Resolve a Method first to inspect accessibility.

<details>
<summary>MethodUtils · 17 signatures</summary>

`net.hasor.cobble.reflect.MethodUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MethodUtils.getAccessibleMethod(Method)` | `method` | `Method` |
| `MethodUtils.getAccessibleMethod(Class<?>, String, Class<?>)` | `cls, methodName, parameterType` | `Method` |
| `MethodUtils.getAccessibleMethod(Class<?>, String, Class<?>[])` | `cls, methodName, parameterTypes` | `Method` |
| `MethodUtils.getMatchingAccessibleMethod(Class<?>, String, Class<?>[])` | `cls, methodName, parameterTypes` | `Method` |
| `MethodUtils.invokeExactMethod(Object, String, Object)` | `object, methodName, arg` | `Object` |
| `MethodUtils.invokeExactMethod(Object, String, Object[])` | `object, methodName, args` | `Object` |
| `MethodUtils.invokeExactMethod(Object, String, Object[], Class<?>[])` | `object, methodName, args, parameterTypes` | `Object` |
| `MethodUtils.invokeExactStaticMethod(Class<?>, String, Object)` | `cls, methodName, arg` | `Object` |
| `MethodUtils.invokeExactStaticMethod(Class<?>, String, Object[])` | `cls, methodName, args` | `Object` |
| `MethodUtils.invokeExactStaticMethod(Class<?>, String, Object[], Class<?>[])` | `cls, methodName, args, parameterTypes` | `Object` |
| `MethodUtils.invokeMethod(Object, String, Object)` | `object, methodName, arg` | `Object` |
| `MethodUtils.invokeMethod(Object, String, Object[])` | `object, methodName, args` | `Object` |
| `MethodUtils.invokeMethod(Object, String, Object[], Class<?>[])` | `object, methodName, args, parameterTypes` | `Object` |
| `MethodUtils.invokeStaticMethod(Class<?>, String, Object)` | `cls, methodName, arg` | `Object` |
| `MethodUtils.invokeStaticMethod(Class<?>, String, Object[])` | `objectClass, methodName, args` | `Object` |
| `MethodUtils.invokeStaticMethod(Class<?>, String, Object[], Class<?>[])` | `cls, methodName, args, parameterTypes` | `Object` |
| `MethodUtils.lambdaMethodName(SFunction<T>)` | `property` | `Method` |

</details>

## Related guides {#related}

- [Invoke a constructor](members.md)
- [Access fields](fields.md)
- [Inspect inheritance](class-inspection.md)
