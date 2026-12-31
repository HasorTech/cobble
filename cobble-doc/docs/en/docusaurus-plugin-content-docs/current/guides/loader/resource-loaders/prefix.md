---
slug: /guides/prefix
sidebar_position: 4
title: "Prefix loader · PrefixResourceLoader"
sidebar_label: "Prefix loader"
description: "Use PrefixResourceLoader to expose a conf directory as the resource root. Compare two lookups and trace a duplicated path prefix."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "Prefix loader", "PrefixResourceLoader", "PathResourceLoader", "exist", "scanResources"]
---

When components share a directory, give each a prefix loader so it can use names relative to its own subdirectory.

## Set a resource prefix {#prefix}

Wrap a loader with `PrefixResourceLoader` when a component asks for `app.xml` but the file lives at `conf/app.xml`. Configure that mapping once at startup.

Save the class as `src/main/java/PrefixDemo.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.providers.PathResourceLoader;
import net.hasor.cobble.loader.providers.PrefixResourceLoader;

public class PrefixDemo {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("resources");
        try {
            Files.createDirectories(dir.resolve("conf"));
            Files.createFile(dir.resolve("conf/app.xml"));
            try (var loader = new PrefixResourceLoader(new PathResourceLoader(dir.toFile()), "conf")) {
                System.out.println(loader.exist("app.xml"));
                System.out.println(loader.exist("conf/app.xml"));
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PrefixDemo
```

```text
true
false
```

A request for `app.xml` reaches the underlying loader as `conf/app.xml`. Supplying `conf/` again produces the missing path `conf/conf/app.xml`.

Keep callers on relative names. If the underlying `PathResourceLoader` already points to `conf`, request `app.xml` directly. Use a composite loader to prioritize multiple directories.

## Method reference {#api}

### Relative path view {#api-prefix-view}

The loader adds the prefix on lookup. During a scan, both the matching rule and the callback use the relative path with the prefix removed. See the [combined scan](resource-composition.md#prefixed-sources).

<details>
<summary>PrefixResourceLoader · 10 signatures</summary>

`net.hasor.cobble.loader.providers.PrefixResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `PrefixResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `PrefixResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |
| `PrefixResourceLoader.getResource(String)` | `resource` | `URL` |
| `PrefixResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `PrefixResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `PrefixResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `PrefixResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `PrefixResourceLoader.exist(String)` | `resource` | `boolean` |
| `PrefixResourceLoader.getManifest(String)` | `resource` | `Manifest` |
| `PrefixResourceLoader.close()` | `—` | `void` |

</details>

**Related guides**  [Composite loader](resource-composition.md) · [Isolation loader](visibility.md)
