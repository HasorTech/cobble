---
slug: /guides/type-match
sidebar_position: 2
title: "Assignability and boxing · ClassUtils"
sidebar_label: "Assignability and boxing"
description: "Pass the source class first and target class second to check assignability. Toggle autoboxing to see how int relates to Integer."
keywords: ["Cobble", "Java 17", "cobble-lang", "Reflection", "Assignability and boxing", "ClassUtils", "isAssignable", "primitiveToWrapper", "wrapperToPrimitive"]
---

## Run the example {#example}

Save as `src/main/java/TypeMatchGuide.java`.

```java
import net.hasor.cobble.ClassUtils;

public class TypeMatchGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(ClassUtils.isAssignable(Integer.class, Number.class));
        System.out.println(ClassUtils.isAssignable(int.class, Integer.class, false));
        System.out.println(ClassUtils.primitiveToWrapper(int.class));
        System.out.println(ClassUtils.wrapperToPrimitive(Integer.class));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TypeMatchGuide
```

## Output {#result}

```text
true
false
class java.lang.Integer
int
```

## Method reference {#api}

### Boxing and compatibility {#api-boxing-and-compatibility}

Preserve parameter order when converting arrays of objects to classes. Test assignability from source to target and choose whether boxing is permitted.

`net.hasor.cobble.ClassUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClassUtils.isAssignable(Class<?>, Class<?>)` | `cls, toClass` | `boolean` |
| `ClassUtils.isAssignable(Class<?>[], Class<?>[])` | `classArray, toClassArray` | `boolean` |
| `ClassUtils.isAssignable(Class<?>, Class<?>, boolean)` | `cls, toClass, autoboxing` | `boolean` |
| `ClassUtils.isAssignable(Class<?>[], Class<?>[], boolean)` | `classArray, toClassArray, autoboxing` | `boolean` |
| `ClassUtils.primitivesToWrappers(Class<?>[])` | `classes` | `Class<?>[]` |
| `ClassUtils.primitiveToWrapper(Class<?>)` | `cls` | `Class<?>` |
| `ClassUtils.toClass(Object[])` | `array` | `Class<?>[]` |
| `ClassUtils.wrappersToPrimitives(Class<?>[])` | `classes` | `Class<?>[]` |
| `ClassUtils.wrapperToPrimitive(Class<?>)` | `cls` | `Class<?>` |

## Related guides {#related}

- [Inspect inheritance](class-inspection.md)
- [Reflection](index.md)
