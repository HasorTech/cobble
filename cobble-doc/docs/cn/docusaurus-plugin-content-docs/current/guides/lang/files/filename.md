---
slug: /guides/filename
sidebar_position: 1
title: "解析文件名 · FilenameUtils"
sidebar_label: "解析文件名"
description: "Cobble FilenameUtils · 处理多重扩展名时，getExtension 只取最后一个点后的内容。getBaseName 仍包含 tar，解析本身无需访问磁盘。"
keywords: ["Cobble", "Java 17", "基础工具", "文件", "解析文件名", "cobble-lang", "FilenameUtils", "getFullPath", "getBaseName", "getExtension", "normalize", "ResourcesUtils", "getResourceAsStream", "路径切片和分隔符", "getPrefix", "getPrefixLength", "类路径资源", "formatResource"]
---

## 运行示例 {#example}

保存为 `src/main/java/FilenameDemo.java`。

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

## 结果说明 {#result}

```text
archive/
notes.tar
gz
```

getBaseName 仍包含 tar，解析本身无需访问磁盘。

## 类路径中的资源名 {#resource}

类路径中的文件交给 ResourcesUtils 查找。这里用同一个程序生成的 class 文件作为资源。

保存为 `src/main/java/FilenameResourceExample.java`。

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

资源名相对于类路径根目录。示例没有声明包名，因此可以直接使用文件名。

## 规范化路径 {#normalize}

合并相对路径中的上级目录和当前目录标记。

保存为 `src/main/java/FilenameNormalizeExample.java`。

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

第二个参数指定使用正斜杠。结果仅表示整理后的路径，文件是否存在要另行检查。

## 路径切片和分隔符 {#path-pieces}

比较含根前缀和不含根前缀的目录。跨平台传递路径时先统一分隔符，再按本机规则转换。

保存为 `src/main/java/PathPieces.java`。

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

## 类路径资源 {#classpath-files}

用示例自身的类文件检查单个资源和全部资源，逐个关闭打开的流。缺失的属性文件单独检查。

保存为 `src/main/java/ClasspathFiles.java`。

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

## 方法参考 {#api}

### 按类路径查找 {#api-classpath-lookup}

需要全部同名资源时使用复数或列表入口。读取资源流后由调用方关闭。classForName 用于按名称解析类。

<details>
<summary>ResourcesUtils 的 20 个方法签名</summary>

`net.hasor.cobble.ResourcesUtils`

| 方法签名 | 参数名 | 返回类型 |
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

### 路径整理 {#api-normalizing-paths}

区分系统分隔符和固定平台分隔符。normalize 处理点路径，concat 先合并基准路径和附加路径。只处理路径文本，不能据此判断真实文件位置。

`net.hasor.cobble.io.FilenameUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FilenameUtils.concat(String, String)` | `basePath, fullFilenameToAdd` | `String` |
| `FilenameUtils.normalize(String)` | `filename` | `String` |
| `FilenameUtils.normalize(String, boolean)` | `filename, unixSeparator` | `String` |
| `FilenameUtils.normalizeNoEndSeparator(String)` | `filename` | `String` |
| `FilenameUtils.normalizeNoEndSeparator(String, boolean)` | `filename, unixSeparator` | `String` |
| `FilenameUtils.separatorsToSystem(String)` | `path` | `String` |
| `FilenameUtils.separatorsToUnix(String)` | `path` | `String` |
| `FilenameUtils.separatorsToWindows(String)` | `path` | `String` |

### 名称拆解 {#api-path-components}

前缀、目录、文件名和扩展名可单独提取。FullPath 保留前缀，NoEndSeparator 去掉尾部分隔符。无扩展名时先检查查找结果。

<details>
<summary>FilenameUtils 的 15 个方法签名</summary>

`net.hasor.cobble.io.FilenameUtils`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [遍历目录](files.md)
- [读写文本文件](file-text.md)
- [分段读取文件](large-files.md)
