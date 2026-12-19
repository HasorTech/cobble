---
slug: /guides/system
sidebar_position: 1
title: "Read system properties · SystemUtils"
sidebar_label: "Read system properties"
description: "Cobble SystemUtils · Read JVM system properties with getSystemProperty. Supply a second argument for a local default when a launch property is absent."
keywords: ["Cobble", "Java 17", "Runtime", "JVM", "Read system properties", "cobble-lang", "SystemUtils", "getSystemProperty", "Runtime flags", "isAndroid"]
---

## Run the example {#example}

Save the class as `src/main/java/SystemDemo.java`.

```java
import net.hasor.cobble.SystemUtils;

public class SystemDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(SystemUtils.getSystemProperty("java.version") != null);
        System.out.println(SystemUtils.getSystemProperty("demo.missing.key", "local"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SystemDemo
```

## Reading the result {#result}

```text
true
local
```

Supply a second argument for a local default when a launch property is absent.

## Runtime flags {#runtime-flags}

Collect platform flags in a diagnostic map. Check field count and version availability because flag values vary by host.

Save as `src/main/java/RuntimeFlags.java`.

```java
import java.util.Arrays;
import java.util.Map;
import net.hasor.cobble.SystemUtils;

public class RuntimeFlags {
    public static void main(String[] args) throws Exception {
        var flags = Map.of("android", SystemUtils.isAndroid(), "ikvm", SystemUtils.isIkvmDotNet(),
                "j9", SystemUtils.isJ9Jvm(), "mac", SystemUtils.isOsx(), "windows", SystemUtils.isWindows(),
                "superuser", SystemUtils.isSupperUser());
        System.out.println(Arrays.asList(flags.size(), SystemUtils.getJavaVersion() > 0));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RuntimeFlags
```

```text
[6, true]
```

## Method reference {#api}

### Runtime platform {#api-runtime-platform}

Use a fallback for missing system properties. Platform probes help choose compatibility paths. Handle failures on actual resource access.

`net.hasor.cobble.SystemUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SystemUtils.getJavaVersion()` | — | `int` |
| `SystemUtils.getSystemProperty(String)` | `key` | `String` |
| `SystemUtils.getSystemProperty(String, String)` | `key, defaultValue` | `String` |
| `SystemUtils.isAndroid()` | — | `boolean` |
| `SystemUtils.isIkvmDotNet()` | — | `boolean` |
| `SystemUtils.isJ9Jvm()` | — | `boolean` |
| `SystemUtils.isOsx()` | — | `boolean` |
| `SystemUtils.isSupperUser()` | — | `boolean` |
| `SystemUtils.isWindows()` | — | `boolean` |

## Related guides {#related}

- [Register shutdown hooks](shutdown.md)
- [Select a logger](logs.md)
- [Inspect exception causes](exceptions.md)
