---
slug: /guides/proxy-diagnostics
sidebar_position: 6
title: "代理诊断"
sidebar_label: "代理诊断"
description: "用 Proxy 区分原对象、对象代理和动态生成类，检查原型类型、构造失败和诊断输出目录，并验证生成的属性可读写。"
keywords: ["Cobble", "Java 17", "动态代理", "代理诊断", "cobble-dynamic", "Proxy.isProxyObject", "Proxy.getPrototypeType", "Proxy.buildProxyClass", "DynamicConfig", "IllegalArgumentException", "final class", "检查生成类型", "Proxy", "getPrototypeType", "hasChange"]
---

已有对象时，先判断它是否为 Cobble 代理，再查找原型类。代理还没创建成功时，从抛出异常的调用开始排查。

## 识别代理对象 {#identify-proxy}

框架要按业务类型查找元数据时，先调用 `Proxy.isProxyObject` 检查对象。对 Cobble 代理使用 `Proxy.getPrototypeType` 找到原型类。

保存为 `src/main/java/ProxyTypeDemo.java`。

```java
import net.hasor.cobble.dynamic.Proxy;

public class ProxyTypeDemo {
    public static class Service {
        public String name() {
            return "orders";
        }
    }

    public static void main(String[] args) throws Exception {
        Service original = new Service();
        Service proxy = Proxy.newProxyInstance(original,
                m -> m.getName().equals("name"),
                call -> call.proceed());
        System.out.println(Proxy.isProxyObject(original));
        System.out.println(Proxy.isProxyObject(proxy));
        System.out.println(Proxy.getPrototypeType(proxy).getSimpleName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyTypeDemo
```

```text
false
true
Service
```

原对象返回 `false`，代理返回 `true`。最后打印的是原型类的简单名称 `Service`，可以用这个类继续检查业务方法和注解。

### 如何保留拦截行为 {#type-vs-instance}

`getPrototypeType` 返回类型信息。读取元数据后，业务调用仍应发给代理实例。直接调用原对象会绕过代理上的拦截器。

## 诊断代理生成失败 {#generation-failure}

代理生成失败时，先检查目标能否被继承。示例选用 `final` 类 `String` 触发异常，再用独立的 `DynamicConfig` 验证动态属性能否正常生成。

保存为 `src/main/java/ProxyDiagnosticsDemo.java`。

```java
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.Proxy;

public class ProxyDiagnosticsDemo {
    public static void main(String[] args) throws Exception {
        var config = new DynamicConfig();
        try {
            Proxy.buildProxyClass(new DynamicConfig(String.class));
        } catch (IllegalArgumentException error) {
            System.out.println(error.getClass().getSimpleName());
        }
        config.addProperty("count", int.class);
        var type = Proxy.buildProxyClass(config);
        System.out.println(type.getMethod("getCount").getReturnType().getName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ProxyDiagnosticsDemo
```

```text
IllegalArgumentException
int
```

第一行来自捕获的 `IllegalArgumentException`。第二行的 `int` 来自另一个生成类的 `getCount()` 返回类型，说明基础类型属性可以正常生成。

### 按失败位置排查 {#failure-stage}

在 `buildProxyClass` 处失败，先检查父类修饰符。若生成成功但 `getConstructor()` 失败，检查是否有公开无参构造方法。若 `getMethod` 失败，再核对访问器名称、参数类型和读写方式。

## 检查生成类型 {#generated-type}

生成前指定独立临时目录保存诊断文件。比较原始类与生成类的识别结果，检查完只删除本例创建的目录。

保存为 `src/main/java/GeneratedType.java`。

```java
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.dynamic.DynamicConfig;
import net.hasor.cobble.dynamic.Proxy;
import net.hasor.cobble.io.FileUtils;

public class GeneratedType {
    public static void main(String[] args) throws Throwable {
        Path dir = Files.createTempDirectory("proxy-debug");
        try {
            var cfg = new DynamicConfig(Service.class);
            cfg.setDebugOutputDir(dir.toFile());
            cfg.addProperty("tag", String.class);
            var type = Proxy.buildProxyClass(cfg);
            var bean = type.getConstructor().newInstance();
            BeanUtils.writeProperty(bean, "tag", "demo");
            System.out.println(Arrays.asList(
                    Proxy.isDynamicObject(bean), BeanUtils.readProperty(bean, "tag")));
            System.out.println(Arrays.asList(
                    Proxy.isProxyClass(Service.class),
                    Proxy.isProxyClass(type),
                    Proxy.isDynamicClass(type)));
            var wrapped = Proxy.newProxyInstance(new Service(), m -> true, call -> call.proceed());
            System.out.println(Proxy.isProxyClass(wrapped.getClass()));
            System.out.println(Proxy.isProxyClass(Proxy.buildInstanceClass(cfg)));
            try (var files = Files.walk(dir)) {
                System.out.println(files.anyMatch(f -> f.toString().endsWith(".class")));
            }
        } finally {
            FileUtils.deleteDirectory(dir.toFile());
        }
    }

    public static class Service {}
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=GeneratedType
```

```text
[true, demo]
[false, false, true]
true
true
true
```

只添加属性的类型通过 isDynamicClass 检查。包装已有对象或显式调用 buildInstanceClass 时，生成的类通过 isProxyClass 检查。

## 方法参考 {#api}

### 原型和生成信息 {#api-identity}

分别检查代理对象、代理类和动态类型。需要检查生成文件时在构建类型之前设置诊断目录。

`net.hasor.cobble.dynamic.Proxy`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Proxy.getPrototypeType(Object)` | `instance` | `Class<?>` |
| `Proxy.getPrototypeType(Class<?>)` | `targetType` | `Class<?>` |
| `Proxy.isProxyObject(Object)` | `instance` | `boolean` |
| `Proxy.isDynamicObject(Object)` | `instance` | `boolean` |
| `Proxy.isProxyClass(Class<?>)` | `targetType` | `boolean` |
| `Proxy.isDynamicClass(Class<?>)` | `targetType` | `boolean` |

`net.hasor.cobble.dynamic.DynamicConfig`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DynamicConfig.hasChange()` | `—` | `boolean` |
| `DynamicConfig.getSuperClass()` | `—` | `Class<?>` |
| `DynamicConfig.setDebugOutputDir(File)` | `debugOutputDir` | `void` |

## 延伸阅读 {#related}

- [查询继承关系](../lang/reflection/class-inspection.md)
- [对象代理](dynamic-proxy.md)
- [添加动态属性](extensions/dynamic-properties.md)
