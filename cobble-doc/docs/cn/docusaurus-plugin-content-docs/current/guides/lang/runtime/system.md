---
slug: /guides/system
sidebar_position: 1
title: "读取系统属性 · SystemUtils"
sidebar_label: "读取系统属性"
description: "Cobble SystemUtils · 使用 getSystemProperty 读取 JVM 系统属性。缺少指定属性时返回第二个参数，适合给本地启动参数设置默认值。"
keywords: ["Cobble", "Java 17", "运行环境", "JVM", "读取系统属性", "cobble-lang", "SystemUtils", "getSystemProperty", "环境标志", "isAndroid"]
---

## 运行示例 {#example}

保存为 `src/main/java/SystemDemo.java`。

```java
import net.hasor.cobble.SystemUtils;

public class SystemDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(SystemUtils.getSystemProperty("java.version") != null);
        System.out.println(SystemUtils.getSystemProperty("demo.missing.key", "local"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SystemDemo
```

## 结果说明 {#result}

```text
true
local
```

缺少指定属性时返回第二个参数，适合给本地启动参数设置默认值。

## 环境标志 {#runtime-flags}

将平台相关标志收集到诊断表中。检查字段和版本是否可读，具体标志值随主机变化。

保存为 `src/main/java/RuntimeFlags.java`。

```java
import java.util.Arrays;
import java.util.Map;
import net.hasor.cobble.SystemUtils;

public class RuntimeFlags {
    public static void main(String[] args) throws Exception {
        var flags = Map.of("android", SystemUtils.isAndroid(), "ikvm", SystemUtils.isIkvmDotNet(),
                "j9", SystemUtils.isJ9Jvm(), "mac", SystemUtils.isOsx(), "windows", SystemUtils.isWindows(),
                "superuser", SystemUtils.isSupperUser());
        System.out.println(Arrays.asList(flags.size(), SystemUtils.getJavaVersion() > 0));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RuntimeFlags
```

```text
[6, true]
```

## 方法参考 {#api}

### 运行平台 {#api-runtime-platform}

带默认值的查询适用于缺失属性。平台和虚拟机探测结果适合选择兼容路径，实际资源访问仍应处理失败。

`net.hasor.cobble.SystemUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SystemUtils.getJavaVersion()` | — | `int` |
| `SystemUtils.getSystemProperty(String)` | `key` | `String` |
| `SystemUtils.getSystemProperty(String, String)` | `key, defaultValue` | `String` |
| `SystemUtils.isAndroid()` | — | `boolean` |
| `SystemUtils.isIkvmDotNet()` | — | `boolean` |
| `SystemUtils.isJ9Jvm()` | — | `boolean` |
| `SystemUtils.isOsx()` | — | `boolean` |
| `SystemUtils.isSupperUser()` | — | `boolean` |
| `SystemUtils.isWindows()` | — | `boolean` |

## 延伸阅读 {#related}

- [注册退出钩子](shutdown.md)
- [选择日志实现](logs.md)
- [提取异常原因](exceptions.md)
