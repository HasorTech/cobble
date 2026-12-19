---
slug: /guides/setting-refresh
sidebar_position: 2
title: "配置刷新 · refresh 和文件重载的区别"
sidebar_label: "配置刷新"
description: "修改外部 Properties 文件后调用 refresh，比较占位符、内存值和重新加载的文件值，判断什么时候需要重新创建 DefaultSettings。"
keywords: ["Cobble", "Java 17", "配置文件", "配置刷新", "cobble-settings", "DefaultSettings", "refresh", "File", "addEnv", "setSetting", "刷新包装视图", "Settings", "SettingsWrap", "BasicSettings", "AbstractSettings"]
---

`refresh()` 会重新读取环境信息，处理内存里仍含占位符的值。要读取磁盘上刚修改的配置文件，可以重新创建 `DefaultSettings`。

## 运行示例 {#example}

将代码保存为 `src/main/java/SettingRefreshDemo.java`。

```java
import java.nio.file.Files;
import java.nio.file.Path;
import net.hasor.cobble.setting.DefaultSettings;

public class SettingRefreshDemo {
    public static void main(String[] args) throws Exception {
        Path file = Files.createTempFile("mode-", ".properties");
        try {
            Files.writeString(file, "mode=local");
            var cfg = new DefaultSettings(file.toFile());
            cfg.addEnv("COBBLE_DEMO_COLOR", "blue");
            cfg.setSetting("color", "${COBBLE_DEMO_COLOR}");
            Files.writeString(file, "mode=production");
            cfg.refresh();
            System.out.println(cfg.getString("color"));
            System.out.println(cfg.getString("mode"));
            System.out.println(new DefaultSettings(file.toFile()).getString("mode"));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingRefreshDemo
```

## 结果说明 {#result}

```text
blue
local
production
```

第一行说明 `refresh()` 展开了内存里的颜色占位符。第二行仍是最初加载的 `local`。第三行由新实例重新打开文件，才读到 `production`。

## 重新加载文件的时机 {#reload}

文件变更时，先用新实例读取并校验必要字段，成功后再替换应用持有的实例。占位符在解析时会被替换为实际值；需要随变量变化重新计算时，保留原始模板并调用 `evalSetting`。

## 刷新包装视图 {#refresh-view}

通过包装对象刷新内存配置，检查节点和节点数组是否仍然可读。诊断字符串只检查是否有内容，避免输出配置值。

保存为 `src/main/java/RefreshView.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.SettingsWrap;

public class RefreshView {
    public static void main(String[] args) throws Throwable {
        SettingsWrap view = new SettingsWrap(new DefaultSettings());
        Settings s = view;
        s.setSetting("app.port", 8080);
        s.refresh();
        System.out.println(Arrays.asList(
                s.getNode("app").getSubValue("port"), s.getNodeArray("app").length));
        System.out.println(!view.toString().isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=RefreshView
```

```text
[8080, 1]
true
```

## 方法参考 {#api}

### 重新计算和诊断 {#api-refresh}

刷新作用于内存中的配置。外部文件变动时要重新加载源文件，诊断时避免将包含凭据的配置全文写入日志。

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.refresh()` | `—` | `void` |

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.refresh()` | `—` | `void` |
| `SettingsWrap.toString()` | `—` | `String` |

`net.hasor.cobble.setting.BasicSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicSettings.refresh()` | `—` | `void` |

`net.hasor.cobble.setting.AbstractSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractSettings.toString()` | `—` | `String` |

## 延伸阅读 {#related}

- [文件加载](../settings-sources.md)
- [环境变量](../environment/setting-env.md)
- [配置合并](../environment/configuration.md)
