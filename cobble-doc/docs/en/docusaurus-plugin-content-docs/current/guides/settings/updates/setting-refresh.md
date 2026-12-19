---
slug: /guides/setting-refresh
sidebar_position: 2
title: "Refresh settings or reload a changed file"
sidebar_label: "Refreshing settings"
description: "Change a properties file and call refresh. Compare placeholder expansion, the value in memory and the value from a newly loaded instance."
keywords: ["Cobble", "Java 17", "Configuration files", "Refreshing settings", "cobble-settings", "DefaultSettings", "refresh", "File", "addEnv", "setSetting", "Refreshing a wrapped view", "Settings", "SettingsWrap", "BasicSettings", "AbstractSettings"]
---

`refresh()` reloads environment information and resolves placeholders still present in memory. To read an edited file, create a new `DefaultSettings` from it.

## Run the example {#example}

Save the code as `src/main/java/SettingRefreshDemo.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.setting.DefaultSettings;

public class SettingRefreshDemo {
    public static void main(String[] args) throws Exception {
        Path file = Files.createTempFile("mode-", ".properties");
        try {
            Files.writeString(file, "mode=local");
            var cfg = new DefaultSettings(file.toFile());
            cfg.addEnv("COBBLE_DEMO_COLOR", "blue");
            cfg.setSetting("color", "${COBBLE_DEMO_COLOR}");
            Files.writeString(file, "mode=production");
            cfg.refresh();
            System.out.println(cfg.getString("color"));
            System.out.println(cfg.getString("mode"));
            System.out.println(new DefaultSettings(file.toFile()).getString("mode"));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingRefreshDemo
```

## Reading the output {#result}

```text
blue
local
production
```

The first line shows that `refresh()` expanded the color placeholder in memory. The existing instance still reports `local`. Only the new instance opens the edited file and reads `production`.

## When to reload a file {#reload}

After a file changes, load a fresh instance and validate required fields before switching the application to it. Expansion replaces placeholders with values. Keep the original template and call `evalSetting` if the value must track later variable changes.

## Refreshing a wrapped view {#refresh-view}

Refresh the underlying settings through a wrapper and inspect both a node and its array view. Only test the presence of diagnostic text to avoid exposing configuration values.

Save as `src/main/java/RefreshView.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.SettingsWrap;

public class RefreshView {
    public static void main(String[] args) throws Throwable {
        SettingsWrap view = new SettingsWrap(new DefaultSettings());
        Settings s = view;
        s.setSetting("app.port", 8080);
        s.refresh();
        System.out.println(Arrays.asList(
                s.getNode("app").getSubValue("port"), s.getNodeArray("app").length));
        System.out.println(!view.toString().isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RefreshView
```

```text
[8080, 1]
true
```

## Method reference {#api}

### Reevaluation and diagnostics {#api-refresh}

Refresh reevaluates in-memory settings. Reload the source to see disk changes. Avoid logging an entire configuration containing credentials.

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Settings.refresh()` | `—` | `void` |

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingsWrap.refresh()` | `—` | `void` |
| `SettingsWrap.toString()` | `—` | `String` |

`net.hasor.cobble.setting.BasicSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicSettings.refresh()` | `—` | `void` |

`net.hasor.cobble.setting.AbstractSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractSettings.toString()` | `—` | `String` |

## Related guides {#related}

- [File loading](../settings-sources.md)
- [Environment variables](../environment/setting-env.md)
- [Merging settings](../environment/configuration.md)
