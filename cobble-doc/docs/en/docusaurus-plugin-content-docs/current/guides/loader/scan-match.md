---
slug: /guides/scan-match
sidebar_position: 2
title: "Resource scanning · MatchType"
sidebar_label: "Resource scanning"
description: "Scan directories with PathResourceLoader, match prefixes and suffixes and use a callback to keep nested configuration files in recursive results."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "Resource scanning", "MatchType.Prefix", "MatchType.Suffix", "MatchType.None", "PathResourceLoader", "ScanEvent", "scanResources", "Inspect a scan event", "ResourceLoader", "AbstractResourceLoader", "Scanner", "found"]
---

Use `scanResources` to find relative paths from partial names. Start with files in one directory, then search nested directories.

## Match prefixes and suffixes {#match-rule}

Match `app` as a prefix to collect several formats for one application. Match `.xml` as a suffix to select XML files. Both scans use `ScanEvent::getName` to collect paths.

Save the class as `src/main/java/ScanMatchDemo.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ScanEvent;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ScanMatchDemo {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("resources");
        try {
            Files.createFile(dir.resolve("app.xml"));
            Files.createFile(dir.resolve("app.txt"));
            try (var loader = new PathResourceLoader(dir.toFile())) {
                var names = loader.scanResources(MatchType.Prefix, ScanEvent::getName, new String[]{"app"});
                System.out.println(names.stream().sorted().toList());
                System.out.println(loader.scanResources(MatchType.Suffix, ScanEvent::getName, new String[]{".xml"}));
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ScanMatchDemo
```

```text
[app.txt, app.xml]
[app.xml]
```

The prefix matches `app.txt` and `app.xml`. Sorting keeps the output independent of filesystem order. Only `app.xml` matches the suffix.

## Scan directories recursively {#scan-directory}

`PathResourceLoader` scans subdirectories recursively, so a `.properties` suffix filter matches `db/app.properties`. You can also use `MatchType.None` and filter files in the callback, as shown below. Returning `null` excludes a file from the results.

Save as `src/main/java/DirectoryDemo.java`.

```java
import java.nio.file.Files;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class DirectoryDemo {
    public static void main(String[] args) throws Exception {
        var root = Files.createTempDirectory("config");
        try {
            Files.createDirectory(root.resolve("db"));
            Files.createFile(root.resolve("db/app.properties"));
            Files.createFile(root.resolve("readme.txt"));
            try (var loader = new PathResourceLoader(root.toFile())) {
                var names = loader.scanResources(MatchType.None,
                        file -> file.getName().endsWith(".properties") ? file.getName() : null,
                        new String[0]);
                names.forEach(System.out::println);
            }
        } finally {
            FileUtils.deleteDirectory(root.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DirectoryDemo
```

```text
db/app.properties
```

The result retains the `db/` prefix and excludes `readme.txt` at the root.

## Inspect a scan event {#inspect-entry}

Inspect the name, URI and size inside the scan callback. Read and close the stream there and return just the selected text.

Save as `src/main/java/InspectEntry.java`.

```java
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class InspectEntry {
    public static void main(String[] args) throws Throwable {
        Path dir = Files.createTempDirectory("scan");
        try (ResourceLoader source = new PathResourceLoader(dir.toFile())) {
            Files.writeString(dir.resolve("item.txt"), "ok");
            String text = source.scanOneResource(MatchType.Suffix, event -> {
                System.out.println(Arrays.asList(
                        event.getName(), event.getSize(), event.getResource().getScheme()));
                try (var in = event.getStream()) {
                    return new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }
            }, new String[]{".txt"});
            System.out.println(text);
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=InspectEntry
```

```text
[item.txt, 2, file]
ok
```

## Method reference {#api}

### Scan filters and events {#api-scan}

Filter candidates by path and restrict sources with the URI predicate. Return null to skip an entry. A single-result scan stops on a match.

`net.hasor.cobble.loader.ResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ResourceLoader.scanResources(MatchType, Scanner<T>, String[])` | `matchType, scanner, scanPaths` | `List<T>` |
| `ResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `ResourceLoader.scanOneResource(MatchType, Scanner<T>, String[])` | `matchType, scanner, scanPaths` | `T` |
| `ResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |

`net.hasor.cobble.loader.AbstractResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractResourceLoader.scanResources(MatchType, Scanner<T>, String[])` | `matchType, scanner, scanPaths` | `List<T>` |
| `AbstractResourceLoader.scanOneResource(MatchType, Scanner<T>, String[])` | `matchType, scanner, scanPaths` | `T` |

`net.hasor.cobble.loader.ScanEvent`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ScanEvent.getName()` | `—` | `String` |
| `ScanEvent.getSize()` | `—` | `long` |
| `ScanEvent.getResource()` | `—` | `URI` |
| `ScanEvent.getStream()` | `—` | `InputStream` |

`net.hasor.cobble.loader.Scanner`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Scanner.found(ScanEvent)` | `event` | `T` |

**Related guides**  [Composite loader](resource-loaders/resource-composition.md) · [Class loading](class-loading.md)
