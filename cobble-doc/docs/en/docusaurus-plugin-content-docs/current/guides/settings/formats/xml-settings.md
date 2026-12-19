---
slug: /guides/xml-settings
sidebar_position: 3
title: "Read XML attributes and repeated elements"
sidebar_label: "XML"
description: "Read an XML attribute and repeated port elements as typed settings. See where the path starts and which port a scalar lookup returns."
keywords: ["Cobble", "Java 17", "Configuration files", "XML", "cobble-settings", "DefaultSettings", "StreamType", "getIntegerArray", "getInteger", "XmlSettingsReader", "readSetting"]
---

The application name is an XML attribute. Each listening port has its own child element. After loading, read both kinds of data through setting paths.

## Run the example {#example}

Save the code as `src/main/java/XmlSettingsDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.provider.StreamType;

public class XmlSettingsDemo {
    public static void main(String[] args) throws Exception {
        String xml = """
                <config>
                  <app name="orders">
                    <port>8080</port>
                    <port>9090</port>
                  </app>
                </config>
                """;
        var cfg = new DefaultSettings();
        cfg.loadStringBody(xml, StreamType.Xml);
        System.out.println(cfg.getString("app.name"));
        System.out.println(Arrays.toString(cfg.getIntegerArray("app.port")));
        System.out.println(cfg.getInteger("app.port"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=XmlSettingsDemo
```

## Reading the output {#result}

```text
orders
[8080, 9090]
9090
```

The root element `config` wraps the settings. The attribute maps to `app.name` and both child elements map to `app.port`. A scalar read returns the last port.

## Setting paths and XML paths {#root-element}

These keys address the Cobble settings tree. Omit `config` and use attribute names without an `@` prefix. To process start and end tags in document order, use the [XML stream reader](../../lang/xml/xml-stream.md).

## Method reference {#api}

### Attributes and elements {#api-xml-reader}

The root is a container. Read attributes and children by path and use arrays to check the order of repeated elements.

`net.hasor.cobble.setting.provider.xml.XmlSettingsReader`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `XmlSettingsReader.readSetting(Reader, Settings)` | `reader, readTo` | `void` |

## Related guides {#related}

- [Multiple values](../structure/setting-multiple.md)
- [Namespaces](../structure/setting-namespace.md)
