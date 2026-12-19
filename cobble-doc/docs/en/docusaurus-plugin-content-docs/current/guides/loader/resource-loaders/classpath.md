---
slug: /guides/classpath
sidebar_position: 1
title: "Classpath loader · ClassPathResourceLoader"
sidebar_label: "Classpath loader"
description: "Locate a classpath resource with ResourcesUtils and read its header with ClassPathResourceLoader. Compare bundled files, directories and standalone JARs."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "Classpath loader", "ResourcesUtils", "ClassPathResourceLoader", "getResource", "exist", "getResourceAsStream", "HexUtils", "CAFEBABE", "ResourceLoader", "AbstractResourceLoader", "getClassLoader"]
---

Read bundled resources from the classpath. Check that the name resolves, then open a stream to read the content.

## Locate a classpath resource {#locate}

Use `ResourcesUtils.getResource` when you know the resource name and need a URL. Create a loader to check existence or open several files from the same source.

Save the class as `src/main/java/ResourceSourcesDemo.java`.

```java
import net.hasor.cobble.ResourcesUtils;
import net.hasor.cobble.loader.providers.ClassPathResourceLoader;

public class ResourceSourcesDemo {
    public static void main(String[] args) throws Exception {
        String path = "net/hasor/cobble/StringUtils.class";
        System.out.println(ResourcesUtils.getResource(path) != null);
        try (var loader = new ClassPathResourceLoader()) {
            System.out.println(loader.exist(path));
            System.out.println(loader.exist("missing/app.properties"));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ResourceSourcesDemo
```

```text
true
true
false
```

Both lookups find `StringUtils.class` in a dependency. The URL is present and the loader confirms the entry exists. The last check uses a missing path.

## Read the resource {#read}

Use `getResourceAsStream` to read bytes from a packaged resource. You can leave the JAR intact and avoid converting a resource URL to a file path.

Save the class as `src/main/java/ClasspathDemo.java`.

```java
import net.hasor.cobble.codec.HexUtils;
import net.hasor.cobble.loader.providers.ClassPathResourceLoader;

public class ClasspathDemo {
    public static void main(String[] args) throws Exception {
        try (var loader = new ClassPathResourceLoader();
             var in = loader.getResourceAsStream("net/hasor/cobble/StringUtils.class")) {
            if (in == null) {
                throw new IllegalStateException("StringUtils.class missing from classpath");
            }
            System.out.println(HexUtils.bytes2hex(in.readNBytes(4)));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClasspathDemo
```

```text
CAFEBABE
```

`readNBytes(4)` reads just the header. `HexUtils.bytes2hex` displays the four bytes as `CAFEBABE`, the magic number of a Java class file.

Start at the classpath root. A file under `src/main/resources/db/app.properties` typically ships as `db/app.properties`. Check the exact case and packaged path, then handle a `null` stream before reading.

## Files outside the classpath {#choose-source}

Use `PathResourceLoader` for a deployment directory and `JarResourceLoader` for a standalone JAR outside the classpath. Both accept resource names relative to their root.

## Method reference {#api}

### Resource lookup contract {#api-resource-access}

Single lookups resolve one resource. Plural forms expose duplicate names. A negative size means the length is unknown. Close every returned stream.

`net.hasor.cobble.loader.ResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ResourceLoader.getResource(String)` | `resource` | `URL` |
| `ResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `ResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `ResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `ResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `ResourceLoader.exist(String)` | `resource` | `boolean` |
| `ResourceLoader.getManifest(String)` | `resource` | `Manifest` |

`net.hasor.cobble.loader.AbstractResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractResourceLoader.close()` | `—` | `void` |

### Class loader sources {#api-class-path}

Supply a class loader to constrain the search. Resolve a URL before opening a stream or checking a manifest. Length alone cannot prove existence.

<details>
<summary>ClassPathResourceLoader · 10 signatures</summary>

`net.hasor.cobble.loader.providers.ClassPathResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClassPathResourceLoader.getClassLoader()` | `—` | `ClassLoader` |
| `ClassPathResourceLoader.getResource(String)` | `resource` | `URL` |
| `ClassPathResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `ClassPathResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `ClassPathResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `ClassPathResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `ClassPathResourceLoader.exist(String)` | `resource` | `boolean` |
| `ClassPathResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `ClassPathResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |
| `ClassPathResourceLoader.getManifest(String)` | `resource` | `Manifest` |

</details>

**Related guides**  [Directory loader](external.md) · [JAR loader](resource-loading.md)
