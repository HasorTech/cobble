---
slug: /guides/resource-composition
sidebar_position: 5
title: "Composite loader · MultiResourceLoader"
sidebar_label: "Composite loader"
description: "Resolve duplicate names with MultiResourceLoader. Compare one result with all matches and inspect relative paths and scans after adding a prefix."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "Composite loader", "MultiResourceLoader", "PathResourceLoader", "getResources", "getResourceAsStream", "Relative paths over combined resources", "MergedLoader", "findLoader", "addLoader"]
---

A composite loader exposes several sources through one lookup. Use the same file name in two directories to verify precedence.

## Prioritize multiple loaders {#lookup-order}

Put the deployment directory before the defaults. `MultiResourceLoader` checks sources in order and opens a single stream from the first match.

Save the class as `src/main/java/ResourceCompositionDemo.java`.

```java
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.providers.MultiResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ResourceCompositionDemo {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("resources");
        try {
            var a = Files.createDirectory(dir.resolve("a"));
            var b = Files.createDirectory(dir.resolve("b"));
            Files.writeString(a.resolve("key"), "first");
            Files.writeString(b.resolve("key"), "second");
            try (var loader = new MultiResourceLoader(
                    new PathResourceLoader(a.toFile()), new PathResourceLoader(b.toFile()));
                 var in = loader.getResourceAsStream("key")) {
                System.out.println(new String(in.readAllBytes(), StandardCharsets.UTF_8));
                System.out.println(loader.getResources("key").size());
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ResourceCompositionDemo
```

```text
first
2
```

Both `a` and `b` contain `key`. The stream reads `first`, while `getResources` finds two locations. The second file remains available.

Inspect the URLs returned by `getResources("key")` and check loader order. To merge settings, read each file and decide which value wins for duplicate keys.

## Relative paths over combined resources {#prefixed-sources}

Scanning the composite loader with the prefix `conf` finds `conf/item.txt`. Wrap it in a `PrefixResourceLoader` rooted at `conf/` to use relative paths for both lookups and scans. Now a scan with the prefix `item` passes `item.txt` to the callback.

Save as `src/main/java/PrefixedSources.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.Scanner;
import net.hasor.cobble.loader.providers.MergedLoader;
import net.hasor.cobble.loader.providers.MultiResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;
import net.hasor.cobble.loader.providers.PrefixResourceLoader;

public class PrefixedSources {
    public static void main(String[] args) throws Throwable {
        Path dir = Files.createTempDirectory("combined");
        try (var multi = new MultiResourceLoader(new PathResourceLoader(dir.toFile()));
             var prefix = new PrefixResourceLoader(multi, "conf")) {
            Files.createDirectory(dir.resolve("conf"));
            Files.writeString(dir.resolve("conf/item.txt"), "abc");
            MergedLoader routes = multi;
            System.out.println(routes.findLoader("conf/item.txt") != null);
            for (ResourceLoader source : List.of(multi, prefix)) {
                String key = source == multi ? "conf/item.txt" : "item.txt";
                System.out.println(Arrays.asList(
                        source.exist(key), source.getResource(key) != null, source.getResourceSize(key)));
                System.out.println(Arrays.asList(
                        source.getResources(key).size(), source.getManifest(key) != null));
                try (var in = source.getResourceAsStream(key)) {
                    System.out.println((char) in.read());
                }
                for (var in : source.getResourcesAsStream(key)) {
                    try (in) {
                        System.out.println(in.read() == 'a');
                    }
                }
                String[] paths = {source == multi ? "conf" : "item"};
                Scanner<String> file = e -> e.getName().endsWith(".txt") ? e.getName() : null;
                System.out.println(source.scanOneResource(MatchType.Prefix, file, paths));
                System.out.println(source.scanResources(MatchType.Prefix, file, paths));
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PrefixedSources
```

```text
true
[true, true, 3]
[1, false]
a
true
conf/item.txt
[conf/item.txt]
[true, true, 3]
[1, false]
a
true
item.txt
[item.txt]
```

## Method reference {#api}

### Routing and aggregation {#api-routing}

Use findLoader to identify a source. Enumerate all results to detect collisions. Loader order affects a single lookup.

`net.hasor.cobble.loader.providers.MergedLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MergedLoader.findLoader(String)` | `resource` | `ResourceLoader` |

<details>
<summary>MultiResourceLoader · 12 signatures</summary>

`net.hasor.cobble.loader.providers.MultiResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MultiResourceLoader.addLoader(ResourceLoader)` | `loader` | `void` |
| `MultiResourceLoader.findLoader(String)` | `resource` | `ResourceLoader` |
| `MultiResourceLoader.getResource(String)` | `resource` | `URL` |
| `MultiResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `MultiResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `MultiResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `MultiResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `MultiResourceLoader.exist(String)` | `resource` | `boolean` |
| `MultiResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `MultiResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |
| `MultiResourceLoader.getManifest(String)` | `resource` | `Manifest` |
| `MultiResourceLoader.close()` | `—` | `void` |

</details>

**Related guides**  [Isolation loader](visibility.md) · [Resource scanning](../scan-match.md)
