---
slug: /guides/visibility
sidebar_position: 6
title: "Isolation loader · ExportResourceLoader / ImportResourceLoader"
sidebar_label: "Isolation loader"
description: "Control plugin visibility with ExportResourceLoader and ImportResourceLoader. Check lookups, scans and streams and import SPI service declarations."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "Isolation loader", "ExportResourceLoader", "ImportResourceLoader", "setExportAll", "addExport", "importResources", "Inspect visibility from both sides", "Import by SPI service name", "isExportAll", "ResourceLoader", "scanServices"]
---

Two loaders cooperate to isolate resources. The provider chooses public paths with `ExportResourceLoader`. The consumer imports them through `ImportResourceLoader`.

## Control resource visibility {#resource-visibility}

On the provider, disable full export with `setExportAll(false)` and expose `api/` with `addExport("api")`. On the consumer, call `importResources(export)` to connect to that restricted source.

Save the class as `src/main/java/VisibilityDemo.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.providers.ExportResourceLoader;
import net.hasor.cobble.loader.providers.ImportResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class VisibilityDemo {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("resources");
        try {
            Files.createDirectory(dir.resolve("api"));
            Files.createFile(dir.resolve("api/public.txt"));
            Files.createFile(dir.resolve("internal.txt"));
            try (var export = new ExportResourceLoader(new PathResourceLoader(dir.toFile()));
                 var imports = new ImportResourceLoader()) {
                export.setExportAll(false);
                export.addExport("api");
                System.out.println(export.exist("api/public.txt"));
                System.out.println(imports.exist("api/public.txt"));
                imports.importResources(export);
                System.out.println(imports.exist("api/public.txt"));
                System.out.println(imports.exist("internal.txt"));
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=VisibilityDemo
```

```text
true
false
true
false
```

The exporter finds `api/public.txt`. The consumer cannot see it until the import. After importing, the consumer finds the public file while `internal.txt` at the root remains hidden.

## Scope of isolation {#scope}

These rules govern lookups through this loader path. Code with the original directory loader can still read the files. Protect sensitive data with filesystem permissions and process isolation.

## Inspect visibility from both sides {#visible-resources}

Use identical lookup and scan conditions on both sides. Compare single lookups, enumeration, streams and scanning for a published file.

Save as `src/main/java/VisibleResources.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.Scanner;
import net.hasor.cobble.loader.providers.ExportResourceLoader;
import net.hasor.cobble.loader.providers.ImportResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class VisibleResources {
    public static void main(String[] args) throws Throwable {
        Path dir = Files.createTempDirectory("exports");
        try (var export = new ExportResourceLoader(new PathResourceLoader(dir.toFile()));
             var imports = new ImportResourceLoader()) {
            Files.createDirectory(dir.resolve("api"));
            String key = "api/id.txt";
            Files.writeString(dir.resolve(key), "7");
            export.setExportAll(false);
            export.addExport("api");
            imports.importResources(export);
            System.out.println(Arrays.asList(
                    export.isExportAll(), export.getExportSet().size(), imports.getAllPackages().size()));
            System.out.println(imports.findLoader(key) != null);
            for (ResourceLoader source : List.of(export, imports)) {
                System.out.println(Arrays.asList(
                        source.getResource(key) != null,
                        source.getResourceSize(key),
                        source.getManifest(key) != null));
                try (var in = source.getResourceAsStream(key)) {
                    System.out.println((char) in.read());
                }
                System.out.println(source.getResources(key).size());
                for (var stream : source.getResourcesAsStream(key)) {
                    try (stream) {
                        System.out.println(stream.read() == '7');
                    }
                }
                String[] paths = {"api"};
                Scanner<String> file = e -> key.equals(e.getName()) ? key : null;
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
mvn -q compile exec:java -Dexec.mainClass=VisibleResources
```

```text
[false, 1, 1]
true
[true, 1, false]
7
1
true
api/id.txt
[api/id.txt]
[true, 1, false]
7
1
true
api/id.txt
[api/id.txt]
```

The scan returns api/id.txt. Include the exported directory in the lookup key.

## Import by SPI service name {#service-imports}

This section uses the [development build](../index.md#development). Write duplicate declarations under META-INF/services and check comment removal and deduplication. Scanning returns class names. Import and export rules do not instantiate providers.

Save as `src/main/java/ServiceImports.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.providers.ExportResourceLoader;
import net.hasor.cobble.loader.providers.ImportResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ServiceImports {
    public static void main(String[] args) throws Throwable {
        Path dir = Files.createTempDirectory("spi");
        String key = "META-INF/services/demo.Greeting";
        try (ResourceLoader source = new PathResourceLoader(dir.toFile());
             var export = new ExportResourceLoader(source);
             var imports = new ImportResourceLoader()) {
            Files.createDirectories(dir.resolve("META-INF/services"));
            Files.writeString(dir.resolve(key), "demo.Hello # greeting\ndemo.Hello\n");
            System.out.println(source.scanServices("demo."));
            export.setExportAll(false);
            System.out.println(Arrays.asList(export.exportServices("demo."), export.exist(key)));
            System.out.println(Arrays.asList(
                    imports.importServices("demo.", source), imports.exist(key)));
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ServiceImports
```

```text
{demo.Greeting=[demo.Hello]}
[true, true]
[true, true]
```

No implementation class is supplied here. Successful import establishes a rule but does not prove the class can be loaded.

## Method reference {#api}

### Export rules {#api-export}

Disable full export before listing public paths. Verify visibility through enumeration and scans as well as direct lookup.

<details>
<summary>ExportResourceLoader · 14 signatures</summary>

`net.hasor.cobble.loader.providers.ExportResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ExportResourceLoader.isExportAll()` | `—` | `boolean` |
| `ExportResourceLoader.setExportAll(boolean)` | `exportAll` | `void` |
| `ExportResourceLoader.addExport(String)` | `exportResources` | `void` |
| `ExportResourceLoader.getExportSet()` | `—` | `Set<String>` |
| `ExportResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `ExportResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |
| `ExportResourceLoader.getResource(String)` | `resource` | `URL` |
| `ExportResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `ExportResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `ExportResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `ExportResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `ExportResourceLoader.exist(String)` | `resource` | `boolean` |
| `ExportResourceLoader.getManifest(String)` | `resource` | `Manifest` |
| `ExportResourceLoader.close()` | `—` | `void` |

</details>

### Import paths and order {#api-imports}

Supply paths and ordering when importing multiple sources. Check the resolved loader for a particular name with findLoader.

<details>
<summary>ImportResourceLoader · 16 signatures</summary>

`net.hasor.cobble.loader.providers.ImportResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ImportResourceLoader.importResources(ResourceLoader)` | `loader` | `void` |
| `ImportResourceLoader.importResources(int, ResourceLoader)` | `order, loader` | `void` |
| `ImportResourceLoader.importResources(String, ResourceLoader)` | `importPath, loader` | `void` |
| `ImportResourceLoader.importResources(int, String, ResourceLoader)` | `order, importPath, loader` | `void` |
| `ImportResourceLoader.getAllPackages()` | `—` | `Set<String>` |
| `ImportResourceLoader.findLoader(String)` | `resource` | `ResourceLoader` |
| `ImportResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `ImportResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |
| `ImportResourceLoader.getResource(String)` | `resource` | `URL` |
| `ImportResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `ImportResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `ImportResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `ImportResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `ImportResourceLoader.exist(String)` | `resource` | `boolean` |
| `ImportResourceLoader.getManifest(String)` | `resource` | `Manifest` |
| `ImportResourceLoader.close()` | `—` | `void` |

</details>

### Service descriptors {#api-spi}

Pass a service interface name prefix. Scanning skips blank lines and comments and groups distinct providers by service. Verify the implementation files separately.

`net.hasor.cobble.loader.ResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ResourceLoader.scanServices(String)` (development only) | `servicePrefix` | `Map<String, Set<String>>` |

`net.hasor.cobble.loader.AbstractResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractResourceLoader.scanServices(String)` (development only) | `servicePrefix` | `Map<String, Set<String>>` |

`net.hasor.cobble.loader.providers.ExportResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ExportResourceLoader.exportServices(String)` (development only) | `servicePrefix` | `boolean` |

`net.hasor.cobble.loader.providers.ImportResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ImportResourceLoader.importServices(String, ResourceLoader)` (development only) | `servicePrefix, loader` | `boolean` |

**Related guides**  [Resource scanning](../scan-match.md) · [Class isolation](../class-isolation.md)
