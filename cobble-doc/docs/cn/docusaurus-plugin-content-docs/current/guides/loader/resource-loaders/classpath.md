---
slug: /guides/classpath
sidebar_position: 1
title: "类路径加载器 · ClassPathResourceLoader"
sidebar_label: "类路径加载器"
description: "用 ResourcesUtils 定位 Java 类路径中的资源，用 ClassPathResourceLoader 检查路径并读取类文件头。对比类路径、外部目录和独立 JAR 的适用场景。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "类路径加载器", "ResourcesUtils", "ClassPathResourceLoader", "getResource", "exist", "getResourceAsStream", "HexUtils", "CAFEBABE", "ResourceLoader", "AbstractResourceLoader", "getClassLoader"]
---

随应用一起打包的资源可以从类路径读取。先检查资源名能否解析，再打开流读取内容。

## 定位类路径资源 {#locate}

已知资源名时，用 `ResourcesUtils.getResource` 获取 URL。如果还需要检查存在性或连续打开多个文件，可以为同一来源创建一个加载器。

保存为 `src/main/java/ResourceSourcesDemo.java`。

```java
import net.hasor.cobble.ResourcesUtils;
import net.hasor.cobble.loader.providers.ClassPathResourceLoader;

public class ResourceSourcesDemo {
    public static void main(String[] args) throws Exception {
        String path = "net/hasor/cobble/StringUtils.class";
        System.out.println(ResourcesUtils.getResource(path) != null);
        try (var loader = new ClassPathResourceLoader()) {
            System.out.println(loader.exist(path));
            System.out.println(loader.exist("missing/app.properties"));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ResourceSourcesDemo
```

```text
true
true
false
```

前两行查找依赖里的 `StringUtils.class`，分别验证能否取得 URL 和加载器能否找到它。第三行用一个不存在的路径验证失败分支。

## 读取资源内容 {#read}

资源可能打包在 JAR 里。使用 `getResourceAsStream` 可以直接读取字节，无需解压或把资源 URL 转成磁盘路径。

保存为 `src/main/java/ClasspathDemo.java`。

```java
import net.hasor.cobble.codec.HexUtils;
import net.hasor.cobble.loader.providers.ClassPathResourceLoader;

public class ClasspathDemo {
    public static void main(String[] args) throws Exception {
        try (var loader = new ClassPathResourceLoader();
             var in = loader.getResourceAsStream("net/hasor/cobble/StringUtils.class")) {
            if (in == null) {
                throw new IllegalStateException("StringUtils.class missing from classpath");
            }
            System.out.println(HexUtils.bytes2hex(in.readNBytes(4)));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClasspathDemo
```

```text
CAFEBABE
```

`readNBytes(4)` 只读文件头。`HexUtils.bytes2hex` 将这四个字节显示为 `CAFEBABE`，这是 Java 类文件的魔数。

从类路径根目录写起。比如 `src/main/resources/db/app.properties` 打包后通常使用 `db/app.properties`。检查大小写和实际打包内容，拿到 `null` 时先处理缺失情况，再读取流。

## 文件不在类路径时 {#choose-source}

部署时指定的目录使用 `PathResourceLoader`。要直接检查未加入类路径的 JAR，使用 `JarResourceLoader`。两者都可以按相对路径读取资源。

## 方法参考 {#api}

### 资源查找契约 {#api-resource-access}

单数入口只查一份资源，复数入口用于检查同名文件。大小为负表示来源没有提供长度。使用完每个返回的流后都要关闭。

`net.hasor.cobble.loader.ResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ResourceLoader.getResource(String)` | `resource` | `URL` |
| `ResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `ResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `ResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `ResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `ResourceLoader.exist(String)` | `resource` | `boolean` |
| `ResourceLoader.getManifest(String)` | `resource` | `Manifest` |

`net.hasor.cobble.loader.AbstractResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractResourceLoader.close()` | `—` | `void` |

### 类加载器来源 {#api-class-path}

传入类加载器可限定搜索范围。获取资源 URL 后再决定按流读取或检查清单，不能依靠长度判断文件是否存在。

<details>
<summary>ClassPathResourceLoader 的 10 个方法签名</summary>

`net.hasor.cobble.loader.providers.ClassPathResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ClassPathResourceLoader.getClassLoader()` | `—` | `ClassLoader` |
| `ClassPathResourceLoader.getResource(String)` | `resource` | `URL` |
| `ClassPathResourceLoader.getResourceAsStream(String)` | `resource` | `InputStream` |
| `ClassPathResourceLoader.getResourceSize(String)` | `resource` | `long` |
| `ClassPathResourceLoader.getResources(String)` | `resource` | `List<URL>` |
| `ClassPathResourceLoader.getResourcesAsStream(String)` | `resource` | `List<InputStream>` |
| `ClassPathResourceLoader.exist(String)` | `resource` | `boolean` |
| `ClassPathResourceLoader.scanResources(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `List<T>` |
| `ClassPathResourceLoader.scanOneResource(MatchType, Predicate<URI>, Scanner<T>, String[])` | `matchType, matcher, scanner, scanPaths` | `T` |
| `ClassPathResourceLoader.getManifest(String)` | `resource` | `Manifest` |

</details>

**延伸阅读**　[目录加载器](external.md) · [JAR 加载器](resource-loading.md)
