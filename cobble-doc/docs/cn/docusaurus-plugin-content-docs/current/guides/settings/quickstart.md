---
slug: /guides/quickstart
sidebar_position: 1
title: "配置文件快速入门 · 读取 app.yaml"
sidebar_label: "快速入门"
description: "用 DefaultSettings 从类路径读取 app.yaml。分别省略应用名和端口，运行两次并检查 getString 和 getInteger 何时返回默认值。"
keywords: ["Cobble", "Java 17", "配置文件", "快速入门", "cobble-settings", "DefaultSettings", "Maven", "classpath", "app.yaml", "getString", "getInteger"]
---

用 `DefaultSettings` 读取 classpath 下的 `app.yaml`。同一个程序运行两次，一次省略端口，一次省略应用名，就能看到默认值何时生效。

初次运行可直接使用[快速入门的示例工程](../getting-started/index.md#project)。

## 从 classpath 加载 app.yaml {#load-yaml}

新建 `src/main/resources/app.yaml`。Maven 会把它复制到类路径根目录，所以构造方法只需传入 `app.yaml`。

```yaml
app:
  name: orders
```

把代码保存为 `src/main/java/SettingsDemo.java`。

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

## 验证默认值 {#defaults}

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingsDemo
```

```text
orders:8080
```

`app.name` 取自文件。`app.port` 没有配置，`getInteger` 使用第二个参数 `8080`。

把 `app.yaml` 的内容替换为下面两行，再运行同一条命令。

```yaml
app:
  port: 9090
```

这次输出 `demo:9090`，因为 `getString("app.name", "demo")` 在缺少 `app.name` 时返回 `demo`。

更多取值示例见[基础类型和缺省值](setting-values.md#typed-options)和[配置节点](structure/setting-nodes.md#node-paths)。

## 延伸阅读 {#related}

- [文件加载](settings-sources.md)
- [YAML](formats/yaml.md)
- [配置取值](setting-values.md)
