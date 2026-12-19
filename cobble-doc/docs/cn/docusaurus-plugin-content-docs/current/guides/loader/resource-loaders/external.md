---
slug: /guides/external
sidebar_position: 2
title: "目录加载器 · PathResourceLoader"
sidebar_label: "目录加载器"
description: "把外部配置目录作为 PathResourceLoader 的根路径，按相对名称读取 UTF-8 文本，检查文件位置，并在删除临时目录前关闭流。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "目录加载器", "PathResourceLoader", "getResourceAsStream", "UTF-8", "addPath"]
---

把部署时才能确定的目录传给 `PathResourceLoader`，业务代码始终读取 `app.txt`。这样更换部署目录时只需更改加载器的根路径。

## 运行示例 {#example}

保存为 `src/main/java/ExternalDemo.java`。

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

## 结果说明 {#result}

```text
orders
```

程序在临时目录写入 `orders`，再以 `app.txt` 为资源名读回这段 UTF-8 文本。退出内部 `try` 后，输入流和加载器都已关闭，最后删除临时目录。

## 如何确定相对路径 {#directory-root}

若加载器的根是 `/etc/orders`，资源名 `db/app.txt` 对应 `/etc/orders/db/app.txt`。排查路径时先确认根目录，再检查其下的相对文件名。大文件适合分块读取。

## 方法参考 {#api}

### 目录搜索 {#api-directory}

添加目录后，相对路径从目录根解析。扫描嵌套文件时应让目录自身也能通过扫描条件。

<details>
<summary>PathResourceLoader 的 10 个方法签名</summary>

`net.hasor.cobble.loader.providers.PathResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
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

**延伸阅读**　[JAR 加载器](resource-loading.md) · [资源扫描](../scan-match.md)
