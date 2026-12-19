---
slug: /guides/setting-env
sidebar_position: 1
title: "Resolve environment placeholders with evalSetting"
sidebar_label: "Environment variables"
description: "Expand URL templates with addEnv and evalSetting. Check fallback after removal and compare SettingsWrap.getEnv with the underlying environment."
keywords: ["Cobble", "Java 17", "Configuration files", "Environment variables", "cobble-settings", "DefaultSettings", "addEnv", "removeEnv", "evalSetting", "Environment and configuration keys", "Settings", "AbstractSettings", "getEnvNames", "SettingsWrap"]
---

Use `localhost` for development and supply a host at deployment. Put `${COBBLE_DEMO_HOST:localhost}` in a URL template and resolve it with `evalSetting`.

## Run the example {#example}

Save the code as `src/main/java/SettingEnvDemo.java`.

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

## Reading the output {#result}

```text
https://api.example.org/orders
https://localhost/orders
```

The first expansion uses the host supplied by `addEnv`. After `removeEnv`, the second expansion uses `localhost` after the colon. Both operations affect only this instance.

## Where the values come from {#precedence}

`DefaultSettings` loads JVM properties first and process environment variables second. Keys are uppercased, so an environment variable wins a name collision. The example keeps the original template to allow a second expansion.

## Environment and configuration keys {#wrapped-environment}

Give a setting and an environment variable different values. Compare direct lookup, wrapped lookup and interpolation. SettingsWrap.getEnv delegates to getString and reads the setting with the same name.

Save as `src/main/java/WrappedEnvironment.java`.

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

Direct environment lookup and interpolation yield env. The wrapper returns config.

## Method reference {#api}

### Environment and interpolation {#api-variables}

Use evalSetting for a single template. Remove temporary environment keys after use and distinguish environment lookup from a wrapped configuration lookup.

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Settings.evalSetting(String)` | `evalString` | `String` |
| `Settings.getEnvNames()` | `—` | `String[]` |
| `Settings.getEnv(String)` | `name` | `String` |
| `Settings.addEnv(String, String)` | `name, value` | `void` |
| `Settings.removeEnv(String)` | `name` | `void` |

`net.hasor.cobble.setting.AbstractSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractSettings.getEnvNames()` | `—` | `String[]` |
| `AbstractSettings.getEnv(String)` | `name` | `String` |
| `AbstractSettings.addEnv(String, String)` | `name, value` | `void` |
| `AbstractSettings.removeEnv(String)` | `name` | `void` |

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingsWrap.evalSetting(String)` | `evalString` | `String` |
| `SettingsWrap.getEnvNames()` | `—` | `String[]` |
| `SettingsWrap.getEnv(String)` | `name` | `String` |
| `SettingsWrap.addEnv(String, String)` | `name, value` | `void` |
| `SettingsWrap.removeEnv(String)` | `name` | `void` |

`net.hasor.cobble.setting.BasicSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicSettings.evalSetting(String)` | `evalString` | `String` |

## Related guides {#related}

- [Text loading](../settings-sources.md#text-loading)
- [Refreshing settings](../updates/setting-refresh.md)
