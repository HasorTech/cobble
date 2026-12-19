---
slug: /guides/setting-multiple
sidebar_position: 1
title: "多值配置 · 读取同一个键的全部值"
sidebar_label: "多值配置"
description: "比较单值、重复键和逗号文本，使用 Settings 读取数字、枚举和日期数组，并验证路径数组如何从不同命名空间收集文件名。"
keywords: ["Cobble", "Java 17", "配置文件", "多值配置", "cobble-settings", "DefaultSettings", "addSetting", "getStringArray", "getString", "setSetting", "多值的类型转换", "日期和路径列表", "Settings", "getCharArray", "AbstractSettings"]
---

需要按顺序尝试多个地区时，用 `addSetting` 逐项追加，再用 `getStringArray` 一次读取。逗号分隔的单个字符串有不同的结果。

## 运行示例 {#example}

将代码保存为 `src/main/java/SettingMultipleDemo.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;

public class SettingMultipleDemo {
    public static void main(String[] args) throws Exception {
        var cfg = new DefaultSettings();
        cfg.addSetting("region", "east");
        cfg.addSetting("region", "west");
        System.out.println(cfg.getString("region"));
        System.out.println(Arrays.toString(cfg.getStringArray("region")));
        cfg.setSetting("region", "east,west");
        System.out.println(cfg.getStringArray("region").length);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingMultipleDemo
```

## 结果说明 {#result}

```text
west
[east, west]
1
```

单值读取返回最后追加的 `west`。数组保留 `east` 和 `west`。覆盖成 `"east,west"` 后数组长度是 `1`，逗号仍属于字符串内容。

## 逗号分隔的配置怎么办 {#list-input}

由你控制配置格式时，优先用 YAML 列表或重复的 XML 元素。既有配置约定使用逗号时，需要由应用明确分隔符、空项和空白处理规则。

## 多值的类型转换 {#typed-lists}

同一键先赋值再追加，按数组读取时保留两项。用相同的数字比较不同目标类型，再以两个开关和两个字符检查转换顺序。

保存为 `src/main/java/TypedLists.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.AbstractSettings;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.SettingsWrap;

public class TypedLists {
    public static void main(String[] args) throws Throwable {
        AbstractSettings raw = new DefaultSettings();
        Settings s = new SettingsWrap(raw);
        s.setSetting("n", "3");
        s.addSetting("n", "5");
        s.setSetting("flag", "true");
        s.addSetting("flag", "false");
        s.setSetting("tag", "A");
        s.addSetting("tag", "B");
        System.out.println(Arrays.toString(s.getStringArray("n")));
        System.out.println(Arrays.toString(s.getShortArray("n")));
        System.out.println(Arrays.toString(s.getIntegerArray("n")));
        System.out.println(Arrays.toString(s.getLongArray("n")));
        System.out.println(Arrays.toString(s.getFloatArray("n")));
        System.out.println(Arrays.toString(s.getDoubleArray("n")));
        System.out.println(Arrays.toString(s.getBooleanArray("flag")));
        System.out.println(Arrays.toString(s.getCharArray("tag")));
        System.out.println(Arrays.toString(raw.getToTypeArray("n", Integer.class)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TypedLists
```

```text
[3, 5]
[3, 5]
[3, 5]
[3, 5]
[3.0, 5.0]
[3.0, 5.0]
[true, false]
[A, B]
[3, 5]
```

## 日期和路径列表 {#deployment-lists}

日期和枚举按同一键的多值读取。路径数组按命名空间各取一个值，目录取自文件路径。这里排序后展示。

保存为 `src/main/java/DeploymentLists.java`。

```java
import java.util.Arrays;
import java.util.TreeSet;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.SettingsWrap;

public class DeploymentLists {
    public static void main(String[] args) throws Throwable {
        Settings s = new SettingsWrap(new DefaultSettings());
        s.addSetting("day", "2024-01-01");
        s.addSetting("day", "2024-01-02");
        s.addSetting("stage", "TEST");
        s.addSetting("stage", "LIVE");
        s.addSetting("file", "conf/a.xml");
        s.addSetting("file", "backup/b.xml", "west");
        var dates = s.getDateArray("day", "yyyy-MM-dd");
        System.out.println(Arrays.asList(dates.length, dates[0].before(dates[1])));
        System.out.println(Arrays.toString(s.getEnumArray("stage", Stage.class)));
        System.out.println(new TreeSet<>(Arrays.asList(s.getFilePathArray("file"))));
        System.out.println(new TreeSet<>(Arrays.asList(s.getDirectoryPathArray("file"))));
    }

    enum Stage { TEST, LIVE }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=DeploymentLists
```

```text
[2, true]
[TEST, LIVE]
[backup/b.xml, conf/a.xml]
[backup/, conf/]
```

## 方法参考 {#api}

### 多值转换 {#api-arrays}

数组元素使用包装类型。检查元素数量和每个转换结果，尤其要区分重复键和包含逗号的一个字符串。

<details>
<summary>Settings 的 16 个方法签名</summary>

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.getCharArray(String)` | `name` | `Character[]` |
| `Settings.getCharArray(String, Character)` | `name, defaultValue` | `Character[]` |
| `Settings.getStringArray(String)` | `name` | `String[]` |
| `Settings.getStringArray(String, String)` | `name, defaultValue` | `String[]` |
| `Settings.getBooleanArray(String)` | `name` | `Boolean[]` |
| `Settings.getBooleanArray(String, Boolean)` | `name, defaultValue` | `Boolean[]` |
| `Settings.getShortArray(String)` | `name` | `Short[]` |
| `Settings.getShortArray(String, Short)` | `name, defaultValue` | `Short[]` |
| `Settings.getIntegerArray(String)` | `name` | `Integer[]` |
| `Settings.getIntegerArray(String, Integer)` | `name, defaultValue` | `Integer[]` |
| `Settings.getLongArray(String)` | `name` | `Long[]` |
| `Settings.getLongArray(String, Long)` | `name, defaultValue` | `Long[]` |
| `Settings.getFloatArray(String)` | `name` | `Float[]` |
| `Settings.getFloatArray(String, Float)` | `name, defaultValue` | `Float[]` |
| `Settings.getDoubleArray(String)` | `name` | `Double[]` |
| `Settings.getDoubleArray(String, Double)` | `name, defaultValue` | `Double[]` |

</details>

<details>
<summary>AbstractSettings 的 18 个方法签名</summary>

`net.hasor.cobble.setting.AbstractSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractSettings.getToTypeArray(String, Class<T>, T)` | `name, toType, defaultValue` | `T[]` |
| `AbstractSettings.getToTypeArray(String, Class<T>)` | `name, toType` | `T[]` |
| `AbstractSettings.getCharArray(String)` | `name` | `Character[]` |
| `AbstractSettings.getCharArray(String, Character)` | `name, defaultValue` | `Character[]` |
| `AbstractSettings.getStringArray(String)` | `name` | `String[]` |
| `AbstractSettings.getStringArray(String, String)` | `name, defaultValue` | `String[]` |
| `AbstractSettings.getBooleanArray(String)` | `name` | `Boolean[]` |
| `AbstractSettings.getBooleanArray(String, Boolean)` | `name, defaultValue` | `Boolean[]` |
| `AbstractSettings.getShortArray(String)` | `name` | `Short[]` |
| `AbstractSettings.getShortArray(String, Short)` | `name, defaultValue` | `Short[]` |
| `AbstractSettings.getIntegerArray(String)` | `name` | `Integer[]` |
| `AbstractSettings.getIntegerArray(String, Integer)` | `name, defaultValue` | `Integer[]` |
| `AbstractSettings.getLongArray(String)` | `name` | `Long[]` |
| `AbstractSettings.getLongArray(String, Long)` | `name, defaultValue` | `Long[]` |
| `AbstractSettings.getFloatArray(String)` | `name` | `Float[]` |
| `AbstractSettings.getFloatArray(String, Float)` | `name, defaultValue` | `Float[]` |
| `AbstractSettings.getDoubleArray(String)` | `name` | `Double[]` |
| `AbstractSettings.getDoubleArray(String, Double)` | `name, defaultValue` | `Double[]` |

</details>

<details>
<summary>SettingsWrap 的 16 个方法签名</summary>

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.getCharArray(String)` | `name` | `Character[]` |
| `SettingsWrap.getCharArray(String, Character)` | `name, defaultValue` | `Character[]` |
| `SettingsWrap.getStringArray(String)` | `name` | `String[]` |
| `SettingsWrap.getStringArray(String, String)` | `name, defaultValue` | `String[]` |
| `SettingsWrap.getBooleanArray(String)` | `name` | `Boolean[]` |
| `SettingsWrap.getBooleanArray(String, Boolean)` | `name, defaultValue` | `Boolean[]` |
| `SettingsWrap.getShortArray(String)` | `name` | `Short[]` |
| `SettingsWrap.getShortArray(String, Short)` | `name, defaultValue` | `Short[]` |
| `SettingsWrap.getIntegerArray(String)` | `name` | `Integer[]` |
| `SettingsWrap.getIntegerArray(String, Integer)` | `name, defaultValue` | `Integer[]` |
| `SettingsWrap.getLongArray(String)` | `name` | `Long[]` |
| `SettingsWrap.getLongArray(String, Long)` | `name, defaultValue` | `Long[]` |
| `SettingsWrap.getFloatArray(String)` | `name` | `Float[]` |
| `SettingsWrap.getFloatArray(String, Float)` | `name, defaultValue` | `Float[]` |
| `SettingsWrap.getDoubleArray(String)` | `name` | `Double[]` |
| `SettingsWrap.getDoubleArray(String, Double)` | `name, defaultValue` | `Double[]` |

</details>

<details>
<summary>BasicSettings 的 1 个方法签名</summary>

`net.hasor.cobble.setting.BasicSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicSettings.getToTypeArray(String, Class<T>, T)` | `name, toType, defaultValue` | `T[]` |

</details>

### 结构化列表取值 {#api-list-formats}

日期格式会应用到每个元素。枚举由目标类限定候选值。文件和目录方法遍历配置空间，跳过空路径。

<details>
<summary>Settings 的 12 个方法签名</summary>

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.getDateArray(String)` | `name` | `Date[]` |
| `Settings.getDateArray(String, Date)` | `name, defaultValue` | `Date[]` |
| `Settings.getDateArray(String, long)` | `name, defaultValue` | `Date[]` |
| `Settings.getDateArray(String, String)` | `name, format` | `Date[]` |
| `Settings.getDateArray(String, String, Date)` | `name, format, defaultValue` | `Date[]` |
| `Settings.getDateArray(String, String, long)` | `name, format, defaultValue` | `Date[]` |
| `Settings.getEnumArray(String, Class<T>)` | `name, enmType` | `T[]` |
| `Settings.getEnumArray(String, Class<T>, T)` | `name, enmType, defaultValue` | `T[]` |
| `Settings.getFilePathArray(String)` | `name` | `String[]` |
| `Settings.getFilePathArray(String, String)` | `name, defaultValue` | `String[]` |
| `Settings.getDirectoryPathArray(String)` | `name` | `String[]` |
| `Settings.getDirectoryPathArray(String, String)` | `name, defaultValue` | `String[]` |

</details>

<details>
<summary>AbstractSettings 的 12 个方法签名</summary>

`net.hasor.cobble.setting.AbstractSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractSettings.getDateArray(String)` | `name` | `Date[]` |
| `AbstractSettings.getDateArray(String, Date)` | `name, defaultValue` | `Date[]` |
| `AbstractSettings.getDateArray(String, long)` | `name, defaultValue` | `Date[]` |
| `AbstractSettings.getDateArray(String, String)` | `name, format` | `Date[]` |
| `AbstractSettings.getDateArray(String, String, long)` | `name, format, defaultValue` | `Date[]` |
| `AbstractSettings.getDateArray(String, String, Date)` | `name, format, defaultValue` | `Date[]` |
| `AbstractSettings.getEnumArray(String, Class<T>)` | `name, enmType` | `T[]` |
| `AbstractSettings.getEnumArray(String, Class<T>, T)` | `name, enmType, defaultValue` | `T[]` |
| `AbstractSettings.getFilePathArray(String)` | `name` | `String[]` |
| `AbstractSettings.getFilePathArray(String, String)` | `name, defaultValue` | `String[]` |
| `AbstractSettings.getDirectoryPathArray(String)` | `name` | `String[]` |
| `AbstractSettings.getDirectoryPathArray(String, String)` | `name, defaultValue` | `String[]` |

</details>

<details>
<summary>SettingsWrap 的 12 个方法签名</summary>

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.getDateArray(String)` | `name` | `Date[]` |
| `SettingsWrap.getDateArray(String, Date)` | `name, defaultValue` | `Date[]` |
| `SettingsWrap.getDateArray(String, long)` | `name, defaultValue` | `Date[]` |
| `SettingsWrap.getDateArray(String, String)` | `name, format` | `Date[]` |
| `SettingsWrap.getDateArray(String, String, Date)` | `name, format, defaultValue` | `Date[]` |
| `SettingsWrap.getDateArray(String, String, long)` | `name, format, defaultValue` | `Date[]` |
| `SettingsWrap.getEnumArray(String, Class<T>)` | `name, enmType` | `T[]` |
| `SettingsWrap.getEnumArray(String, Class<T>, T)` | `name, enmType, defaultValue` | `T[]` |
| `SettingsWrap.getFilePathArray(String)` | `name` | `String[]` |
| `SettingsWrap.getFilePathArray(String, String)` | `name, defaultValue` | `String[]` |
| `SettingsWrap.getDirectoryPathArray(String)` | `name` | `String[]` |
| `SettingsWrap.getDirectoryPathArray(String, String)` | `name, defaultValue` | `String[]` |

</details>

## 延伸阅读 {#related}

- [YAML](../formats/yaml.md)
- [XML](../formats/xml-settings.md)
- [配置修改](../updates/setting-updates.md)
