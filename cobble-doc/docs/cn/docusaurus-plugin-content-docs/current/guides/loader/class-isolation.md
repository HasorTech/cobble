---
slug: /guides/class-isolation
sidebar_position: 4
title: "类隔离 · CobbleClassLoader"
sidebar_label: "类隔离"
description: "使用两个 CobbleClassLoader 加载同名类，比较定义加载器和 Class 对象，定位插件之间的 ClassCastException 并规划共享接口。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "类隔离", "CobbleClassLoader", "addIncludePackages", "ClassCastException", "ClassPathResourceLoader", "隔离状态和资源归属", "getResourceLoader"]
---

当两个插件各自带有同一个库时，先确认它们是否应该共享类型。若只需限制配置文件的可见范围，参见[隔离加载器](resource-loaders/visibility.md)。

## 隔离同名类 {#class-identity}

两个插件即使使用相同的类名，也可能持有不同的类型。用 `addIncludePackages` 让两个加载器分别加载示例类，再比较它们的定义加载器。

保存为 `src/main/java/ClassIsolationDemo.java`。

```java
import net.hasor.cobble.loader.CobbleClassLoader;
import net.hasor.cobble.loader.providers.ClassPathResourceLoader;

public class ClassIsolationDemo {
    public static void main(String[] args) throws Exception {
        var parent = ClassIsolationDemo.class.getClassLoader();
        try (var source = new ClassPathResourceLoader(parent)) {
            var a = new CobbleClassLoader(parent, source);
            var b = new CobbleClassLoader(parent, source);
            String name = "net.hasor.cobble.StringUtils";
            a.addIncludePackages(name);
            b.addIncludePackages(name);
            var left = a.loadClass(name);
            var right = b.loadClass(name);
            System.out.println(left.getName().equals(right.getName()));
            System.out.println(left == right);
            System.out.println(left.getClassLoader() == a);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassIsolationDemo
```

```text
true
false
true
```

类名相同，`left == right` 却是 `false`。最后一行验证左侧类由 `a` 定义。JVM 判断类型身份时同时考虑二进制类名和定义加载器。

把宿主和插件共同使用的接口交给同一个父加载器，隔离范围只包含插件私有实现。遇到同名类型的 `ClassCastException` 时，分别打印两边的 `getClassLoader()`。

## 隔离状态和资源归属 {#loader-owner}

把目录加载器转换成类加载器，查看归属和初始隔离状态。设置排除包后检查本地资源的枚举和流入口。

保存为 `src/main/java/LoaderOwner.java`。

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import net.hasor.cobble.io.FileUtils;
import net.hasor.cobble.loader.ResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class LoaderOwner {
    public static void main(String[] args) throws Throwable {
        Path dir = Files.createTempDirectory("owner");
        try (ResourceLoader source = new PathResourceLoader(dir.toFile())) {
            Files.writeString(dir.resolve("id.txt"), "7");
            var loader = source.toClassLoader(LoaderOwner.class.getClassLoader());
            System.out.println(Arrays.asList(
                    loader.getResourceLoader() == source,
                    loader.getOwner() == loader,
                    loader.isIsolation()));
            loader.asIsolation();
            loader.addExcludePackages("demo.shared");
            System.out.println(Arrays.asList(
                    loader.isIsolation(), Collections.list(loader.findResources("id.txt")).size()));
            try (var in = loader.getResourceAsStream("id.txt")) {
                System.out.println((char) in.read());
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=LoaderOwner
```

```text
[true, true, false]
[true, 1]
7
```

## 方法参考 {#api}

### 隔离策略 {#api-isolation}

开启隔离后检查归属加载器。包含和排除规则用于控制类解析，资源入口可分别返回流和 URL 枚举。

`net.hasor.cobble.loader.CobbleClassLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CobbleClassLoader.getResourceLoader()` | `—` | `ResourceLoader` |
| `CobbleClassLoader.getOwner()` | `—` | `CobbleClassLoader` |
| `CobbleClassLoader.isIsolation()` | `—` | `boolean` |
| `CobbleClassLoader.asIsolation()` | `—` | `void` |
| `CobbleClassLoader.addIncludePackages(String)` | `packageOrClass` | `void` |
| `CobbleClassLoader.addExcludePackages(String)` | `packageOrClass` | `void` |
| `CobbleClassLoader.findResources(String)` | `resource` | `Enumeration<URL>` |
| `CobbleClassLoader.getResourceAsStream(String)` | `resource` | `InputStream` |

**延伸阅读**　[类加载](class-loading.md) · [隔离加载器](resource-loaders/visibility.md)
