---
slug: /guides/functions
sidebar_position: 6
title: "Propagate callback exceptions · EFunction"
sidebar_label: "Propagate callback exceptions"
description: "Call eApply directly when a checked exception is part of the contract. Through Function.apply the exception is wrapped. Inspect the cause of the runtime exception."
keywords: ["Cobble", "Java 17", "Runtime", "Diagnostics", "Propagate callback exceptions", "cobble-lang", "EFunction", "isEmpty", "eApply", "apply", "Checked actions", "Callable", "EConsumer", "eAccept", "eGet"]
---

## Run the example {#example}

Save the class as `src/main/java/FunctionsDemo.java`.

```java
import java.io.IOException;
import net.hasor.cobble.function.EFunction;

public class FunctionsDemo {
    public static void main(String[] args) throws Exception {
        EFunction<String, Integer, IOException> size = s -> {
            if (s.isEmpty()) {
                throw new IOException("empty");
            }
            return s.length();
        };
        System.out.println(size.eApply("abc"));
        try {
            size.apply("");
        } catch (RuntimeException ex) {
            System.out.println(ex.getCause().getMessage());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FunctionsDemo
```

## Reading the result {#result}

```text
3
empty
```

Through Function.apply the exception is wrapped. Inspect the cause of the runtime exception.

## Checked actions {#checked-actions}

Separate supplying, consuming and running a task. Compare the checked entry points with the standard functional interfaces.

Save as `src/main/java/CheckedActions.java`.

```java
import java.io.IOException;
import net.hasor.cobble.function.Callable;
import net.hasor.cobble.function.EConsumer;
import net.hasor.cobble.function.ESupplier;

public class CheckedActions {
    public static void main(String[] args) throws Exception {
        ESupplier<String, IOException> source = () -> "ok";
        EConsumer<String, IOException> sink = value -> System.out.println(value);
        Callable task = () -> sink.eAccept(source.eGet());
        task.run();
        sink.accept(source.get());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CheckedActions
```

```text
ok
ok
```

## Method reference {#api}

### Checked exceptions and release {#api-checked-exceptions-and-release}

Use e-prefixed entry points to pass checked failures. Account for wrapping through standard functional interfaces. The owner invokes Release during cleanup.

`net.hasor.cobble.function.EConsumer`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EConsumer.accept(T)` | `t` | `void` |
| `EConsumer.eAccept(T)` | `t` | `void` |

`net.hasor.cobble.function.EFunction`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `EFunction.apply(T)` | `t` | `R` |
| `EFunction.eApply(T)` | `t` | `R` |

`net.hasor.cobble.function.ESupplier`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ESupplier.eGet()` | — | `T` |
| `ESupplier.get()` | — | `T` |

`net.hasor.cobble.function.Callable`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Callable.run()` | — | `void` |

`net.hasor.cobble.function.Release`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Release.release()` | — | `void` |

## Related guides {#related}

- [Select a logger](logs.md)
- [Inspect exception causes](exceptions.md)
- [Read system properties](system.md)
