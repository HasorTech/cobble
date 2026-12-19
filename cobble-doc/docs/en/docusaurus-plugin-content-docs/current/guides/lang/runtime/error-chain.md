---
slug: /guides/error-chain
sidebar_position: 5
title: "Locate a cause in a chain · ExceptionUtils"
sidebar_label: "Locate a cause in a chain"
description: "Use indexOfType for subtype matches and indexOfThrowable for exact types. The chain length shows how many exceptions are present including the outer wrapper."
keywords: ["Cobble", "Java 17", "cobble-lang", "Runtime", "Locate a cause in a chain", "ExceptionUtils", "getThrowableCount", "indexOfType", "indexOfThrowable"]
---

## Run the example {#example}

Save as `src/main/java/ErrorChainGuide.java`.

```java
import net.hasor.cobble.ExceptionUtils;

public class ErrorChainGuide {
    public static void main(String[] args) throws Exception {
        var error = new RuntimeException(new java.io.EOFException("short"));
        System.out.println(ExceptionUtils.getThrowableCount(error));
        System.out.println(ExceptionUtils.indexOfType(error, java.io.IOException.class));
        System.out.println(ExceptionUtils.indexOfThrowable(error, java.io.IOException.class));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ErrorChainGuide
```

## Output {#result}

```text
2
1
-1
```

## Method reference {#api}

### Searching the cause chain {#api-searching-the-cause-chain}

Search from the outer exception. Start-index overloads can skip wrappers already checked. Test for a negative result before indexing.

`net.hasor.cobble.ExceptionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ExceptionUtils.getThrowableCount(Throwable)` | `throwable` | `int` |
| `ExceptionUtils.getThrowableList(Throwable)` | `throwable` | `List<Throwable>` |
| `ExceptionUtils.getThrowables(Throwable)` | `throwable` | `Throwable[]` |
| `ExceptionUtils.indexOfThrowable(Throwable, Class<?>)` | `throwable, clazz` | `int` |
| `ExceptionUtils.indexOfThrowable(Throwable, Class<?>, int)` | `throwable, clazz, fromIndex` | `int` |
| `ExceptionUtils.indexOfType(Throwable, Class<?>)` | `throwable, type` | `int` |
| `ExceptionUtils.indexOfType(Throwable, Class<?>, int)` | `throwable, type, fromIndex` | `int` |

## Related guides {#related}

- [Inspect exception causes](exceptions.md)
- [Runtime](index.md)
