---
slug: /guides/setting-namespace
sidebar_position: 3
title: "按命名空间隔离配置 · getSettings"
sidebar_label: "命名空间"
description: "为订单和账单服务分别设置同名端口，用 getSettings 获取命名空间视图，验证两份配置相互隔离以及视图能否读到后续修改。"
keywords: ["Cobble", "Java 17", "配置文件", "命名空间", "cobble-settings", "DefaultSettings", "Settings", "getSettings", "setSetting", "namespace", "命名空间中的增删", "getSettingArray", "SettingsWrap", "BasicSettings"]
---

订单服务和账单服务都用 `port`。把服务名作为命名空间，不用在每个键前重复服务名。

## 运行示例 {#example}

将代码保存为 `src/main/java/SettingNamespaceDemo.java`。

```java
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;

public class SettingNamespaceDemo {
    public static void main(String[] args) throws Exception {
        var cfg = new DefaultSettings();
        cfg.setSetting("port", 8080, "orders");
        cfg.setSetting("port", 9090, "billing");
        Settings orders = cfg.getSettings("orders");
        Settings billing = cfg.getSettings("billing");
        System.out.println(orders.getInteger("port"));
        System.out.println(billing.getInteger("port"));
        cfg.setSetting("port", 8081, "orders");
        System.out.println(orders.getInteger("port"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingNamespaceDemo
```

## 结果说明 {#result}

```text
8080
9090
8081
```

两个视图分别返回各自的端口。修改订单端口后，原来的 `orders` 视图随即读到 `8081`，可见它仍引用同一棵配置树。

## 何时指定命名空间 {#scope}

先写入配置，再按已有名称调用 `getSettings`。`getSettingArray()` 可以列出当前命名空间。若多个服务共享一个键名，直接在根对象上查找可能命中其他服务的值，读取时应明确选择视图。

## 命名空间中的增删 {#scoped-keys}

在指定空间中写入两个端口，读取该空间视图。删除时继续指定空间，检查默认空间的同名值。

保存为 `src/main/java/ScopedKeys.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.SettingsWrap;

public class ScopedKeys {
    public static void main(String[] args) throws Throwable {
        Settings s = new SettingsWrap(new DefaultSettings());
        s.setSetting("port", "80");
        s.setSetting("port", "81", "east");
        s.addSetting("port", "82", "east");
        var east = s.getSettings("east");
        System.out.println(Arrays.toString(east.getIntegerArray("port")));
        System.out.println(Arrays.asList(s.getSettingArray().length > 0, s.getString("port")));
        s.removeSetting("port", "east");
        System.out.println(s.getSettings("east").getString("port", "absent"));
        s.removeSetting("port");
        System.out.println(s.getString("port", "absent"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ScopedKeys
```

```text
[81, 82]
[true, 80]
absent
absent
```

## 方法参考 {#api}

### 枚举和选择空间 {#api-views}

先列出命名空间，再按名称获取视图。在不同空间中读取同一路径可以比较租户或服务配置。

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.getSettingArray()` | `—` | `String[]` |
| `Settings.getSettings(String)` | `namespace` | `Settings` |

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.getSettingArray()` | `—` | `String[]` |
| `SettingsWrap.getSettings(String)` | `namespace` | `Settings` |

`net.hasor.cobble.setting.BasicSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicSettings.getSettingArray()` | `—` | `String[]` |
| `BasicSettings.getSettings(String)` | `namespace` | `BasicSettings` |

## 延伸阅读 {#related}

- [配置节点](setting-nodes.md)
- [配置修改](../updates/setting-updates.md)
