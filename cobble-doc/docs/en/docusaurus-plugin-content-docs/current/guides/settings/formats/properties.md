---
slug: /guides/properties
sidebar_position: 2
title: "Read dotted keys in Properties files"
sidebar_label: "Properties"
description: "Read mail.host as a complete Properties key and look up the sibling port through getNode and getSubValue. See how dots define the path."
keywords: ["Cobble", "Java 17", "Configuration files", "Properties", "cobble-settings", "DefaultSettings", "StreamType", "getNode", "getSubValue", "PropertiesSettingsReader", "readSetting"]
---

The keys `mail.host` and `mail.port` share the prefix `mail`. Read one field by its full path or start at the parent node for a group of fields.

## Run the example {#example}

Save the code as `src/main/java/PropertiesDemo.java`.

```java
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.provider.StreamType;

public class PropertiesDemo {
    public static void main(String[] args) throws Exception {
        var cfg = new DefaultSettings();
        String body = "mail.host=smtp.example.org\nmail.port=587";
        cfg.loadStringBody(body, StreamType.Properties);
        System.out.println(cfg.getString("mail.host"));
        System.out.println(cfg.getNode("mail").getSubValue("port"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PropertiesDemo
```

## Reading the output {#result}

```text
smtp.example.org
587
```

`getString("mail.host")` starts at the root. Once `getNode("mail")` selects the parent, pass only `port`. `getSubValue` returns text. Use `cfg.getInteger("mail.port")` for arithmetic.

## Choosing a key path {#key-path}

A dot separates path segments. A lookup for `port` at the root addresses a different key from `mail.port`. If a value is missing, check that `getNode("mail")` finds the parent before checking the child name.

## Method reference {#api}

### Dotted keys {#api-properties-reader}

Read property keys and values into the destination. Use dotted keys to query nested paths.

`net.hasor.cobble.setting.provider.properties.PropertiesSettingsReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `PropertiesSettingsReader.readSetting(Reader, Settings)` | `reader, readTo` | `void` |

## Related guides {#related}

- [Reading values](../setting-values.md)
- [Configuration nodes](../structure/setting-nodes.md)
