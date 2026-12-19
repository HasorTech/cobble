---
slug: /guides/configuration
sidebar_position: 2
title: "配置合并 · 同名配置的加载顺序"
sidebar_label: "配置合并"
description: "比较 DefaultSettings 合并 Properties 和 YAML 的顺序，再用三种 SettingsReader 向同一配置对象写入不同格式的数据。"
keywords: ["Cobble", "Java 17", "配置文件", "配置合并", "cobble-settings", "DefaultSettings", "loadStringBody", "StreamType", "Properties", "YAML", "getIntegerArray", "向同一个配置对象写入", "SettingsReader", "readSetting"]
---

同一个命名空间内，两份配置都定义了 `server.port`。对下面的两次加载，单值查询取后加载的端口，数组查询按加载顺序保留两项。

## 交换两份配置的加载顺序 {#merge}

用两个字符串模拟文件内容。每次实验都从一个新实例开始，以免把上一次加载的值带进来。

将代码保存为 `src/main/java/MergeDemo.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.provider.StreamType;

public class MergeDemo {
    public static void main(String[] args) throws Exception {
        String defaults = "server.port=8080";
        String deploy = "server:\n  port: 9090";
        var cfg = new DefaultSettings();
        cfg.loadStringBody(defaults, StreamType.Properties);
        cfg.loadStringBody(deploy, StreamType.Yaml);
        System.out.println(cfg.getInteger("server.port"));
        System.out.println(Arrays.toString(cfg.getIntegerArray("server.port")));

        var reversed = new DefaultSettings();
        reversed.loadStringBody(deploy, StreamType.Yaml);
        reversed.loadStringBody(defaults, StreamType.Properties);
        System.out.println(reversed.getInteger("server.port"));
        System.out.println(Arrays.toString(reversed.getIntegerArray("server.port")));
    }
}
```

## 对比单值和数组 {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=MergeDemo
```

```text
9090
[8080, 9090]
8080
[9090, 8080]
```

先加载 Properties，再加载 YAML，生效端口是 `9090`。交换顺序后变为 `8080`，数组也随之反转。两组查询都使用同一个点分路径 `server.port`。

## 如何安排加载顺序 {#order}

把通用配置放在前面，部署环境的配置放在后面。需要解释某个值为何生效时，可以先查看数组。若旧值必须被清除，改用 `setSetting` 显式替换。

## 向同一个配置对象写入 {#format-readers}

已有 Reader 时，可直接把不同格式交给对应的 SettingsReader。每次使用不同键，最后从同一个对象中读取三项，避免覆盖顺序影响结果。

保存为 `src/main/java/FormatReaders.java`。

```java
import java.io.IOException;
import java.io.StringReader;
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.provider.SettingsReader;
import net.hasor.cobble.setting.provider.properties.PropertiesSettingsReader;
import net.hasor.cobble.setting.provider.xml.XmlSettingsReader;
import net.hasor.cobble.setting.provider.yaml.YamlSettingsReader;

public class FormatReaders {
    public static void main(String[] args) throws Throwable {
        Settings cfg = new DefaultSettings();
        read(new PropertiesSettingsReader(), "app.name=orders", cfg);
        read(new YamlSettingsReader(), "app:\n  port: 8080", cfg);
        read(new XmlSettingsReader(), "<config><app active='true'/></config>", cfg);
        System.out.println(Arrays.asList(
                cfg.getString("app.name"), cfg.getInteger("app.port"), cfg.getBoolean("app.active")));
    }

    static void read(SettingsReader parser, String text, Settings target) throws IOException {
        try (var input = new StringReader(text)) {
            parser.readSetting(input, target);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FormatReaders
```

```text
[orders, 8080, true]
```

## 方法参考 {#api}

### 解析器契约 {#api-parser}

自定义读取器接收字符输入和目标配置对象。复用同一个目标时，检查同名键的合并结果。

`net.hasor.cobble.setting.provider.SettingsReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsReader.readSetting(Reader, Settings)` | `reader, readTo` | `void` |

## 延伸阅读 {#related}

- [多值配置](../structure/setting-multiple.md)
- [配置修改](../updates/setting-updates.md)
- [配置刷新](../updates/setting-refresh.md)
