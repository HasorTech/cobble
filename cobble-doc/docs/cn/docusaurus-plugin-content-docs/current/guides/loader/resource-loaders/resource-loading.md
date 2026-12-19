---
slug: /guides/resource-loading
sidebar_position: 3
title: "JAR 加载器 · JarResourceLoader"
sidebar_label: "JAR 加载器"
description: "用 JarResourceLoader 读取和扫描 JAR，对比目录与类路径来源。通过 JarFile 查看嵌套目录、解析条目 URL，用 RandomFile 读取局部字节。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "JAR 加载器", "JarResourceLoader", "getResourceAsStream", "scanResources", "MatchType.Suffix", "Properties", "ScanEvent", "同一资源的三个来源", "目录条目和嵌套视图", "从条目地址定位归档", "局部读取归档文件", "getManifest"]
---

将独立的 JAR 文件传给 `JarResourceLoader`。知道包内路径时直接打开输入流；只知道文件扩展名时，按后缀查找条目。

## 准备 JAR {#files}

在项目根目录创建 `config/db/app.properties`，内容如下。

```properties
name=orders
```

再创建一个内容任意的 `config/readme.txt`。用 JDK 自带的 `jar` 命令打包，`-C config .` 让 `db/app.properties` 直接出现在包内，路径中不含 `config/`。

```bash
jar --create --file app.jar -C config .
```

## 按路径读取条目 {#read-entry}

把代码保存为 `src/main/java/JarEntryDemo.java`。传给加载器的是包内相对路径，省去打包时指定的 `config/` 目录。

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

## 按后缀查找 JAR 资源 {#scan-jar}

`MatchType.Suffix` 对 JAR 内的路径做后缀匹配。`ScanEvent::getName` 返回匹配的路径，传给同一加载器的 `getResourceAsStream` 就可以读取文件。

把代码保存为 `src/main/java/ResourceDemo.java`。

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

如果结果路径多了一层 `config/`，用 `jar tf app.jar` 核对打包结果，再把实际条目名交给加载器。

## 同一资源的三个来源 {#compare-sources}

复用上面的 config 目录与 app.jar。分别检查目录、独立类路径和 JAR 中同一路径的地址、大小和清单。第三列表示大小未知。类路径实现返回 -1，仍能读取内容。

保存为 `src/main/java/CompareSources.java`。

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

每组依次对应目录、类路径和 JAR。第一行单独检查类加载器引用和归档自身的清单。

## 目录条目和嵌套视图 {#archive-layout}

打开 app.jar 后先检查目录条目，再把 db/ 作为嵌套视图打开。视图内的相对路径省去 db/。清理缓存后再次按完整名称查找。

保存为 `src/main/java/ArchiveLayout.java`。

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

这里的 db/ 是普通目录条目。嵌套 JAR 文件还需要满足归档的存储要求。

## 从条目地址定位归档 {#archive-urls}

本节使用[开发版依赖](../index.md#development)。用本页生成的 app.jar 构造条目地址，再由处理器查找根归档。协议注册会改变 JVM 的全局设置，请在独立示例进程中运行。

保存为 `src/main/java/ArchiveUrls.java`。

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

## 局部读取归档文件 {#archive-slice}

用加载器模块的 RandomFile 检查 app.jar 的前两个字节。切片共享原文件，短片段可以整体读取，无需把整个归档放入内存。

保存为 `src/main/java/ArchiveSlice.java`。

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

## 方法参考 {#api}

### JAR 资源访问 {#api-jar-source}

资源名相对于归档根。读取条目与读取归档清单分别验证，嵌套归档需要区分来源。

<details>
<summary>JarResourceLoader 的 11 个方法签名</summary>

`net.hasor.cobble.loader.providers.JarResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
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

### 归档条目索引 {#api-entries}

已知路径可以直接查找条目。枚举或流适合筛选未知名称，读取条目内容期间需要保持归档打开。

<details>
<summary>JarFile 的 12 个方法签名</summary>

`net.hasor.cobble.loader.jar.JarFile`

| 方法签名 | 参数名 | 返回类型 |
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

### 嵌套路径和缓存 {#api-nested}

区分根文件名称与嵌套条目的相对路径。clearCache 清理缓存，释放文件句柄仍需关闭归档。

`net.hasor.cobble.loader.jar.JarFile`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JarFile.getNestedJarFile(ZipEntry)` | `entry` | `JarFile` |
| `JarFile.getNestedJarFile(JarEntry)` | `entry` | `JarFile` |
| `JarFile.getUrl()` | `—` | `URL` |
| `JarFile.toString()` | `—` | `String` |
| `JarFile.getName()` | `—` | `String` |
| `JarFile.clearCache()` | `—` | `void` |
| `JarFile.getPathFromRoot()` | `—` | `String` |

### JAR 地址处理 {#api-protocols}

从归档根地址和条目生成 URL。HandlerProvider 按协议选择处理器，批量探测缺失资源时注意恢复异常处理选项。

`net.hasor.cobble.loader.jar.JarFile`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JarFile.registerUrlProtocolHandler()` | `—` | `void` |
| `JarFile.getEntryUrl(URL, ZipEntry)`（仅开发版） | `jarRoot, entry` | `URL` |

`net.hasor.cobble.loader.jar.Handler`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Handler.getRootJarFileFromUrl(URL)` | `url` | `JarFile` |
| `Handler.setUseFastConnectionExceptions(boolean)` | `useFastConnectionExceptions` | `void` |

`net.hasor.cobble.loader.jar.HandlerProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `HandlerProvider.createURLStreamHandler(String)` | `protocol` | `URLStreamHandler` |

### 片段和偏移 {#api-offsets}

读取前核对偏移和长度。子区间的偏移相对于当前视图，读取整段会分配对应大小的数组。

`net.hasor.cobble.loader.jar.RandomFile`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `RandomFile.getFile()` | `—` | `File` |
| `RandomFile.getInputStream()` | `—` | `InputStream` |
| `RandomFile.getSubsection(long, long)` | `offset, length` | `RandomFile` |
| `RandomFile.read()` | `—` | `byte[]` |
| `RandomFile.read(long, long)` | `offset, length` | `byte[]` |
| `RandomFile.getSize()` | `—` | `long` |
| `RandomFile.close()` | `—` | `void` |

**延伸阅读**　[前缀加载器](prefix.md) · [资源扫描](../scan-match.md)
