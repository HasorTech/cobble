---
slug: /guides/settings-sources
sidebar_position: 2
title: "Load settings from files, strings and streams"
sidebar_label: "File loading"
description: "Load settings from the classpath, File or URI with DefaultSettings. Choose a parser for YAML strings, UTF-8 byte streams and character readers."
keywords: ["Cobble", "Java 17", "Configuration files", "File loading", "cobble-settings", "DefaultSettings", "classpath", "File", "URI", "properties", "Text loading", "Stream loading", "StreamType", "loadStringBody", "loadStream", "loadReader", "InputStream", "Reader", "YAML", "UTF-8", "Resource paths and character input", "IOSettings", "loadResource", "MergedSettings"]
---

The application ships with port `8080`. An external file sets `8081`. Open each source separately to check which file supplies the value.

## Load from the classpath, a File or a URI {#example}

Create `src/main/resources/defaults.properties`. The example creates and removes the external file at runtime.

```properties
server.port=8080
```

Save the code as `src/main/java/SettingsSourcesDemo.java`.

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.setting.DefaultSettings;

public class SettingsSourcesDemo {
    public static void main(String[] args) throws Exception {
        var bundled = new DefaultSettings("defaults.properties");
        System.out.println(bundled.getInteger("server.port"));
        Path file = Files.createTempFile("app-", ".properties");
        try {
            Files.writeString(file, "server.port=8081");
            var fromFile = new DefaultSettings(file.toFile());
            var fromUri = new DefaultSettings(file.toUri());
            System.out.println(fromFile.getInteger("server.port"));
            System.out.println(fromUri.getInteger("server.port"));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingsSourcesDemo
```

## Reading the output {#result}

```text
8080
8081
8081
```

The first line comes from `defaults.properties` at the classpath root. The `File` and `file:` URI point to the same temporary file, so both return `8081`. Each instance loads its own source.

## How the file name selects a parser {#file-format}

`DefaultSettings` selects XML for `.xml` and YAML for `.yaml` or `.yml`. Other suffixes use Properties. Use a `File` for a filesystem path. When you only have a stream, pass a `StreamType` explicitly.

## Text loading {#text-loading}

When a test fixture or a configuration service supplies the entire document as a string, parse it with `loadStringBody` without creating a temporary file.

Save the code as `src/main/java/SettingsTextDemo.java`.

```java
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.provider.StreamType;

public class SettingsTextDemo {
    public static void main(String[] args) throws Exception {
        String body = "retry:\n  attempts: 3";
        var cfg = new DefaultSettings();
        cfg.loadStringBody(body, StreamType.Yaml);
        System.out.println(cfg.getInteger("retry.attempts"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingsTextDemo
```

```text
3
```

The integer `attempts` belongs to `retry`. The first argument to `loadStringBody` is the two-line YAML body itself. Passing a file name here does not open a file.

Choose `StreamType.Properties`, `StreamType.Yaml` or `StreamType.Xml` to match the supplied text. If a configuration service returns a response envelope, extract the configuration body before passing it to the parser.

## Stream loading {#stream-loading}

Use `loadStream` for bytes and supply their encoding. If the caller already decoded the input, pass its `Reader` to `loadReader`. Both methods need the format.

Save the code as `src/main/java/SettingsStreamDemo.java`.

```java
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.provider.StreamType;

public class SettingsStreamDemo {
    public static void main(String[] args) throws Exception {
        var cfg = new DefaultSettings();
        byte[] bytes = "app.name=café".getBytes(StandardCharsets.UTF_8);
        try (var input = new ByteArrayInputStream(bytes)) {
            cfg.loadStream(input, StandardCharsets.UTF_8, StreamType.Properties);
        }
        try (var reader = new StringReader("app:\n  port: 9090")) {
            cfg.loadReader(reader, StreamType.Yaml);
        }
        System.out.println(cfg.getString("app.name"));
        System.out.println(cfg.getInteger("app.port"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingsStreamDemo
```

```text
café
9090
```

The first result preserves `é`. The second comes from the character stream. Both queries run after the inputs close because `cfg` retains the parsed values.

`loadStream(input, type)` uses UTF-8. For other encodings, pass a `Charset`. A `Reader` supplies characters, so its creator chooses the encoding. Use try-with-resources for inputs you open and avoid relying on their position after parsing.

## Resource paths and character input {#reader-inputs}

Reuse defaults.properties from this page and load distinct keys from a resource, a Reader, a string and UTF-8 bytes.

Save as `src/main/java/ReaderInputs.java`.

```java
import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.IOSettings;
import net.hasor.cobble.setting.provider.StreamType;

public class ReaderInputs {
    public static void main(String[] args) throws Throwable {
        var cfg = new DefaultSettings();
        IOSettings io = cfg;
        io.loadResource("defaults.properties", StreamType.Properties);
        io.loadStringBody("mode=test", StreamType.Properties);
        io.loadStream(new ByteArrayInputStream("count=3".getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8, StreamType.Properties);
        System.out.println(Arrays.asList(cfg.getString("mode"), cfg.getInteger("count")));
        io.loadReader(new StringReader("server.name=demo"), StreamType.Properties);
        System.out.println(Arrays.asList(cfg.getInteger("server.port"), cfg.getString("server.name")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReaderInputs
```

```text
[test, 3]
[8080, demo]
```

## Method reference {#api}

### Input sources {#api-input}

Choose the entry point for a resource name, string or Reader. Specify a charset for bytes and select a parser with StreamType.

`net.hasor.cobble.setting.IOSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `IOSettings.loadResource(String, StreamType)` | `mainSettings, type` | `void` |
| `IOSettings.loadStream(InputStream, StreamType)` | `mainSettings, type` | `void` |
| `IOSettings.loadStream(InputStream, Charset, StreamType)` | `mainSettings, charset, type` | `void` |
| `IOSettings.loadStringBody(String, StreamType)` | `mainSettings, type` | `void` |
| `IOSettings.loadReader(Reader, StreamType)` | `mainSettings, type` | `void` |

`net.hasor.cobble.setting.MergedSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `MergedSettings.loadResource(String, StreamType)` | `mainSettings, type` | `void` |
| `MergedSettings.loadStream(InputStream, StreamType)` | `mainSettings, type` | `void` |
| `MergedSettings.loadStream(InputStream, Charset, StreamType)` | `mainSettings, charset, type` | `void` |
| `MergedSettings.loadStringBody(String, StreamType)` | `mainSettings, type` | `void` |
| `MergedSettings.loadReader(Reader, StreamType)` | `mainSettings, type` | `void` |

## Related guides {#related}

- [Reading values](setting-values.md)
- [Merging settings](environment/configuration.md)
- [Refreshing settings](updates/setting-refresh.md)
- [Properties](formats/properties.md)
- [YAML](formats/yaml.md)
- [XML](formats/xml-settings.md)
