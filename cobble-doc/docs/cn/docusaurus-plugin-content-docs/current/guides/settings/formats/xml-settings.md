---
slug: /guides/xml-settings
sidebar_position: 3
title: "读取 XML 配置的属性和重复元素"
sidebar_label: "XML"
description: "从 XML 属性读取应用名，把重复的 port 元素转为整数数组，验证配置路径从根元素的下一层开始，以及单值查询选中哪个端口。"
keywords: ["Cobble", "Java 17", "配置文件", "XML", "cobble-settings", "DefaultSettings", "StreamType", "getIntegerArray", "getInteger", "XmlSettingsReader", "readSetting"]
---

这里的 XML 描述一个应用。名称放在属性里，两个监听端口各占一个子元素。解析后可以按配置路径查询它们。

## 运行示例 {#example}

将代码保存为 `src/main/java/XmlSettingsDemo.java`。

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

## 结果说明 {#result}

```text
orders
[8080, 9090]
9090
```

根元素 `config` 只包裹配置内容。属性使用 `app.name`，重复子元素使用 `app.port`。两个端口都在数组里，单值读取返回最后一个。

## 配置路径和 XML 路径 {#root-element}

这里查询的是 Cobble 的配置树。键中省略 `config`，读取属性也不用加 `@`。如果需要按原始文档顺序处理开始标签和结束标签，请使用[流式 XML 读取](../../lang/xml/xml-stream.md)。

## 方法参考 {#api}

### 属性和元素解析 {#api-xml-reader}

以文档根为容器，属性与子元素都能通过配置路径读取。重复元素使用数组核对顺序。

`net.hasor.cobble.setting.provider.xml.XmlSettingsReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlSettingsReader.readSetting(Reader, Settings)` | `reader, readTo` | `void` |

## 延伸阅读 {#related}

- [多值配置](../structure/setting-multiple.md)
- [命名空间](../structure/setting-namespace.md)
