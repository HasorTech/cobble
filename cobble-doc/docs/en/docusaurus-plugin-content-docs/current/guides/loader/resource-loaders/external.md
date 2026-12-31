---
slug: /guides/external
sidebar_position: 2
title: "Directory loader · PathResourceLoader"
sidebar_label: "Directory loader"
description: "Set a directory root with PathResourceLoader, resolve relative file names and close the UTF-8 input stream before removing temporary files."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "Directory loader", "PathResourceLoader", "getResourceAsStream", "UTF-8", "addPath"]
---

Pass the deployment directory to `PathResourceLoader` so application code can always request `app.txt`. Only the loader root changes between deployments.

## Run the example {#example}

Save the class as `src/main/java/ExternalDemo.java`.

```java
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ExternalDemo {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("resources");
        try {
            Files.writeString(dir.resolve("app.txt"), "orders");
            try (var loader = new PathResourceLoader(dir.toFile());
                 var in = loader.getResourceAsStream("app.txt")) {
                System.out.println(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ExternalDemo
```

## Reading the result {#result}

```text
orders
```

The program writes `orders` to a temporary file and reads the text back as UTF-8. The inner `try` closes the stream and loader before the cleanup step deletes the directory.

## Resolve a relative name {#directory-root}

With `/etc/orders` as the root, `db/app.txt` resolves to `/etc/orders/db/app.txt`. Check the root and the relative name separately. Read large files in chunks.

## Method reference {#api}

### Directory search {#api-directory}

Each directory you add becomes a resource root. The loader scans subdirectories recursively and matches each file’s path relative to that root.

<details>
<summary>PathResourceLoader · 10 signatures</summary>

`net.hasor.cobble.loader.providers.PathResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `PathResourceLoader.addPath(File)` | `dirFile` | `void` |
| `PathResourceLoader.getResource(String)` | `resource` | `URL` |
| `PathResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `PathResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `PathResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `PathResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `PathResourceLoader.exist(String)` | `resource` | `boolean` |
| `PathResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `PathResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |
| `PathResourceLoader.getManifest(String)` | `resource` | `Manifest` |

</details>

**Related guides**  [JAR loader](resource-loading.md) · [Resource scanning](../scan-match.md)
