---
slug: /guides/setting-env
sidebar_position: 1
title: "环境变量 · 解析配置占位符"
sidebar_label: "环境变量"
description: "用 addEnv 和 evalSetting 解析 URL 模板，验证环境变量移除后的回退值，比较 SettingsWrap.getEnv 和同名配置项的读取结果。"
keywords: ["Cobble", "Java 17", "配置文件", "环境变量", "cobble-settings", "DefaultSettings", "addEnv", "removeEnv", "evalSetting", "环境变量和同名配置", "Settings", "AbstractSettings", "getEnvNames", "SettingsWrap"]
---

开发环境使用 `localhost`，部署时只替换主机名。把 `${COBBLE_DEMO_HOST:localhost}` 放进地址模板，每次调用 `evalSetting` 时解析。

## 运行示例 {#example}

将代码保存为 `src/main/java/SettingEnvDemo.java`。

```java
import net.hasor.cobble.setting.DefaultSettings;

public class SettingEnvDemo {
    public static void main(String[] args) throws Exception {
        var cfg = new DefaultSettings();
        String template = "https://${COBBLE_DEMO_HOST:localhost}/orders";
        cfg.addEnv("COBBLE_DEMO_HOST", "api.example.org");
        System.out.println(cfg.evalSetting(template));
        cfg.removeEnv("COBBLE_DEMO_HOST");
        System.out.println(cfg.evalSetting(template));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingEnvDemo
```

## 结果说明 {#result}

```text
https://api.example.org/orders
https://localhost/orders
```

第一次解析使用 `addEnv` 写入的主机。`removeEnv` 删除该实例的变量后，第二次解析使用冒号后的 `localhost`。这两次操作都不会修改操作系统环境。

## 变量从哪里来 {#precedence}

`DefaultSettings` 初始化时先读取 JVM 系统属性，再读取进程环境变量。键名转为大写后，同名的环境变量优先。示例对同一个模板求值两次，保留了每次重新解析所需的原始文本。

## 环境变量和同名配置 {#wrapped-environment}

给环境变量和配置键写入不同值，比较原对象、包装对象和模板展开的结果。当前实现中 SettingsWrap.getEnv 调用底层 getString，读取同名配置项。

保存为 `src/main/java/WrappedEnvironment.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.SettingsWrap;

public class WrappedEnvironment {
    public static void main(String[] args) throws Throwable {
        Settings base = new DefaultSettings();
        Settings s = new SettingsWrap(base);
        String key = "COBBLE_SAMPLE_ZONE";
        s.setSetting(key, "config");
        s.addEnv(key, "env");
        System.out.println(Arrays.asList(s.getEnvNames()).contains(key));
        System.out.println(Arrays.asList(
                base.getEnv(key), s.getEnv(key), s.evalSetting("${COBBLE_SAMPLE_ZONE}")));
        s.removeEnv(key);
        System.out.println(base.getEnv(key) == null);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WrappedEnvironment
```

```text
true
[env, config, env]
true
```

直接读取和模板展开都得到 env，包装器的同名查询得到 config。

## 方法参考 {#api}

### 环境和占位符 {#api-variables}

只要替换一段模板时调用 evalSetting。自定义环境项使用完后按键移除，检查包装器读取时注意区分配置键和环境键。

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.evalSetting(String)` | `evalString` | `String` |
| `Settings.getEnvNames()` | `—` | `String[]` |
| `Settings.getEnv(String)` | `name` | `String` |
| `Settings.addEnv(String, String)` | `name, value` | `void` |
| `Settings.removeEnv(String)` | `name` | `void` |

`net.hasor.cobble.setting.AbstractSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractSettings.getEnvNames()` | `—` | `String[]` |
| `AbstractSettings.getEnv(String)` | `name` | `String` |
| `AbstractSettings.addEnv(String, String)` | `name, value` | `void` |
| `AbstractSettings.removeEnv(String)` | `name` | `void` |

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.evalSetting(String)` | `evalString` | `String` |
| `SettingsWrap.getEnvNames()` | `—` | `String[]` |
| `SettingsWrap.getEnv(String)` | `name` | `String` |
| `SettingsWrap.addEnv(String, String)` | `name, value` | `void` |
| `SettingsWrap.removeEnv(String)` | `name` | `void` |

`net.hasor.cobble.setting.BasicSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicSettings.evalSetting(String)` | `evalString` | `String` |

## 延伸阅读 {#related}

- [文本加载](../settings-sources.md#text-loading)
- [配置刷新](../updates/setting-refresh.md)
