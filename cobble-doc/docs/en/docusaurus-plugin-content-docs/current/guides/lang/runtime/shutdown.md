---
slug: /guides/shutdown
sidebar_position: 2
title: "Register shutdown hooks · SystemUtils"
sidebar_label: "Register shutdown hooks"
description: "Keep the handle returned by registerShutdownHook. Close it when cleanup finishes early to remove the hook. The JVM exits without running the removed action."
keywords: ["Cobble", "Java 17", "Runtime", "JVM", "Register shutdown hooks", "cobble-lang", "SystemUtils", "registerShutdownHook", "Remove a task by identity", "unregisterShutdownHook"]
---

## Run the example {#example}

Save the class as `src/main/java/ShutdownDemo.java`.

```java
import net.hasor.cobble.SystemUtils;

public class ShutdownDemo {
    public static void main(String[] args) throws Exception {
        var hook = SystemUtils.registerShutdownHook(() -> {
            System.out.println("shutdown");
            return null;
        });
        hook.close();
        System.out.println("removed");
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ShutdownDemo
```

## Reading the result {#result}

```text
removed
```

Close it when cleanup finishes early to remove the hook. The JVM exits without running the removed action.

## Remove a task by identity {#remove-task}

Keep the original task reference and compare the first and repeated removal results.

Save as `src/main/java/RemoveTask.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.SystemUtils;

public class RemoveTask {
    public static void main(String[] args) throws Exception {
        java.util.concurrent.Callable<Void> task = () -> null;
        SystemUtils.registerShutdownHook(task);
        System.out.println(Arrays.asList(
                SystemUtils.unregisterShutdownHook(task), SystemUtils.unregisterShutdownHook(task)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RemoveTask
```

```text
[true, false]
```

## Method reference {#api}

### Shutdown hooks {#api-shutdown-hooks}

Retain the registration handle. Cancel the hook after early release to prevent duplicate cleanup at shutdown.

`net.hasor.cobble.SystemUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SystemUtils.registerShutdownHook(Callable<?>)` | `shutdownHook` | `AutoCloseable` |
| `SystemUtils.unregisterShutdownHook(Callable<?>)` | `shutdownHook` | `boolean` |

## Related guides {#related}

- [Read system properties](system.md)
- [Select a logger](logs.md)
- [Inspect exception causes](exceptions.md)
