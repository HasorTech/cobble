---
slug: /guides/values
sidebar_position: 1
title: "Handle null objects · ObjectUtils"
sidebar_label: "Handle null objects"
description: "Cobble ObjectUtils · Use defaultIfNull to supply a guest name for a null reference. An empty string is still a value, so its length remains zero."
keywords: ["Cobble", "Java 17", "Basic utilities", "Objects", "Handle null objects", "cobble-lang", "ObjectUtils", "defaultIfNull", "checkPositive"]
---

## Run the example {#example}

Save the class as `src/main/java/ValuesDemo.java`.

```java
import net.hasor.cobble.ObjectUtils;

public class ValuesDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(ObjectUtils.defaultIfNull(null, "guest"));
        System.out.println(ObjectUtils.defaultIfNull("", "guest").toString().length());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ValuesDemo
```

## Reading the result {#result}

```text
guest
0
```

An empty string is still a value, so its length remains zero.

## Validate arguments {#checks}

Validate a page size with checkPositive before passing it to the next operation.

Save as `src/main/java/ValuesChecksExample.java`.

```java
import net.hasor.cobble.ObjectUtils;

public class ValuesChecksExample {
    public static void main(String[] args) throws Exception {
        System.out.println(ObjectUtils.checkPositive(20, "pageSize"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ValuesChecksExample
```

```text
20
```

A positive argument passes through unchanged. Use checkPositiveOrZero when zero is allowed.

## Method reference {#api}

### Defaults and constraints {#api-defaults-and-constraints}

Provide a fallback with defaultIfNull or reject invalid arguments using checks. Use identityToString to distinguish similar instances in diagnostics.

<details>
<summary>ObjectUtils · 14 signatures</summary>

`net.hasor.cobble.ObjectUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ObjectUtils.assertTrue(boolean)` | `value` | `boolean` |
| `ObjectUtils.assertTrue(boolean, Object)` | `value, message` | `boolean` |
| `ObjectUtils.checkInRange(int, int, int, String)` | `i, start, end, name` | `int` |
| `ObjectUtils.checkInRange(long, long, long, String)` | `l, start, end, name` | `long` |
| `ObjectUtils.checkNotNull(T, String)` | `arg, text` | `T` |
| `ObjectUtils.checkPositive(int, String)` | `i, name` | `int` |
| `ObjectUtils.checkPositive(long, String)` | `l, name` | `long` |
| `ObjectUtils.checkPositiveOrZero(int, String)` | `i, name` | `int` |
| `ObjectUtils.checkPositiveOrZero(long, String)` | `l, name` | `long` |
| `ObjectUtils.defaultIfNull(Object, Object)` | `object, defaultValue` | `Object` |
| `ObjectUtils.identityToString(Object)` | `object` | `String` |
| `ObjectUtils.identityToString(StringBuffer, Object)` | `buffer, object` | `void` |
| `ObjectUtils.toString(Object)` | `obj` | `String` |
| `ObjectUtils.toString(Object, String)` | `obj, nullStr` | `String` |

</details>

## Related guides {#related}

- [Tuple](tuple.md)
- [Choose a provider scope](providers.md)
- [Object pooling](object-pool.md)
