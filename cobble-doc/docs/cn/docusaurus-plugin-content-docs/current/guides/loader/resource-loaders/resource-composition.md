---
slug: /guides/resource-composition
sidebar_position: 5
title: "组合加载器"
description: "通过 MultiResourceLoader 选择同名资源的来源，比较单项读取与全部结果。叠加 PrefixResourceLoader 后检查相对路径和扫描范围。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "组合加载器", "MultiResourceLoader", "PathResourceLoader", "getResources", "getResourceAsStream", "为组合资源设置相对路径", "MergedLoader", "findLoader", "addLoader"]
---

组合加载器把多个来源放在同一个查询入口后面。下面用两个目录中的同名文件验证查找顺序。

## 组合多个加载器 {#lookup-order}

需要让部署配置优先于默认配置时，把部署目录排在前面。`MultiResourceLoader` 按顺序查找，读取单个流时使用第一个命中的来源。

保存为 `src/main/java/ResourceCompositionDemo.java`。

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

目录 `a` 和 `b` 都有 `key`。流里读到 `first`，而 `getResources` 找到两个位置。第二个文件仍然存在，只是单次读取选中了第一个。

先列出 `getResources("key")` 返回的 URL，再核对加载器顺序。如果要合并两个文件中的配置项，必须分别读取内容并决定同名键的处理方式。

## 为组合资源设置相对路径 {#prefixed-sources}

组合加载器按 `conf` 前缀扫描，得到 `conf/item.txt`。用 `PrefixResourceLoader` 把 `conf/` 设为资源根目录后，读取和扫描都使用相对路径。此时按 `item` 前缀扫描，回调收到的文件名是 `item.txt`。

保存为 `src/main/java/PrefixedSources.java`。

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

## 方法参考 {#api}

### 来源选择和聚合 {#api-routing}

用 findLoader 确认单个资源的来源。需要发现重名资源时枚举所有结果，单项读取的行为受加载器顺序影响。

`net.hasor.cobble.loader.providers.MergedLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `MergedLoader.findLoader(String)` | `resource` | `ResourceLoader` |

<details>
<summary>MultiResourceLoader 的 12 个方法签名</summary>

`net.hasor.cobble.loader.providers.MultiResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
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

**延伸阅读**　[隔离加载器](visibility.md) · [资源扫描](../scan-match.md)
