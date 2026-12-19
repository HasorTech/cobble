---
slug: /guides/yaml
sidebar_position: 1
title: "读取 YAML 嵌套配置和列表"
sidebar_label: "YAML"
description: "用 Cobble 读取 YAML 对象中的应用名和地区列表，比较 getStringArray 与 getString 的结果，避免只读到列表最后一项。"
keywords: ["Cobble", "Java 17", "配置文件", "YAML", "cobble-settings", "DefaultSettings", "StreamType", "getStringArray", "getString", "YamlSettingsReader", "readSetting"]
---

应用名只有一个，部署地区可能有多个。对 YAML 中的列表使用 `getStringArray`，可以一次拿到所有地区。

## 运行示例 {#example}

将代码保存为 `src/main/java/YamlDemo.java`。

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

## 结果说明 {#result}

```text
orders
[east, west]
west
```

`app.name` 对应一个标量。`app.regions` 对应两个列表项，数组按原顺序保留它们。用相同路径读取一个字符串只会得到 `west`。

## 检查 YAML 缩进 {#indentation}

`name` 和 `regions` 在 `app` 下对齐，列表项再缩进一层。若把 `regions` 移到最左侧，查询路径也要改成 `regions`。同样的规则适用于从 `.yml` 文件读入的内容。

## 方法参考 {#api}

### 层级数据解析 {#api-yaml-reader}

解析时保留 YAML 缩进。对象用子键读取，重复值用数组读取。

`net.hasor.cobble.setting.provider.yaml.YamlSettingsReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `YamlSettingsReader.readSetting(Reader, Settings)` | `reader, readTo` | `void` |

## 延伸阅读 {#related}

- [多值配置](../structure/setting-multiple.md)
- [配置节点](../structure/setting-nodes.md)
