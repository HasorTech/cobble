---
slug: /guides/class-isolation
sidebar_position: 4
title: "Class isolation · CobbleClassLoader"
sidebar_label: "Class isolation"
description: "Load a class through two CobbleClassLoader instances, compare defining loaders and diagnose ClassCastException when plugins share interfaces."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "Class isolation", "CobbleClassLoader", "addIncludePackages", "ClassCastException", "ClassPathResourceLoader", "Isolation state and resource ownership", "getResourceLoader"]
---

When two plugins ship the same library, decide which types they should share. For file visibility, see [Isolation loader](resource-loaders/visibility.md).

## Isolate same-named classes {#class-identity}

Two plugins can use the same class name yet hold distinct types. Use `addIncludePackages` on both loaders to load the example class separately and compare their defining loaders.

Save the class as `src/main/java/ClassIsolationDemo.java`.

```java
import net.hasor.cobble.loader.CobbleClassLoader;
import net.hasor.cobble.loader.providers.ClassPathResourceLoader;

public class ClassIsolationDemo {
    public static void main(String[] args) throws Exception {
        var parent = ClassIsolationDemo.class.getClassLoader();
        try (var source = new ClassPathResourceLoader(parent)) {
            var a = new CobbleClassLoader(parent, source);
            var b = new CobbleClassLoader(parent, source);
            String name = "net.hasor.cobble.StringUtils";
            a.addIncludePackages(name);
            b.addIncludePackages(name);
            var left = a.loadClass(name);
            var right = b.loadClass(name);
            System.out.println(left.getName().equals(right.getName()));
            System.out.println(left == right);
            System.out.println(left.getClassLoader() == a);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassIsolationDemo
```

```text
true
false
true
```

The names match, but `left == right` is `false`. The last line confirms that `a` defined the left class. JVM type identity includes both the binary name and the defining loader.

Let a common parent load the contract used by the host and plugins. Isolate private implementations only. For a `ClassCastException` involving identical names, inspect `getClassLoader()` on both sides.

## Isolation state and resource ownership {#loader-owner}

Convert a directory loader to a class loader and inspect ownership and initial isolation. Exclude a shared package and inspect local resource enumeration and streams.

Save as `src/main/java/LoaderOwner.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class LoaderOwner {
    public static void main(String[] args) throws Throwable {
        Path dir = Files.createTempDirectory("owner");
        try (ResourceLoader source = new PathResourceLoader(dir.toFile())) {
            Files.writeString(dir.resolve("id.txt"), "7");
            var loader = source.toClassLoader(LoaderOwner.class.getClassLoader());
            System.out.println(Arrays.asList(
                    loader.getResourceLoader() == source,
                    loader.getOwner() == loader,
                    loader.isIsolation()));
            loader.asIsolation();
            loader.addExcludePackages("demo.shared");
            System.out.println(Arrays.asList(
                    loader.isIsolation(), Collections.list(loader.findResources("id.txt")).size()));
            try (var in = loader.getResourceAsStream("id.txt")) {
                System.out.println((char) in.read());
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LoaderOwner
```

```text
[true, true, false]
[true, 1]
7
```

## Method reference {#api}

### Isolation policy {#api-isolation}

Inspect loader ownership after enabling isolation. Inclusion and exclusion rules control class resolution. Resources can be opened as streams or enumerated as URLs.

`net.hasor.cobble.loader.CobbleClassLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CobbleClassLoader.getResourceLoader()` | `—` | `ResourceLoader` |
| `CobbleClassLoader.getOwner()` | `—` | `CobbleClassLoader` |
| `CobbleClassLoader.isIsolation()` | `—` | `boolean` |
| `CobbleClassLoader.asIsolation()` | `—` | `void` |
| `CobbleClassLoader.addIncludePackages(String)` | `packageOrClass` | `void` |
| `CobbleClassLoader.addExcludePackages(String)` | `packageOrClass` | `void` |
| `CobbleClassLoader.findResources(String)` | `resource` | `Enumeration<URL>` |
| `CobbleClassLoader.getResourceAsStream(String)` | `resource` | `InputStream` |

**Related guides**  [Class loading](class-loading.md) · [Isolation loader](resource-loaders/visibility.md)
