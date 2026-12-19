---
slug: /guides/configuration
sidebar_position: 2
title: "Merge settings and resolve duplicate keys"
sidebar_label: "Merging settings"
description: "Compare Properties and YAML merge order in DefaultSettings and load three formats into one destination using SettingsReader implementations."
keywords: ["Cobble", "Java 17", "Configuration files", "Merging settings", "cobble-settings", "DefaultSettings", "loadStringBody", "StreamType", "Properties", "YAML", "getIntegerArray", "Read into one settings object", "SettingsReader", "readSetting"]
---

Two configuration files define `server.port` in the same namespace. In this example the last value wins for a scalar lookup. An array preserves both values in load order.

## Reverse the load order {#merge}

Two strings stand in for the files. Each run starts with a fresh instance so values from the first run cannot affect the second.

Save the code as `src/main/java/MergeDemo.java`.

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

## Compare the scalar and array results {#run}

```bash
mvn -q compile exec:java -Dexec.mainClass=MergeDemo
```

```text
9090
[8080, 9090]
8080
[9090, 8080]
```

Properties followed by YAML selects `9090`. Reversing the order selects `8080` and reverses the array. Both parsers produce the same dotted path, `server.port`.

## Choosing the load order {#order}

Load shared defaults first and deployment overrides last. Inspect the array to understand which inputs contributed. To discard earlier values, replace them explicitly with `setSetting`.

## Read into one settings object {#format-readers}

When a Reader is available, select the SettingsReader for its format. Parse distinct keys into a single destination to isolate format handling from override order.

Save as `src/main/java/FormatReaders.java`.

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

## Method reference {#api}

### Reader contract {#api-parser}

A custom reader receives characters and a destination. Check collisions when reusing a destination across sources.

`net.hasor.cobble.setting.provider.SettingsReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingsReader.readSetting(Reader, Settings)` | `reader, readTo` | `void` |

## Related guides {#related}

- [Multiple values](../structure/setting-multiple.md)
- [Modifying settings](../updates/setting-updates.md)
- [Refreshing settings](../updates/setting-refresh.md)
