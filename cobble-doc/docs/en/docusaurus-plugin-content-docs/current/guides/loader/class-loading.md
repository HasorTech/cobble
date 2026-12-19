---
slug: /guides/class-loading
sidebar_position: 3
title: "Class loading · CobbleClassScanner"
sidebar_label: "Class loading"
description: "Filter class names by ancestry and annotations with CobbleResourceScanner, inspect parent metadata through ClassMatcherContext and load classes."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "Class loading", "CobbleResourceScanner", "CobbleClassScanner", "ClassMatchers.subClassesOf", "getClassNamesSet", "getClassSet", "ClassLoader", "Select by bytecode metadata", "ClassMatcher", "matcher", "ClassMatcherContext", "getClassInfo"]
---

For a plugin inventory, collect names. To inspect constructors or annotations, resolve `Class` objects. Both examples scan the same dependency JAR with the same filter.

## Filter class names {#class-names}

For a plugin inventory, collect class names with `getClassNamesSet`. Limit the package first, then use `ClassMatchers.subClassesOf` to select subclasses of `AbstractResourceLoader`.

Save the class as `src/main/java/ClassDiscoveryDemo.java`.

```java
import java.io.File;
import net.hasor.cobble.loader.AbstractResourceLoader;
import net.hasor.cobble.loader.ClassMatchers;
import net.hasor.cobble.loader.CobbleResourceScanner;
import net.hasor.cobble.loader.providers.JarResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ClassDiscoveryDemo {
    public static void main(String[] args) throws Exception {
        var location = PathResourceLoader.class.getProtectionDomain().getCodeSource().getLocation();
        var jar = new File(location.toURI());
        try (var loader = new JarResourceLoader(jar)) {
            var scanner = new CobbleResourceScanner(loader);
            var names = scanner.getClassNamesSet(new String[]{"net.hasor.cobble.loader.providers"},
                    ClassMatchers.subClassesOf(AbstractResourceLoader.class));
            System.out.println(names.contains(PathResourceLoader.class.getName()));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassDiscoveryDemo
```

```text
true
```

The code source of `PathResourceLoader` locates the dependency JAR. The set contains its fully qualified name, so the check prints `true`. Compare dotted Java names.

This example expects a packaged dependency. If the IDE maps a module to a classes directory, scan that directory with `PathResourceLoader`. Switch to a scanner returning `Class` objects when you need reflection.

## Load matching classes {#load-classes}

Use `CobbleClassScanner.getClassSet` for reflection on constructors or annotations. Supply both a `ClassLoader` for type resolution and a resource loader for scanning entries.

Save the class as `src/main/java/ClassLoadingDemo.java`.

```java
import java.io.File;
import net.hasor.cobble.loader.AbstractResourceLoader;
import net.hasor.cobble.loader.ClassMatchers;
import net.hasor.cobble.loader.CobbleClassScanner;
import net.hasor.cobble.loader.providers.JarResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ClassLoadingDemo {
    public static void main(String[] args) throws Exception {
        var location = PathResourceLoader.class.getProtectionDomain().getCodeSource().getLocation();
        var jar = new File(location.toURI());
        try (var loader = new JarResourceLoader(jar)) {
            var scanner = new CobbleClassScanner(ClassLoadingDemo.class.getClassLoader(), loader);
            var types = scanner.getClassSet(new String[]{"net.hasor.cobble.loader.providers"},
                    ClassMatchers.subClassesOf(AbstractResourceLoader.class));
            System.out.println(types.contains(PathResourceLoader.class));
            System.out.println(types.stream().allMatch(AbstractResourceLoader.class::isAssignableFrom));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassLoadingDemo
```

```text
true
true
```

The first check finds the application's `PathResourceLoader.class`. The second uses `isAssignableFrom` to verify that every result is assignable to `AbstractResourceLoader`.

Here the application loader can see the dependency JAR. For an external plugin, check whether the chosen loader can resolve the plugin and its dependencies. Creating an instance still requires choosing a constructor.

## Select by bytecode metadata {#class-features}

Scan the module JAR itself. Test type and annotation features separately and resolve parent metadata through the context. A null input illustrates that the unrestricted predicate accepts any value.

Save as `src/main/java/ClassFeatures.java`.

```java
import java.io.File;
import java.util.Arrays;
import net.hasor.cobble.loader.AbstractResourceLoader;
import net.hasor.cobble.loader.ClassMatchers;
import net.hasor.cobble.loader.CobbleResourceScanner;
import net.hasor.cobble.loader.providers.JarResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ClassFeatures {
    public static void main(String[] args) throws Throwable {
        var location = PathResourceLoader.class.getProtectionDomain().getCodeSource().getLocation();
        try (var loader = new JarResourceLoader(new File(location.toURI()))) {
            var scanner = new CobbleResourceScanner(loader);
            String[] packages = {"net.hasor.cobble.loader.providers"};
            var byType = ClassMatchers.featureWith(AbstractResourceLoader.class);
            var marked = ClassMatchers.annotatedWith(Deprecated.class);
            var names = scanner.getClassNamesSet(packages, ctx -> {
                var info = ctx.getClassInfo();
                if (!info.className.equals(PathResourceLoader.class.getName())) return false;
                System.out.println(Arrays.asList(marked.matcher(ctx), byType.matcher(ctx)));
                return ctx.loadClass(info.superName) != null;
            });
            System.out.println(Arrays.asList(
                    names.contains(PathResourceLoader.class.getName()), ClassMatchers.any().test(null)));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassFeatures
```

```text
[false, true]
[true, true]
```

PathResourceLoader extends AbstractResourceLoader and has no Deprecated annotation.

## Method reference {#api}

### Class metadata {#api-bytecode}

Inspect type, ancestry and annotation metadata first. featureWith considers type relationships and annotations while annotatedWith checks annotations alone.

`net.hasor.cobble.loader.CobbleResourceScanner`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CobbleResourceScanner.getClassNamesSet(String[], ClassMatcher)` | `loadPackages, matcher` | `Set<String>` |
| `CobbleResourceScanner.loadClassInfo(String)` | `className` | `ClassInfo` |

`net.hasor.cobble.loader.ClassMatcher`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClassMatcher.matcher(ClassMatcherContext)` | `context` | `boolean` |

`net.hasor.cobble.loader.ClassMatcher.ClassMatcherContext`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClassMatcher.ClassMatcherContext.getClassInfo()` | `—` | `ClassInfo` |
| `ClassMatcher.ClassMatcherContext.loadClass(String)` | `className` | `ClassInfo` |

`net.hasor.cobble.loader.ClassMatchers`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClassMatchers.any()` | `—` | `Predicate<?>` |
| `ClassMatchers.featureWith(Class<?>)` | `annotationType` | `ClassMatcher` |
| `ClassMatchers.annotatedWith(Class<?>)` | `annotationType` | `ClassMatcher` |
| `ClassMatchers.subClassesOf(Class<?>)` | `superclass` | `ClassMatcher` |

### Resolving class objects {#api-classes}

Load Class objects when reflection is needed. Package filters constrain candidates and the parent loader resolves shared types.

`net.hasor.cobble.loader.CobbleClassScanner`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `CobbleClassScanner.getClassSet(String[], Class<?>)` | `loadPackages, matcherType` | `Set<Class<?>>` |
| `CobbleClassScanner.getClassSet(ClassMatcher)` | `matcher` | `Set<Class<?>>` |
| `CobbleClassScanner.getClassSet(String[], ClassMatcher)` | `loadPackages, matcher` | `Set<Class<?>>` |

`net.hasor.cobble.loader.ResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ResourceLoader.toClassLoader(ClassLoader)` | `parent` | `CobbleClassLoader` |

`net.hasor.cobble.loader.AbstractResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractResourceLoader.toClassLoader(ClassLoader)` | `parent` | `CobbleClassLoader` |

**Related guides**  [Class isolation](class-isolation.md)
