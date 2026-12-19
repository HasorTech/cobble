---
slug: /guides/setting-namespace
sidebar_position: 3
title: "Isolate configuration keys with namespaces"
sidebar_label: "Namespaces"
description: "Store a port for each service under the same key. Select a namespace with getSettings and see whether a view reflects later changes."
keywords: ["Cobble", "Java 17", "Configuration files", "Namespaces", "cobble-settings", "DefaultSettings", "Settings", "getSettings", "setSetting", "namespace", "Writing and removing scoped keys", "getSettingArray", "SettingsWrap", "BasicSettings"]
---

Orders and billing both use the key `port`. Assign a namespace to each service so that every key can keep its original name.

## Run the example {#example}

Save the code as `src/main/java/SettingNamespaceDemo.java`.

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

## Reading the output {#result}

```text
8080
9090
8081
```

Each view reads its own port. The original `orders` view sees `8081` after the update because it still refers to the same underlying tree.

## Choosing a namespace {#scope}

Populate the settings before calling `getSettings` with an existing name. Use `getSettingArray()` to list namespaces. When services share keys, select a view explicitly to avoid picking up another service’s value from a root lookup.

## Writing and removing scoped keys {#scoped-keys}

Write two ports into a named space and read through its view. Remove the scoped key explicitly and check the default value separately.

Save as `src/main/java/ScopedKeys.java`.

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

## Method reference {#api}

### Enumerating and selecting namespaces {#api-views}

Enumerate the namespaces and obtain a named view. Read the same path through separate views to compare tenant or service settings.

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Settings.getSettingArray()` | `—` | `String[]` |
| `Settings.getSettings(String)` | `namespace` | `Settings` |

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingsWrap.getSettingArray()` | `—` | `String[]` |
| `SettingsWrap.getSettings(String)` | `namespace` | `Settings` |

`net.hasor.cobble.setting.BasicSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicSettings.getSettingArray()` | `—` | `String[]` |
| `BasicSettings.getSettings(String)` | `namespace` | `BasicSettings` |

## Related guides {#related}

- [Configuration nodes](setting-nodes.md)
- [Modifying settings](../updates/setting-updates.md)
