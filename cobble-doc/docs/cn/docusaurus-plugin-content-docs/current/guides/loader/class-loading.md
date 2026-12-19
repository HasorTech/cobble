---
slug: /guides/class-loading
sidebar_position: 3
title: "类加载 · CobbleClassScanner"
sidebar_label: "类加载"
description: "使用 CobbleResourceScanner 按父类、类型特征和注解筛选类名，通过 ClassMatcherContext 检查父类元数据，再加载 Class 对象。"
keywords: ["Cobble", "Java 17", "cobble-loader", "加载器", "类加载", "CobbleResourceScanner", "CobbleClassScanner", "ClassMatchers.subClassesOf", "getClassNamesSet", "getClassSet", "ClassLoader", "按字节码特征筛选", "ClassMatcher", "matcher", "ClassMatcherContext", "getClassInfo"]
---

发现插件实现时，先决定需要类名还是类型。生成候选清单只需类名，检查构造方法和注解则需要 `Class` 对象。下面两个示例使用同一个依赖 JAR 和相同的筛选条件。

## 按条件筛选类名 {#class-names}

制作插件清单时，先用 `getClassNamesSet` 收集类名。传入包名缩小范围，再用 `ClassMatchers.subClassesOf` 保留继承 `AbstractResourceLoader` 的候选类。

保存为 `src/main/java/ClassDiscoveryDemo.java`。

```java
import java.io.File;
import net.hasor.cobble.loader.AbstractResourceLoader;
import net.hasor.cobble.loader.ClassMatchers;
import net.hasor.cobble.loader.CobbleResourceScanner;
import net.hasor.cobble.loader.providers.JarResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ClassDiscoveryDemo {
    public static void main(String[] args) throws Exception {
        var location = PathResourceLoader.class.getProtectionDomain().getCodeSource().getLocation();
        var jar = new File(location.toURI());
        try (var loader = new JarResourceLoader(jar)) {
            var scanner = new CobbleResourceScanner(loader);
            var names = scanner.getClassNamesSet(new String[]{"net.hasor.cobble.loader.providers"},
                    ClassMatchers.subClassesOf(AbstractResourceLoader.class));
            System.out.println(names.contains(PathResourceLoader.class.getName()));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassDiscoveryDemo
```

```text
true
```

示例从 `PathResourceLoader` 的代码来源定位依赖 JAR。结果集合包含它的全限定名，因此输出 `true`。比较时使用点分隔的类名。

示例假设依赖以 JAR 形式存在。如果 IDE 将模块映射到编译输出目录，用 `PathResourceLoader` 扫描该目录。需要反射调用时，再选择返回 `Class` 的扫描器。

## 加载匹配的类 {#load-classes}

要检查构造方法或注解，使用 `CobbleClassScanner.getClassSet`。构造扫描器时同时指定负责解析类的 `ClassLoader` 和提供扫描条目的资源加载器。

保存为 `src/main/java/ClassLoadingDemo.java`。

```java
import java.io.File;
import net.hasor.cobble.loader.AbstractResourceLoader;
import net.hasor.cobble.loader.ClassMatchers;
import net.hasor.cobble.loader.CobbleClassScanner;
import net.hasor.cobble.loader.providers.JarResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ClassLoadingDemo {
    public static void main(String[] args) throws Exception {
        var location = PathResourceLoader.class.getProtectionDomain().getCodeSource().getLocation();
        var jar = new File(location.toURI());
        try (var loader = new JarResourceLoader(jar)) {
            var scanner = new CobbleClassScanner(ClassLoadingDemo.class.getClassLoader(), loader);
            var types = scanner.getClassSet(new String[]{"net.hasor.cobble.loader.providers"},
                    ClassMatchers.subClassesOf(AbstractResourceLoader.class));
            System.out.println(types.contains(PathResourceLoader.class));
            System.out.println(types.stream().allMatch(AbstractResourceLoader.class::isAssignableFrom));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassLoadingDemo
```

```text
true
true
```

第一行确认结果包含应用引用的 `PathResourceLoader.class`。第二行用 `isAssignableFrom` 验证每个结果都能赋给 `AbstractResourceLoader` 类型的变量。

本例扫描依赖 JAR，应用类加载器也能访问该依赖。扫描外部插件时，检查所选类加载器能否解析插件及其依赖。取得 `Class` 后仍需单独选择构造方法才能创建实例。

## 按字节码特征筛选 {#class-features}

用模块自身的 JAR 作为扫描范围。分别检查类型特征和注解，再通过上下文读取父类元数据。最后用空输入演示 any 接受任意值。

保存为 `src/main/java/ClassFeatures.java`。

```java
import java.io.File;
import java.util.Arrays;
import net.hasor.cobble.loader.AbstractResourceLoader;
import net.hasor.cobble.loader.ClassMatchers;
import net.hasor.cobble.loader.CobbleResourceScanner;
import net.hasor.cobble.loader.providers.JarResourceLoader;
import net.hasor.cobble.loader.providers.PathResourceLoader;

public class ClassFeatures {
    public static void main(String[] args) throws Throwable {
        var location = PathResourceLoader.class.getProtectionDomain().getCodeSource().getLocation();
        try (var loader = new JarResourceLoader(new File(location.toURI()))) {
            var scanner = new CobbleResourceScanner(loader);
            String[] packages = {"net.hasor.cobble.loader.providers"};
            var byType = ClassMatchers.featureWith(AbstractResourceLoader.class);
            var marked = ClassMatchers.annotatedWith(Deprecated.class);
            var names = scanner.getClassNamesSet(packages, ctx -> {
                var info = ctx.getClassInfo();
                if (!info.className.equals(PathResourceLoader.class.getName())) return false;
                System.out.println(Arrays.asList(marked.matcher(ctx), byType.matcher(ctx)));
                return ctx.loadClass(info.superName) != null;
            });
            System.out.println(Arrays.asList(
                    names.contains(PathResourceLoader.class.getName()), ClassMatchers.any().test(null)));
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassFeatures
```

```text
[false, true]
[true, true]
```

PathResourceLoader 继承 AbstractResourceLoader，类上没有 Deprecated 注解。

## 方法参考 {#api}

### 类元数据 {#api-bytecode}

先读取类型、继承和注解信息。featureWith 同时考虑类型关系和注解，annotatedWith 只检查注解。

`net.hasor.cobble.loader.CobbleResourceScanner`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CobbleResourceScanner.getClassNamesSet(String[], ClassMatcher)` | `loadPackages, matcher` | `Set<String>` |
| `CobbleResourceScanner.loadClassInfo(String)` | `className` | `ClassInfo` |

`net.hasor.cobble.loader.ClassMatcher`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ClassMatcher.matcher(ClassMatcherContext)` | `context` | `boolean` |

`net.hasor.cobble.loader.ClassMatcher.ClassMatcherContext`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ClassMatcher.ClassMatcherContext.getClassInfo()` | `—` | `ClassInfo` |
| `ClassMatcher.ClassMatcherContext.loadClass(String)` | `className` | `ClassInfo` |

`net.hasor.cobble.loader.ClassMatchers`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ClassMatchers.any()` | `—` | `Predicate<?>` |
| `ClassMatchers.featureWith(Class<?>)` | `annotationType` | `ClassMatcher` |
| `ClassMatchers.annotatedWith(Class<?>)` | `annotationType` | `ClassMatcher` |
| `ClassMatchers.subClassesOf(Class<?>)` | `superclass` | `ClassMatcher` |

### 从名称到类型 {#api-classes}

需要反射时再加载 Class 对象。扫描包控制候选范围，父加载器决定共享类型的解析路径。

`net.hasor.cobble.loader.CobbleClassScanner`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `CobbleClassScanner.getClassSet(String[], Class<?>)` | `loadPackages, matcherType` | `Set<Class<?>>` |
| `CobbleClassScanner.getClassSet(ClassMatcher)` | `matcher` | `Set<Class<?>>` |
| `CobbleClassScanner.getClassSet(String[], ClassMatcher)` | `loadPackages, matcher` | `Set<Class<?>>` |

`net.hasor.cobble.loader.ResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ResourceLoader.toClassLoader(ClassLoader)` | `parent` | `CobbleClassLoader` |

`net.hasor.cobble.loader.AbstractResourceLoader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractResourceLoader.toClassLoader(ClassLoader)` | `parent` | `CobbleClassLoader` |

**延伸阅读**　[类隔离](class-isolation.md)
