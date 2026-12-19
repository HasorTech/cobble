---
slug: /guides/filename
sidebar_position: 1
title: "Parse file names · FilenameUtils"
sidebar_label: "Parse file names"
description: "Cobble FilenameUtils · For a compound suffix, getExtension takes only the part after the final dot. getBaseName keeps tar. None of these operations require a file on disk."
keywords: ["Cobble", "Java 17", "Basic utilities", "Files", "Parse file names", "cobble-lang", "FilenameUtils", "getFullPath", "getBaseName", "getExtension", "normalize", "ResourcesUtils", "getResourceAsStream", "Path parts and separators", "getPrefix", "getPrefixLength", "Classpath resources", "formatResource"]
---

## Run the example {#example}

Save the class as `src/main/java/FilenameDemo.java`.

```java
import net.hasor.cobble.io.FilenameUtils;

public class FilenameDemo {
    public static void main(String[] args) throws Exception {
        String path = "archive/notes.tar.gz";
        System.out.println(FilenameUtils.getFullPath(path));
        System.out.println(FilenameUtils.getBaseName(path));
        System.out.println(FilenameUtils.getExtension(path));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FilenameDemo
```

## Reading the result {#result}

```text
archive/
notes.tar
gz
```

getBaseName keeps tar. None of these operations require a file on disk.

## Classpath resource names {#resource}

Use ResourcesUtils for files on the classpath. Here the resource is the compiled example itself.

Save as `src/main/java/FilenameResourceExample.java`.

```java
import net.hasor.cobble.ResourcesUtils;

public class FilenameResourceExample {
    public static void main(String[] args) throws Exception {
        try (var in = ResourcesUtils.getResourceAsStream("FilenameResourceExample.class")) {
            System.out.println(in != null);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FilenameResourceExample
```

```text
true
```

The name is relative to the classpath root. This example has no package, so the file name alone is sufficient.

## Normalize a path {#normalize}

Resolve parent and current-directory segments in a path string.

Save as `src/main/java/FilenameNormalizeExample.java`.

```java
import net.hasor.cobble.io.FilenameUtils;

public class FilenameNormalizeExample {
    public static void main(String[] args) throws Exception {
        System.out.println(FilenameUtils.normalize("conf/old/.././app.xml", true));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FilenameNormalizeExample
```

```text
conf/app.xml
```

The second argument requests forward slashes. Normalization alone does not check that a file exists.

## Path parts and separators {#path-pieces}

Compare directories with and without the root prefix. Normalize separators before converting a path to the local convention.

Save as `src/main/java/PathPieces.java`.

```java
import java.io.File;
import java.util.Arrays;
import net.hasor.cobble.io.FilenameUtils;

public class PathPieces {
    public static void main(String[] args) throws Exception {
        String path = "/data/log/a.csv";
        System.out.println(Arrays.asList(
                FilenameUtils.getPrefix(path), FilenameUtils.getPrefixLength(path),
                FilenameUtils.getName(path)));
        System.out.println(Arrays.asList(
                FilenameUtils.getPath(path), FilenameUtils.getPathNoEndSeparator(path),
                FilenameUtils.getFullPathNoEndSeparator(path)));
        System.out.println(Arrays.asList(
                FilenameUtils.indexOfLastSeparator(path), FilenameUtils.indexOfExtension(path)));
        System.out.println(Arrays.asList(
                FilenameUtils.isExtension(path, "csv"), FilenameUtils.removeExtension(path)));
        System.out.println(Arrays.asList(
                FilenameUtils.normalizeNoEndSeparator("/data/./log/"), FilenameUtils.concat("/data/",
                "a.csv")));
        System.out.println(FilenameUtils.separatorsToUnix(FilenameUtils.separatorsToWindows(path)));
        System.out.println(FilenameUtils.separatorsToSystem(path).equals(path.replace('/', File.separatorChar)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PathPieces
```

```text
[/, 1, a.csv]
[data/log/, data/log, /data/log]
[9, 11]
[true, /data/log/a]
[/data/log, /data/a.csv]
/data/log/a.csv
true
```

## Classpath resources {#classpath-files}

Find one or all copies of the example class and close each opened stream. Check missing properties separately.

Save as `src/main/java/ClasspathFiles.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.ResourcesUtils;

public class ClasspathFiles {
    public static void main(String[] args) throws Exception {
        String path = ResourcesUtils.formatResource("ClasspathFiles.class");
        System.out.println(ResourcesUtils.classForName("ClasspathFiles") == ClasspathFiles.class);
        System.out.println(Arrays.asList(
                ResourcesUtils.getResource(path) != null, !ResourcesUtils.getResources(path).isEmpty()));
        for (var stream : ResourcesUtils.getResourceAsStreamList(path)) {
            try (stream) {
                System.out.println(stream.read() == 0xca);
            }
        }
        System.out.println(ResourcesUtils.getProperty("absent-guide.properties").isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClasspathFiles
```

```text
true
[true, true]
true
true
```

## Method reference {#api}

### Classpath lookup {#api-classpath-lookup}

Use plural or list forms for all matches. Close each returned stream. Use classForName to resolve a class by name.

<details>
<summary>ResourcesUtils · 20 signatures</summary>

`net.hasor.cobble.ResourcesUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ResourcesUtils.classForName(String)` | `className` | `Class<?>` |
| `ResourcesUtils.classForName(ClassLoader, String)` | `loader, className` | `Class<?>` |
| `ResourcesUtils.formatResource(String)` | `resourcePath` | `String` |
| `ResourcesUtils.getProperty(Iterator<String>)` | `iterator` | `Map<String, String>` |
| `ResourcesUtils.getProperty(String)` | `resourcePath` | `Map<String, String>` |
| `ResourcesUtils.getProperty(String[])` | `resourcePaths` | `Map<String, String>` |
| `ResourcesUtils.getProperty(ClassLoader, String)` | `classLoader, resourcePath` | `Map<String, String>` |
| `ResourcesUtils.getResource(String)` | `resourcePath` | `URL` |
| `ResourcesUtils.getResource(ClassLoader, String)` | `classLoader, resourcePath` | `URL` |
| `ResourcesUtils.getResourceAsStream(File)` | `resourceFile` | `InputStream` |
| `ResourcesUtils.getResourceAsStream(String)` | `resourcePath` | `InputStream` |
| `ResourcesUtils.getResourceAsStream(URI)` | `resourceURI` | `InputStream` |
| `ResourcesUtils.getResourceAsStream(URL)` | `resourceURL` | `InputStream` |
| `ResourcesUtils.getResourceAsStream(ClassLoader, String)` | `classLoader, resourcePath` | `InputStream` |
| `ResourcesUtils.getResourceAsStream(ClassLoader, URI)` | `classLoader, resourceURI` | `InputStream` |
| `ResourcesUtils.getResourceAsStream(ClassLoader, URL)` | `classLoader, resourceURL` | `InputStream` |
| `ResourcesUtils.getResourceAsStreamList(String)` | `resourcePath` | `List<InputStream>` |
| `ResourcesUtils.getResourceAsStreamList(ClassLoader, String)` | `classLoader, resourcePath` | `List<InputStream>` |
| `ResourcesUtils.getResources(String)` | `resourcePath` | `List<URL>` |
| `ResourcesUtils.getResources(ClassLoader, String)` | `classLoader, resourcePath` | `List<URL>` |

</details>

### Normalizing paths {#api-normalizing-paths}

Select platform-specific or native separators. Normalize dot segments and combine paths with concat. Text processing alone cannot establish a file’s actual location.

`net.hasor.cobble.io.FilenameUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FilenameUtils.concat(String, String)` | `basePath, fullFilenameToAdd` | `String` |
| `FilenameUtils.normalize(String)` | `filename` | `String` |
| `FilenameUtils.normalize(String, boolean)` | `filename, unixSeparator` | `String` |
| `FilenameUtils.normalizeNoEndSeparator(String)` | `filename` | `String` |
| `FilenameUtils.normalizeNoEndSeparator(String, boolean)` | `filename, unixSeparator` | `String` |
| `FilenameUtils.separatorsToSystem(String)` | `path` | `String` |
| `FilenameUtils.separatorsToUnix(String)` | `path` | `String` |
| `FilenameUtils.separatorsToWindows(String)` | `path` | `String` |

### Path components {#api-path-components}

Extract a prefix, directory, file name or extension separately. FullPath retains the prefix and NoEndSeparator omits the trailing separator. Check missing extensions before slicing.

<details>
<summary>FilenameUtils · 15 signatures</summary>

`net.hasor.cobble.io.FilenameUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `FilenameUtils.getBaseName(String)` | `filename` | `String` |
| `FilenameUtils.getExtension(String)` | `filename` | `String` |
| `FilenameUtils.getFullPath(String)` | `filename` | `String` |
| `FilenameUtils.getFullPathNoEndSeparator(String)` | `filename` | `String` |
| `FilenameUtils.getName(String)` | `filename` | `String` |
| `FilenameUtils.getPath(String)` | `filename` | `String` |
| `FilenameUtils.getPathNoEndSeparator(String)` | `filename` | `String` |
| `FilenameUtils.getPrefix(String)` | `filename` | `String` |
| `FilenameUtils.getPrefixLength(String)` | `filename` | `int` |
| `FilenameUtils.indexOfExtension(String)` | `filename` | `int` |
| `FilenameUtils.indexOfLastSeparator(String)` | `filename` | `int` |
| `FilenameUtils.isExtension(String, Collection<String>)` | `filename, extensions` | `boolean` |
| `FilenameUtils.isExtension(String, String)` | `filename, extension` | `boolean` |
| `FilenameUtils.isExtension(String, String[])` | `filename, extensions` | `boolean` |
| `FilenameUtils.removeExtension(String)` | `filename` | `String` |

</details>

## Related guides {#related}

- [Walk directories](files.md)
- [Access text files](file-text.md)
- [Read file segments](large-files.md)
