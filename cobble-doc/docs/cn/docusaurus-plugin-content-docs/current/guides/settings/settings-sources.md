---
slug: /guides/settings-sources
sidebar_position: 2
title: "用 DefaultSettings 加载配置文件、文本和输入流"
sidebar_label: "文件加载"
description: "用 DefaultSettings 加载类路径资源、外部文件和 URI，按后缀选择解析器。通过 loadStringBody、loadStream 和 loadReader 读取 YAML 文本及 UTF-8 字节流。"
keywords: ["Cobble", "Java 17", "配置文件", "文件加载", "cobble-settings", "DefaultSettings", "classpath", "File", "URI", "properties", "文本加载", "输入流加载", "StreamType", "loadStringBody", "loadStream", "loadReader", "InputStream", "Reader", "YAML", "UTF-8", "资源路径和字符输入", "IOSettings", "loadResource", "MergedSettings"]
---

项目自带的默认端口是 `8080`，运维提供的外部文件写着 `8081`。先分别打开两个来源，确认读到的是哪份配置。

## 从类路径、File 或 URI 加载 {#example}

新建 `src/main/resources/defaults.properties`。示例会在运行时创建并删除另一份外部文件。

```properties
server.port=8080
```

将代码保存为 `src/main/java/SettingsSourcesDemo.java`。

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

## 结果说明 {#result}

```text
8080
8081
8081
```

第一行来自类路径根目录的 `defaults.properties`。后两次读取同一份临时文件，分别传入 `File` 和 `file:` URI，因此都得到 `8081`。三个实例互相独立。

## 如何选择解析器 {#file-format}

`DefaultSettings` 按资源名后缀选择格式。`.xml` 使用 XML，`.yaml` 和 `.yml` 使用 YAML，其余按 Properties 处理。外部文件路径用 `File` 表达更清楚。只有流、没有文件名时可显式传 `StreamType`。

## 文本加载 {#text-loading}

测试用例或配置中心已经给出了完整的字符串时，`loadStringBody` 可以直接解析正文，无需创建临时文件。

将代码保存为 `src/main/java/SettingsTextDemo.java`。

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

`retry` 是父节点，`attempts` 是其下的整数。`loadStringBody` 的第一个参数就是上面两行 YAML，传文件名不会打开对应文件。

三种常用取值为 `StreamType.Properties`、`StreamType.Yaml`、`StreamType.Xml`。格式由调用方指定。配置中心返回的若是带状态码和正文的响应对象，先取出配置正文再交给解析器。

## 输入流加载 {#stream-loading}

拿到字节流时，用 `loadStream` 指定字符集。上游已经完成解码、交给你的是 `Reader` 时，直接用 `loadReader`。两种入口都要传入格式。

将代码保存为 `src/main/java/SettingsStreamDemo.java`。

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

第一行保留了 `é`，第二行来自字符流。两次查询都发生在输入关闭后，解析出的值保留在 `cfg` 中。

`loadStream(input, type)` 默认用 UTF-8。其他编码要用带 `Charset` 的重载。`Reader` 已经提供字符，编码由创建它的代码决定。用 `try` 管理自己打开的资源，读取完成后不要再依赖流的位置。

## 资源路径和字符输入 {#reader-inputs}

复用本页的 defaults.properties，分别从资源、Reader、字符串和 UTF-8 字节流加载不同的键。

保存为 `src/main/java/ReaderInputs.java`。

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

## 方法参考 {#api}

### 按输入来源加载 {#api-input}

资源名、内存字符串和 Reader 各有入口。字节流应显式选择字符集，StreamType 决定采用的解析器。

`net.hasor.cobble.setting.IOSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `IOSettings.loadResource(String, StreamType)` | `mainSettings, type` | `void` |
| `IOSettings.loadStream(InputStream, StreamType)` | `mainSettings, type` | `void` |
| `IOSettings.loadStream(InputStream, Charset, StreamType)` | `mainSettings, charset, type` | `void` |
| `IOSettings.loadStringBody(String, StreamType)` | `mainSettings, type` | `void` |
| `IOSettings.loadReader(Reader, StreamType)` | `mainSettings, type` | `void` |

`net.hasor.cobble.setting.MergedSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `MergedSettings.loadResource(String, StreamType)` | `mainSettings, type` | `void` |
| `MergedSettings.loadStream(InputStream, StreamType)` | `mainSettings, type` | `void` |
| `MergedSettings.loadStream(InputStream, Charset, StreamType)` | `mainSettings, charset, type` | `void` |
| `MergedSettings.loadStringBody(String, StreamType)` | `mainSettings, type` | `void` |
| `MergedSettings.loadReader(Reader, StreamType)` | `mainSettings, type` | `void` |

## 延伸阅读 {#related}

- [配置取值](setting-values.md)
- [配置合并](environment/configuration.md)
- [配置刷新](updates/setting-refresh.md)
- [Properties](formats/properties.md)
- [YAML](formats/yaml.md)
- [XML](formats/xml-settings.md)
