---
slug: /guides/quickstart
sidebar_position: 1
title: "Read app.yaml with DefaultSettings"
sidebar_label: "Quick start"
description: "Read app.yaml from the classpath with DefaultSettings and check when getString and getInteger return defaults for missing names or ports."
keywords: ["Cobble", "Java 17", "Configuration files", "Quick start", "cobble-settings", "DefaultSettings", "Maven", "classpath", "app.yaml", "getString", "getInteger"]
---

Use `DefaultSettings` to read `app.yaml` from the classpath. Run the same program once without a port and once without a name to test both defaults.

For your first run, use the [sample project](../getting-started/index.md#project).

## Load app.yaml from the classpath {#load-yaml}

Create `src/main/resources/app.yaml`. Maven copies the file to the classpath root, so pass just `app.yaml` to the constructor.

```yaml
app:
  name: orders
```

Save this as `src/main/java/SettingsDemo.java`.

```java
import java.io.IOException;
import net.hasor.cobble.setting.DefaultSettings;

public class SettingsDemo {
    public static void main(String[] args) throws IOException {
        var settings = new DefaultSettings("app.yaml");
        String name = settings.getString("app.name", "demo");
        int port = settings.getInteger("app.port", 8080);

        System.out.println(name + ":" + port);
    }
}
```

## Check the defaults {#defaults}

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingsDemo
```

```text
orders:8080
```

The file supplies `app.name`. Since it omits `app.port`, `getInteger` uses its second argument, `8080`.

Replace the contents of `app.yaml` with the following two lines and run the same command again.

```yaml
app:
  port: 9090
```

The program now prints `demo:9090`. Calling `getString("app.name", "demo")` returns `demo` when `app.name` is missing.

Continue with [scalar defaults](setting-values.md#typed-options) and [configuration nodes](structure/setting-nodes.md#node-paths).

## Related guides {#related}

- [File loading](settings-sources.md)
- [YAML](formats/yaml.md)
- [Reading values](setting-values.md)
