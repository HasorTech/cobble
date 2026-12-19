---
slug: /guides/properties
sidebar_position: 2
title: "Properties 配置文件的点分键"
sidebar_label: "Properties"
description: "通过邮件服务示例学习 Properties 的点分路径，用 getString 读取完整键，再用 getNode 和 getSubValue 查询同一层下的端口。"
keywords: ["Cobble", "Java 17", "配置文件", "Properties", "cobble-settings", "DefaultSettings", "StreamType", "getNode", "getSubValue", "PropertiesSettingsReader", "readSetting"]
---

`mail.host` 和 `mail.port` 共用前缀 `mail`。读取一个字段可以直接给出完整键，连续读取同组字段时可以先定位父节点。

## 运行示例 {#example}

将代码保存为 `src/main/java/PropertiesDemo.java`。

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

## 结果说明 {#result}

```text
smtp.example.org
587
```

`getString("mail.host")` 从根开始查找。`getNode("mail")` 已经定位到父节点，下一步只写 `port`。`getSubValue` 返回字符串，参与计算时可直接调用 `cfg.getInteger("mail.port")`。

## 路径怎么写 {#key-path}

点号表示层级。把 `mail.port` 写成 `port` 会从根查找另一个键。排查取值为空时，可以先确认 `getNode("mail")` 是否找到了父节点，再检查子键名。

## 方法参考 {#api}

### 点分键解析 {#api-properties-reader}

将 Properties 的键和值读入目标配置。用点分键查询嵌套路径。

`net.hasor.cobble.setting.provider.properties.PropertiesSettingsReader`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `PropertiesSettingsReader.readSetting(Reader, Settings)` | `reader, readTo` | `void` |

## 延伸阅读 {#related}

- [配置取值](../setting-values.md)
- [配置节点](../structure/setting-nodes.md)
