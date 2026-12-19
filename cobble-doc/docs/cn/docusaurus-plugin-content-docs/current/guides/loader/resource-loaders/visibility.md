---
slug: /guides/visibility
sidebar_position: 6
title: "隔离加载器 · ExportResourceLoader / ImportResourceLoader"
sidebar_label: "隔离加载器"
description: "用 ExportResourceLoader 和 ImportResourceLoader 限定插件资源可见性，验证查找、扫描和流读取，并按 SPI 接口名前缀导入服务声明。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "隔离加载器", "ExportResourceLoader", "ImportResourceLoader", "setExportAll", "addExport", "importResources", "从两个方向检查可见性", "按 SPI 服务名导入", "isExportAll", "ResourceLoader", "scanServices"]
---

隔离加载器由两个角色配合使用。资源提供方用 `ExportResourceLoader` 决定公开哪些路径，消费方用 `ImportResourceLoader` 引入这些资源。

## 控制资源可见性 {#resource-visibility}

导出端用 `setExportAll(false)` 关闭全量导出，再用 `addExport("api")` 开放 `api/` 目录。导入端通过 `importResources(export)` 接入这个受限来源。

保存为 `src/main/java/VisibilityDemo.java`。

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

导出端能找到 `api/public.txt`，导入前消费方查不到它。导入后，消费方能查到公开文件，仍然看不到根目录里的 `internal.txt`。

## 隔离范围 {#scope}

规则只影响通过这条加载路径进行的查找。直接持有原始目录加载器的代码仍能读取原文件。敏感文件还需依靠文件权限和进程隔离保护。

## 从两个方向检查可见性 {#visible-resources}

给导出端和导入端传入相同的查找和扫描条件。逐项比较直接查找、枚举、流读取和扫描是否都能访问公开文件。

保存为 `src/main/java/VisibleResources.java`。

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

扫描回调返回完整路径 api/id.txt，传入的路径应包含导出目录名。

## 按 SPI 服务名导入 {#service-imports}

本节使用[开发版依赖](../index.md#development)。在 META-INF/services 下写入两条相同声明，验证注释过滤和提供者去重。服务扫描返回类名，导出导入只建立资源规则，不会实例化提供者。

保存为 `src/main/java/ServiceImports.java`。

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

示例没有放入实现类。导入成功表明规则已经建立，不能据此判断实现类可加载。

## 方法参考 {#api}

### 导出规则 {#api-export}

关闭全量导出后再声明公开路径。除直接查找外，还应通过枚举和扫描检查哪些条目可见。

<details>
<summary>ExportResourceLoader 的 14 个方法签名</summary>

`net.hasor.cobble.loader.providers.ExportResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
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

### 导入路径和顺序 {#api-imports}

引入多个来源时可指定路径与顺序。用 findLoader 检查具体资源最终命中的加载器。

<details>
<summary>ImportResourceLoader 的 16 个方法签名</summary>

`net.hasor.cobble.loader.providers.ImportResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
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

### 服务描述文件 {#api-spi}

参数是服务接口名的前缀。扫描会过滤空行和注释，提供者去重后按服务名分组。查到声明后仍需核对实现类文件。

`net.hasor.cobble.loader.ResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ResourceLoader.scanServices(String)`（仅开发版） | `servicePrefix` | `Map<String, Set<String>>` |

`net.hasor.cobble.loader.AbstractResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractResourceLoader.scanServices(String)`（仅开发版） | `servicePrefix` | `Map<String, Set<String>>` |

`net.hasor.cobble.loader.providers.ExportResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ExportResourceLoader.exportServices(String)`（仅开发版） | `servicePrefix` | `boolean` |

`net.hasor.cobble.loader.providers.ImportResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ImportResourceLoader.importServices(String, ResourceLoader)`（仅开发版） | `servicePrefix, loader` | `boolean` |

**延伸阅读**　[资源扫描](../scan-match.md) · [类隔离](../class-isolation.md)
