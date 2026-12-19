---
slug: /guides/resource-loading
sidebar_position: 3
title: "JAR loader · JarResourceLoader"
sidebar_label: "JAR loader"
description: "Read and scan a JAR with JarResourceLoader. Compare sources, inspect a nested directory, resolve entry URLs and read byte ranges with RandomFile."
keywords: ["Cobble", "Java 17", "cobble-loader", "Loaders", "JAR loader", "JarResourceLoader", "getResourceAsStream", "scanResources", "MatchType.Suffix", "Properties", "ScanEvent", "Three sources for one resource", "Directory entries and nested views", "Resolve the archive behind an entry URL", "Read an archive slice", "getManifest"]
---

Open a standalone archive with `JarResourceLoader`. Read a known entry directly or scan by suffix when only the extension is known.

## Prepare the JAR {#files}

Create `config/db/app.properties` under the project root with this content.

```properties
name=orders
```

Add `config/readme.txt` with any text. Package the files with the JDK’s `jar` command. The `-C config .` option puts `db/app.properties` in the archive without a `config/` prefix.

```bash
jar --create --file app.jar -C config .
```

## Read a named entry {#read-entry}

Save this as `src/main/java/JarEntryDemo.java`. Use the path inside the archive, omitting the `config/` directory used during packaging.

```java
import java.io.File;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.loader.providers.JarResourceLoader;

public class JarEntryDemo {
    public static void main(String[] args) throws Exception {
        try (var jar = new JarResourceLoader(new File("app.jar"));
             var input = jar.getResourceAsStream("db/app.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing db/app.properties");
            }
            System.out.println(new String(input.readAllBytes(), StandardCharsets.UTF_8).trim());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=JarEntryDemo
```

```text
name=orders
```

## Match JAR entries by suffix {#scan-jar}

`MatchType.Suffix` checks the suffix of each entry path. Pass the paths returned by `ScanEvent::getName` to the same loader’s `getResourceAsStream` to read each file.

Save this as `src/main/java/ResourceDemo.java`.

```java
import java.io.File;
import java.io.IOException;
import java.util.Properties;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ScanEvent;
import net.hasor.cobble.loader.providers.JarResourceLoader;

public class ResourceDemo {
    public static void main(String[] args) throws IOException {
        try (var loader = new JarResourceLoader(new File("app.jar"))) {
            var names = loader.scanResources(MatchType.Suffix, ScanEvent::getName,
                    new String[] { ".properties" });

            for (String name : names) {
                try (var input = loader.getResourceAsStream(name)) {
                    var config = new Properties();
                    config.load(input);
                    System.out.println(name + " -> " + config.getProperty("name"));
                }
            }
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ResourceDemo
```

```text
db/app.properties -> orders
```

If the path contains an extra `config/` level, inspect the archive with `jar tf app.jar` and pass the actual entry name to the loader.

## Three sources for one resource {#compare-sources}

Reuse the config directory and app.jar above. Compare the URL, size and manifest for the same resource in a directory, isolated classpath and archive. The third flag indicates unknown size. The classpath loader reports -1 even for readable content.

Save as `src/main/java/CompareSources.java`.

```java
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.loader.MatchType;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.Scanner;
import net.hasor.cobble.loader.providers.ClassPathResourceLoader;
import net.hasor.cobble.loader.providers.JarResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class CompareSources {
    public static void main(String[] args) throws Throwable {
        File dir = new File("config");
        try (var urls = new URLClassLoader(new URL[]{dir.toURI().toURL()}, null);
             var cp = new ClassPathResourceLoader(urls);
             var path = new PathResourceLoader(dir);
             var jar = new JarResourceLoader(new File("app.jar"))) {
            System.out.println(Arrays.asList(cp.getClassLoader() == urls, jar.getManifest() != null));
            for (ResourceLoader source : List.of(path, cp, jar)) {
                String key = "db/app.properties";
                System.out.println(Arrays.asList(
                        source.exist(key),
                        source.getResource(key) != null,
                        source.getResourceSize(key) == -1));
                System.out.println(Arrays.asList(
                        source.getResources(key).size(), source.getManifest(key) != null));
                for (var in : source.getResourcesAsStream(key)) {
                    try (in) {
                        System.out.println(in.read() == 'n');
                    }
                }
                String[] paths = {"db"};
                Scanner<String> select = event -> key.equals(event.getName()) ? key : null;
                System.out.println(source.scanOneResource(MatchType.Prefix, select, paths));
                System.out.println(source.scanResources(MatchType.Prefix, select, paths));
            }
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=CompareSources
```

```text
[true, true]
[true, true, false]
[1, false]
true
db/app.properties
[db/app.properties]
[true, true, true]
[1, false]
true
db/app.properties
[db/app.properties]
[true, true, false]
[1, false]
true
db/app.properties
[db/app.properties]
```

After checking the class loader reference and the archive manifest, the blocks cover the directory, classpath and JAR in order.

## Directory entries and nested views {#archive-layout}

Inspect the directory entry in app.jar and open db/ as a nested view. Resolve relative names inside the view and repeat the full-name lookup after clearing the cache.

Save as `src/main/java/ArchiveLayout.java`.

```java
import java.io.File;
import java.util.Arrays;
import net.hasor.cobble.loader.jar.JarFile;

public class ArchiveLayout {
    public static void main(String[] args) throws Throwable {
        try (var jar = new JarFile(new File("app.jar"))) {
            System.out.println(Arrays.asList(
                    jar.getName().endsWith("app.jar"), jar.getPathFromRoot().isEmpty()));
            System.out.println(Arrays.asList(
                    jar.getComment() == null || jar.getComment().isEmpty(), !jar.toString().isEmpty()));
            System.out.println(Arrays.asList(
                    jar.entries().hasMoreElements(), jar.containsEntry("db/app.properties")));
            var dir = jar.getJarEntry("db/");
            try (var nested = jar.getNestedJarFile(dir)) {
                System.out.println(nested.containsEntry("app.properties"));
            }
            jar.clearCache();
            System.out.println(jar.getJarEntry("db/app.properties") != null);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArchiveLayout
```

```text
[true, true]
[true, true]
[true, true]
true
true
```

The db/ entry is a directory. An embedded JAR file also has archive storage requirements.

## Resolve the archive behind an entry URL {#archive-urls}

This section uses the [development build](../index.md#development). Build an entry URL for app.jar and resolve the root archive through its handler. Protocol registration changes JVM-wide settings. Run this example in its own process.

Save as `src/main/java/ArchiveUrls.java`.

```java
import java.io.File;
import java.net.URL;
import java.util.Arrays;
import net.hasor.cobble.loader.jar.Handler;
import net.hasor.cobble.loader.jar.HandlerProvider;
import net.hasor.cobble.loader.jar.JarFile;

public class ArchiveUrls {
    public static void main(String[] args) throws Throwable {
        JarFile.registerUrlProtocolHandler();
        var provider = new HandlerProvider();
        var handler = (Handler) provider.createURLStreamHandler("jar");
        Handler.setUseFastConnectionExceptions(true);
        try (var jar = new JarFile(new File("app.jar"))) {
            var entry = jar.getEntry("db/app.properties");
            URL url = JarFile.getEntryUrl(jar.getUrl(), entry);
            System.out.println(Arrays.asList(
                    url.getProtocol(), url.getPath().endsWith("db/app.properties")));
            try (var root = handler.getRootJarFileFromUrl(url)) {
                System.out.println(root.containsEntry(entry.getName()));
            }
        } finally {
            Handler.setUseFastConnectionExceptions(false);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArchiveUrls
```

```text
[jar, true]
true
```

## Read an archive slice {#archive-slice}

Inspect the first two bytes of app.jar with the loader module's RandomFile. A slice shares the file and can be read in full without buffering the archive.

Save as `src/main/java/ArchiveSlice.java`.

```java
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.hasor.cobble.loader.jar.RandomFile;

public class ArchiveSlice {
    public static void main(String[] args) throws Throwable {
        var file = new RandomFile(new File("app.jar"));
        try {
            var header = file.getSubsection(0, 2);
            System.out.println(Arrays.asList(
                    header.getSize(), header.getFile().equals(file.getFile())));
            System.out.println(new String(header.read(), StandardCharsets.US_ASCII));
            System.out.println(Arrays.equals(file.read(0, 2), header.read()));
            try (var in = header.getInputStream()) {
                System.out.println(in.read() == 'P');
            }
        } finally {
            file.close();
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ArchiveSlice
```

```text
[2, true]
PK
true
true
```

## Method reference {#api}

### JAR resource access {#api-jar-source}

Resolve names relative to the archive root. Check entry access separately from manifest access and distinguish nested archives.

<details>
<summary>JarResourceLoader · 11 signatures</summary>

`net.hasor.cobble.loader.providers.JarResourceLoader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JarResourceLoader.getManifest()` | `—` | `Manifest` |
| `JarResourceLoader.close()` | `—` | `void` |
| `JarResourceLoader.getManifest(String)` | `resource` | `Manifest` |
| `JarResourceLoader.getResource(String)` | `resource` | `URL` |
| `JarResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `JarResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `JarResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `JarResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `JarResourceLoader.exist(String)` | `resource` | `boolean` |
| `JarResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `JarResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |

</details>

### Archive entries {#api-entries}

Look up known entries directly. Use enumeration or streaming for discovery and keep the archive open while reading.

<details>
<summary>JarFile · 12 signatures</summary>

`net.hasor.cobble.loader.jar.JarFile`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JarFile.getManifest()` | `—` | `Manifest` |
| `JarFile.entries()` | `—` | `Enumeration<java.util.jar.JarEntry>` |
| `JarFile.stream()` | `—` | `Stream<java.util.jar.JarEntry>` |
| `JarFile.iterator()` | `—` | `Iterator<java.util.jar.JarEntry>` |
| `JarFile.getJarEntry(CharSequence)` | `name` | `JarEntry` |
| `JarFile.getJarEntry(String)` | `name` | `JarEntry` |
| `JarFile.containsEntry(String)` | `name` | `boolean` |
| `JarFile.getEntry(String)` | `name` | `ZipEntry` |
| `JarFile.getInputStream(ZipEntry)` | `entry` | `InputStream` |
| `JarFile.getComment()` | `—` | `String` |
| `JarFile.size()` | `—` | `int` |
| `JarFile.close()` | `—` | `void` |

</details>

### Nested paths and caching {#api-nested}

Distinguish the root filename from the path inside an archive. Clear cached data with clearCache and close the archive to release its handle.

`net.hasor.cobble.loader.jar.JarFile`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JarFile.getNestedJarFile(ZipEntry)` | `entry` | `JarFile` |
| `JarFile.getNestedJarFile(JarEntry)` | `entry` | `JarFile` |
| `JarFile.getUrl()` | `—` | `URL` |
| `JarFile.toString()` | `—` | `String` |
| `JarFile.getName()` | `—` | `String` |
| `JarFile.clearCache()` | `—` | `void` |
| `JarFile.getPathFromRoot()` | `—` | `String` |

### JAR URL handling {#api-protocols}

Combine a root URL and entry. HandlerProvider selects a handler by protocol. Restore exception handling options after probing resources.

`net.hasor.cobble.loader.jar.JarFile`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JarFile.registerUrlProtocolHandler()` | `—` | `void` |
| `JarFile.getEntryUrl(URL, ZipEntry)` (development only) | `jarRoot, entry` | `URL` |

`net.hasor.cobble.loader.jar.Handler`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Handler.getRootJarFileFromUrl(URL)` | `url` | `JarFile` |
| `Handler.setUseFastConnectionExceptions(boolean)` | `useFastConnectionExceptions` | `void` |

`net.hasor.cobble.loader.jar.HandlerProvider`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `HandlerProvider.createURLStreamHandler(String)` | `protocol` | `URLStreamHandler` |

### Ranges and offsets {#api-offsets}

Check offsets and lengths before reading. Offsets are relative to the current view and reading a complete range allocates a matching array.

`net.hasor.cobble.loader.jar.RandomFile`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `RandomFile.getFile()` | `—` | `File` |
| `RandomFile.getInputStream()` | `—` | `InputStream` |
| `RandomFile.getSubsection(long, long)` | `offset, length` | `RandomFile` |
| `RandomFile.read()` | `—` | `byte[]` |
| `RandomFile.read(long, long)` | `offset, length` | `byte[]` |
| `RandomFile.getSize()` | `—` | `long` |
| `RandomFile.close()` | `—` | `void` |

**Related guides**  [Prefix loader](prefix.md) · [Resource scanning](../scan-match.md)
