---
slug: /guides/prefix
sidebar_position: 4
title: "前缀加载器 · PrefixResourceLoader"
sidebar_label: "前缀加载器"
description: "用 PrefixResourceLoader 把 conf 目录映射为资源根路径，通过两次 exist 查询检查加载器自动添加的前缀，定位重复路径。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "前缀加载器", "PrefixResourceLoader", "PathResourceLoader", "exist", "scanResources"]
---

多个组件共用一个资源目录时，可以给每个组件分配一个前缀加载器，让组件只关心自己目录中的相对路径。

## 限定资源前缀 {#prefix}

当组件只知道 `app.xml`，而文件实际在 `conf/app.xml` 时，用 `PrefixResourceLoader` 包装原加载器，把目录约定放到初始化代码中。

保存为 `src/main/java/PrefixDemo.java`。

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.providers.PathResourceLoader;
import net.hasor.cobble.loader.providers.PrefixResourceLoader;

public class PrefixDemo {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("resources");
        try {
            Files.createDirectories(dir.resolve("conf"));
            Files.createFile(dir.resolve("conf/app.xml"));
            try (var loader = new PrefixResourceLoader(new PathResourceLoader(dir.toFile()), "conf")) {
                System.out.println(loader.exist("app.xml"));
                System.out.println(loader.exist("conf/app.xml"));
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PrefixDemo
```

```text
true
false
```

查询 `app.xml` 时底层收到 `conf/app.xml`，所以返回 `true`。再次写入 `conf/` 后，底层会查找不存在的 `conf/conf/app.xml`。

统一让调用方传相对名称。若底层 `PathResourceLoader` 已经指向 `conf` 目录，可以直接读取 `app.xml`。需要多个目录间的优先级时，使用组合加载器。

## 方法参考 {#api}

### 相对路径视图 {#api-prefix-view}

按前缀缩短业务侧的资源路径。通过目录加载器组合时，直接读取和扫描可能产生不同结果，可对照[组合扫描](resource-composition.md#prefixed-sources)。

<details>
<summary>PrefixResourceLoader 的 10 个方法签名</summary>

`net.hasor.cobble.loader.providers.PrefixResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `PrefixResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `PrefixResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |
| `PrefixResourceLoader.getResource(String)` | `resource` | `URL` |
| `PrefixResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `PrefixResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `PrefixResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `PrefixResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `PrefixResourceLoader.exist(String)` | `resource` | `boolean` |
| `PrefixResourceLoader.getManifest(String)` | `resource` | `Manifest` |
| `PrefixResourceLoader.close()` | `—` | `void` |

</details>

**延伸阅读**　[组合加载器](resource-composition.md) · [隔离加载器](visibility.md)
