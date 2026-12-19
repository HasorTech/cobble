---
slug: /guides/yaml
sidebar_position: 1
title: "Read nested YAML settings and lists"
sidebar_label: "YAML"
description: "Load an application name and a list of regions from YAML. Compare getStringArray with getString to see how to retain every list item."
keywords: ["Cobble", "Java 17", "Configuration files", "YAML", "cobble-settings", "DefaultSettings", "StreamType", "getStringArray", "getString", "YamlSettingsReader", "readSetting"]
---

An application has one name but may run in several regions. Use `getStringArray` to retrieve every entry in a YAML list.

## Run the example {#example}

Save the code as `src/main/java/YamlDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.provider.StreamType;

public class YamlDemo {
    public static void main(String[] args) throws Exception {
        String yaml = """
                app:
                  name: orders
                  regions:
                    - east
                    - west
                """;
        var cfg = new DefaultSettings();
        cfg.loadStringBody(yaml, StreamType.Yaml);
        System.out.println(cfg.getString("app.name"));
        System.out.println(Arrays.toString(cfg.getStringArray("app.regions")));
        System.out.println(cfg.getString("app.regions"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=YamlDemo
```

## Reading the output {#result}

```text
orders
[east, west]
west
```

`app.name` is a scalar. The array at `app.regions` preserves both entries in their original order. Reading one string at the same path returns only `west`.

## Checking indentation {#indentation}

Align `name` and `regions` under `app` and indent the list items one level further. Moving `regions` to the left margin changes its lookup path to `regions`. The same rule applies to a `.yml` file.

## Method reference {#api}

### Hierarchical input {#api-yaml-reader}

Preserve YAML indentation. Access object fields as child keys and repeated values as arrays.

`net.hasor.cobble.setting.provider.yaml.YamlSettingsReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `YamlSettingsReader.readSetting(Reader, Settings)` | `reader, readTo` | `void` |

## Related guides {#related}

- [Multiple values](../structure/setting-multiple.md)
- [Configuration nodes](../structure/setting-nodes.md)
