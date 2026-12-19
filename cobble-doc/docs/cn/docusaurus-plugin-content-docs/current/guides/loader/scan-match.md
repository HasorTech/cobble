---
slug: /guides/scan-match
sidebar_position: 2
title: "资源扫描 · MatchType"
sidebar_label: "资源扫描"
description: "用 PathResourceLoader 按前缀和后缀扫描目录，比较 MatchType 的匹配结果。通过递归扫描示例排查子目录中的配置文件被跳过的问题。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "资源扫描", "MatchType.Prefix", "MatchType.Suffix", "MatchType.None", "PathResourceLoader", "ScanEvent", "scanResources", "读取扫描事件", "ResourceLoader", "AbstractResourceLoader", "Scanner", "found"]
---

只知道资源名称的一部分时，使用 `scanResources` 返回匹配的相对路径。下面先扫描同一层文件，再处理嵌套目录。

## 匹配前缀和后缀 {#match-rule}

要收集同一应用的多种配置，按 `app` 前缀筛选。只处理 XML 时，按 `.xml` 后缀筛选。两次扫描都用 `ScanEvent::getName` 提取路径。

保存为 `src/main/java/ScanMatchDemo.java`。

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

前缀命中 `app.txt` 和 `app.xml`，示例排序后打印，避免依赖磁盘遍历顺序。后缀只命中 `app.xml`。

## 递归扫描目录 {#scan-directory}

目录扫描先检查目录名。`db` 不以 `.properties` 结尾，直接按后缀匹配可能跳过整个子目录。用 `MatchType.None` 遍历，在回调里筛选文件。返回 `null` 的条目不会进入结果。保存为 `src/main/java/DirectoryDemo.java`。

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

结果保留了 `db/` 前缀，根目录里的 `readme.txt` 被过滤掉了。

## 读取扫描事件 {#inspect-entry}

在扫描回调内检查名称、URI 和大小，再打开流读取内容。只返回需要的字符串，回调结束前关闭流。

保存为 `src/main/java/InspectEntry.java`。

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

## 方法参考 {#api}

### 扫描条件和事件 {#api-scan}

先按路径规则选择候选项，再通过 URI 谓词限定来源。回调返回 null 可跳过当前条目，单项扫描在得到结果后停止。

`net.hasor.cobble.loader.ResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ResourceLoader.scanResources(MatchType, Scanner<T>, String[])` | `matchType, scanner, scanPaths` | `List<T>` |
| `ResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `ResourceLoader.scanOneResource(MatchType, Scanner<T>, String[])` | `matchType, scanner, scanPaths` | `T` |
| `ResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |

`net.hasor.cobble.loader.AbstractResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractResourceLoader.scanResources(MatchType, Scanner<T>, String[])` | `matchType, scanner, scanPaths` | `List<T>` |
| `AbstractResourceLoader.scanOneResource(MatchType, Scanner<T>, String[])` | `matchType, scanner, scanPaths` | `T` |

`net.hasor.cobble.loader.ScanEvent`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ScanEvent.getName()` | `—` | `String` |
| `ScanEvent.getSize()` | `—` | `long` |
| `ScanEvent.getResource()` | `—` | `URI` |
| `ScanEvent.getStream()` | `—` | `InputStream` |

`net.hasor.cobble.loader.Scanner`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Scanner.found(ScanEvent)` | `event` | `T` |

**延伸阅读**　[组合加载器](resource-loaders/resource-composition.md) · [类加载](class-loading.md)
