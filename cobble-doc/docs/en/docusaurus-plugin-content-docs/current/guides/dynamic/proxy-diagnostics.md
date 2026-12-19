---
slug: /guides/proxy-diagnostics
sidebar_position: 6
title: "Proxy diagnostics"
sidebar_label: "Proxy diagnostics"
description: "Identify the original type, proxy and generated class. Diagnose construction errors, inspect debug output and test generated property access."
keywords: ["Cobble", "Java 17", "Dynamic proxies", "Proxy diagnostics", "cobble-dynamic", "Proxy.isProxyObject", "Proxy.getPrototypeType", "Proxy.buildProxyClass", "DynamicConfig", "IllegalArgumentException", "final class", "Inspect generated types", "Proxy", "getPrototypeType", "hasChange"]
---

If you have an instance, check whether it is a Cobble proxy and inspect its prototype. If creation failed, start with the call that threw the exception.

## Identify a proxy {#identify-proxy}

Check `Proxy.isProxyObject` before looking up business metadata. For a Cobble proxy, use `Proxy.getPrototypeType` to find the prototype class.

Save the class as `src/main/java/ProxyTypeDemo.java`.

```java
import net.hasor.cobble.dynamic.Proxy;

public class ProxyTypeDemo {
    public static class Service {
        public String name() {
            return "orders";
        }
    }

    public static void main(String[] args) throws Exception {
        Service original = new Service();
        Service proxy = Proxy.newProxyInstance(original,
                m -> m.getName().equals("name"),
                call -> call.proceed());
        System.out.println(Proxy.isProxyObject(original));
        System.out.println(Proxy.isProxyObject(proxy));
        System.out.println(Proxy.getPrototypeType(proxy).getSimpleName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyTypeDemo
```

```text
false
true
Service
```

The original object returns `false` and the proxy returns `true`. The last line prints the prototype name `Service`. Use that class to inspect business methods and annotations.

### Keep interception active {#type-vs-instance}

`getPrototypeType` returns type information. After inspecting metadata, send business calls to the proxy instance. Calling the original directly bypasses its interceptors.

## Diagnose proxy generation {#generation-failure}

First check whether the target can be subclassed. The example deliberately uses the final class `String` to trigger an error, then tests property generation with an independent `DynamicConfig`.

Save the class as `src/main/java/ProxyDiagnosticsDemo.java`.

```java
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.Proxy;

public class ProxyDiagnosticsDemo {
    public static void main(String[] args) throws Exception {
        var config = new DynamicConfig();
        try {
            Proxy.buildProxyClass(new DynamicConfig(String.class));
        } catch (IllegalArgumentException error) {
            System.out.println(error.getClass().getSimpleName());
        }
        config.addProperty("count", int.class);
        var type = Proxy.buildProxyClass(config);
        System.out.println(type.getMethod("getCount").getReturnType().getName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyDiagnosticsDemo
```

```text
IllegalArgumentException
int
```

The first line reports the caught `IllegalArgumentException`. The second shows the `int` return type of `getCount()` on a different generated class, confirming primitive property support.

### Locate the failing step {#failure-stage}

For a failure in `buildProxyClass`, check superclass modifiers. If `getConstructor()` fails, check for a public no-argument constructor. For `getMethod` failures, verify the accessor name, parameter types and access mode.

## Inspect generated types {#generated-type}

Set a fresh temporary directory for debug output before generation. Compare the original and generated types, then remove only this example's directory.

Save as `src/main/java/GeneratedType.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.Proxy;
import net.hasor.cobble.io.FileUtils;

public class GeneratedType {
    public static void main(String[] args) throws Throwable {
        Path dir = Files.createTempDirectory("proxy-debug");
        try {
            var cfg = new DynamicConfig(Service.class);
            cfg.setDebugOutputDir(dir.toFile());
            cfg.addProperty("tag", String.class);
            var type = Proxy.buildProxyClass(cfg);
            var bean = type.getConstructor().newInstance();
            BeanUtils.writeProperty(bean, "tag", "demo");
            System.out.println(Arrays.asList(
                    Proxy.isDynamicObject(bean), BeanUtils.readProperty(bean, "tag")));
            System.out.println(Arrays.asList(
                    Proxy.isProxyClass(Service.class),
                    Proxy.isProxyClass(type),
                    Proxy.isDynamicClass(type)));
            var wrapped = Proxy.newProxyInstance(new Service(), m -> true, call -> call.proceed());
            System.out.println(Proxy.isProxyClass(wrapped.getClass()));
            System.out.println(Proxy.isProxyClass(Proxy.buildInstanceClass(cfg)));
            try (var files = Files.walk(dir)) {
                System.out.println(files.anyMatch(f -> f.toString().endsWith(".class")));
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }

    public static class Service {}
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=GeneratedType
```

```text
[true, demo]
[false, false, true]
true
true
true
```

The type with an added property satisfies isDynamicClass. Both an object wrapper and the type produced by buildInstanceClass satisfy isProxyClass.

## Method reference {#api}

### Prototype and generation details {#api-identity}

Test wrapped instances, proxy classes and dynamic types separately. Set the debug directory before generating a type to inspect its files.

`net.hasor.cobble.dynamic.Proxy`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Proxy.getPrototypeType(Object)` | `instance` | `Class<?>` |
| `Proxy.getPrototypeType(Class<?>)` | `targetType` | `Class<?>` |
| `Proxy.isProxyObject(Object)` | `instance` | `boolean` |
| `Proxy.isDynamicObject(Object)` | `instance` | `boolean` |
| `Proxy.isProxyClass(Class<?>)` | `targetType` | `boolean` |
| `Proxy.isDynamicClass(Class<?>)` | `targetType` | `boolean` |

`net.hasor.cobble.dynamic.DynamicConfig`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DynamicConfig.hasChange()` | `—` | `boolean` |
| `DynamicConfig.getSuperClass()` | `—` | `Class<?>` |
| `DynamicConfig.setDebugOutputDir(File)` | `debugOutputDir` | `void` |

## Related guides {#related}

- [Inspect inheritance](../lang/reflection/class-inspection.md)
- [Object proxy](dynamic-proxy.md)
- [Add dynamic properties](extensions/dynamic-properties.md)
