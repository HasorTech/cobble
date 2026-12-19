---
slug: /guides/exceptions
sidebar_position: 4
title: "Inspect exception causes · ExceptionUtils"
sidebar_label: "Inspect exception causes"
description: "Cobble ExceptionUtils · Locate the underlying disk error with getRootCause. Keep the outer stack trace as well to identify which application operation failed."
keywords: ["Cobble", "Java 17", "Runtime", "Diagnostics", "Inspect exception causes", "cobble-lang", "ExceptionUtils", "getRootCause", "getStackTrace", "Root cause and shared frames", "getMessage", "getRootCauseMessage"]
---

## Run the example {#example}

Save the class as `src/main/java/ExceptionsDemo.java`.

```java
import java.io.IOException;
import net.hasor.cobble.ExceptionUtils;

public class ExceptionsDemo {
    public static void main(String[] args) throws Exception {
        var cause = new IOException("disk full");
        var error = new IllegalStateException("save failed", cause);
        System.out.println(ExceptionUtils.getRootCause(error).getMessage());
        System.out.println(ExceptionUtils.getStackTrace(error).contains("save failed"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ExceptionsDemo
```

## Reading the result {#result}

```text
disk full
true
```

Keep the outer stack trace as well to identify which application operation failed.

## Root cause and shared frames {#trace-details}

Keep a two-level cause chain. Capture the stack trace in memory and test the message independently of line numbers.

Save as `src/main/java/TraceDetails.java`.

```java
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.ExceptionUtils;

public class TraceDetails {
    public static void main(String[] args) throws Exception {
        var root = new IOException("disk");
        var ex = new IllegalStateException("save", root);
        System.out.println(Arrays.asList(
                ExceptionUtils.getMessage(ex), ExceptionUtils.getRootCauseMessage(ex)));
        System.out.println(Arrays.asList(
                ExceptionUtils.getThrowableList(ex).size(), ExceptionUtils.getThrowables(ex).length,
                ExceptionUtils.toRuntime(ex) == ex));
        System.out.println(Arrays.asList(
                ExceptionUtils.getStackFrames(ex).length > 0,
                ExceptionUtils.getRootCauseStackTrace(ex).length > 0));
        var text = new StringWriter();
        ExceptionUtils.printRootCauseStackTrace(ex, new PrintWriter(text));
        System.out.println(text.toString().contains("disk"));
        var frames = new ArrayList<>(List.of("read", "main"));
        ExceptionUtils.removeCommonFrames(frames, List.of("save", "main"));
        System.out.println(frames);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TraceDetails
```

```text
[IllegalStateException: save, IOException: disk]
[2, 2, true]
[true, true]
true
[read]
```

## Method reference {#api}

### Messages and traces {#api-messages-and-traces}

Use the root cause to locate the underlying error and the full trace for context. Removing shared frames mutates the supplied list, so copy it first if needed.

<details>
<summary>ExceptionUtils · 13 signatures</summary>

`net.hasor.cobble.ExceptionUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ExceptionUtils.getMessage(Throwable)` | `th` | `String` |
| `ExceptionUtils.getRootCause(Throwable)` | `throwable` | `Throwable` |
| `ExceptionUtils.getRootCauseMessage(Throwable)` | `th` | `String` |
| `ExceptionUtils.getRootCauseStackTrace(Throwable)` | `throwable` | `String[]` |
| `ExceptionUtils.getStackFrames(Throwable)` | `throwable` | `String[]` |
| `ExceptionUtils.getStackTrace(Throwable)` | `throwable` | `String` |
| `ExceptionUtils.printRootCauseStackTrace(Throwable)` | `throwable` | `void` |
| `ExceptionUtils.printRootCauseStackTrace(Throwable, PrintStream)` | `throwable, stream` | `void` |
| `ExceptionUtils.printRootCauseStackTrace(Throwable, PrintWriter)` | `throwable, writer` | `void` |
| `ExceptionUtils.removeCommonFrames(List<String>, List<String>)` | `causeFrames, wrapperFrames` | `void` |
| `ExceptionUtils.toRuntime(Throwable)` | `proxy` | `RuntimeException` |
| `ExceptionUtils.toRuntime(Throwable, Class<?>[])` | `proxy, exceptionTypes` | `Throwable` |
| `ExceptionUtils.toRuntime(Throwable, Function<Throwable, RuntimeException>)` | `proxy, convert` | `RuntimeException` |

</details>

## Related guides {#related}

- [Select a logger](logs.md)
- [Propagate callback exceptions](functions.md)
- [Read system properties](system.md)
