---
slug: /guides/setting-values
sidebar_position: 3
title: "配置取值 · 类型转换和默认值"
sidebar_label: "配置取值"
description: "用 Settings 和 SettingsWrap 读取字符、开关、数值、日期、枚举和路径，比较缺省值、指定日期格式和显式类型转换的结果。"
keywords: ["Cobble", "Java 17", "配置文件", "配置取值", "cobble-settings", "DefaultSettings", "Settings", "getInteger", "setSetting", "基础类型和缺省值", "日期、枚举和路径", "getChar", "AbstractSettings", "SettingsWrap"]
---

给 `getInteger` 提供默认值，只能处理一部分输入。下面用相同的默认值 `10`，依次测试正常数字、缺失键、零、空字符串和非数字文本。

## 运行示例 {#example}

将代码保存为 `src/main/java/SettingValuesDemo.java`。

```java
import net.hasor.cobble.setting.DefaultSettings;

public class SettingValuesDemo {
    public static void main(String[] args) throws Exception {
        var cfg = new DefaultSettings();
        cfg.setSetting("limit", "20");
        System.out.println(cfg.getInteger("limit", 10));
        System.out.println(cfg.getInteger("missing", 10));
        cfg.setSetting("limit", "0");
        System.out.println(cfg.getInteger("limit", 10));
        cfg.setSetting("limit", "");
        System.out.println(cfg.getInteger("limit", 10));
        cfg.setSetting("limit", "oops");
        System.out.println(cfg.getInteger("limit", 10));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingValuesDemo
```

## 结果说明 {#result}

```text
20
10
0
0
0
```

第二行对应缺失键，返回 `10`。第三行是显式的零。后两行分别来自空字符串和 `oops`，本例中两者转为 `0`，没有触发缺省值。

## 怎样识别错误的输入 {#validation}

如果零有业务含义，先用 `getString` 保留原文，分别判断缺失和空白，再用 `Integer.parseInt` 检查数字格式，最后校验范围。仅看转换后的整数无法区分后三种输入。

## 基础类型和缺省值 {#typed-options}

用 SettingsWrap 包装内存配置。字符串按目标类型转换，缺少键时使用调用方给定的默认值。对照字符、开关和不同宽度的数值。

保存为 `src/main/java/TypedOptions.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.SettingsWrap;

public class TypedOptions {
    public static void main(String[] args) throws Throwable {
        Settings s = new SettingsWrap(new DefaultSettings());
        s.setSetting("count", "12");
        s.setSetting("flag", "true");
        s.setSetting("zone", "A");
        System.out.println(Arrays.asList(
                s.getString("zone"), s.getChar("zone"), s.getBoolean("flag")));
        System.out.println(Arrays.asList(
                s.getShort("count"), s.getInteger("count"), s.getLong("count")));
        System.out.println(Arrays.asList(
                s.getFloat("count"), s.getDouble("count"), s.getInteger("missing", 80)));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TypedOptions
```

```text
[A, A, true]
[12, 12, 12]
[12.0, 12.0, 80]
```

## 日期、枚举和路径 {#config-formats}

日期指定解析格式，枚举传入目标类型。路径按文件和目录分别处理。对比直接取对象、显式转换和缺省值。

保存为 `src/main/java/ConfigFormats.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.AbstractSettings;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.SettingsWrap;

public class ConfigFormats {
    public static void main(String[] args) throws Throwable {
        AbstractSettings raw = new DefaultSettings();
        Settings s = new SettingsWrap(raw);
        s.setSetting("day", "2024-02-29");
        s.setSetting("level", "INFO");
        s.setSetting("file", "logs/app.txt");
        s.setSetting("dir", "logs/");
        System.out.println(Arrays.asList(
                s.getDate("day", "yyyy-MM-dd") != null, s.getEnum("level", Level.class)));
        System.out.println(Arrays.asList(
                s.getDate("missing", 0L).getTime(), s.getEnum("missing", Level.class, Level.WARN)));
        System.out.println(Arrays.asList(
                s.getFilePath("file").endsWith("app.txt"), s.getDirectoryPath("dir").contains("logs")));
        System.out.println(Arrays.asList(
                raw.getObject("level"), raw.getToType("missing", Integer.class, 7)));
    }

    enum Level { INFO, WARN }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ConfigFormats
```

```text
[true, INFO]
[0, WARN]
[true, true]
[INFO, 7]
```

目录名末尾的斜线使 logs 本身成为目录部分。

## 方法参考 {#api}

### 基础类型取值 {#api-scalar}

单参数形式读取当前值。需要区分未配置和有效的零值时，先用包装类型接收结果，再决定是否使用带默认值的重载。

<details>
<summary>Settings 的 16 个方法签名</summary>

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.getChar(String)` | `name` | `Character` |
| `Settings.getChar(String, Character)` | `name, defaultValue` | `Character` |
| `Settings.getString(String)` | `name` | `String` |
| `Settings.getString(String, String)` | `name, defaultValue` | `String` |
| `Settings.getBoolean(String)` | `name` | `Boolean` |
| `Settings.getBoolean(String, Boolean)` | `name, defaultValue` | `Boolean` |
| `Settings.getShort(String)` | `name` | `Short` |
| `Settings.getShort(String, Short)` | `name, defaultValue` | `Short` |
| `Settings.getInteger(String)` | `name` | `Integer` |
| `Settings.getInteger(String, Integer)` | `name, defaultValue` | `Integer` |
| `Settings.getLong(String)` | `name` | `Long` |
| `Settings.getLong(String, Long)` | `name, defaultValue` | `Long` |
| `Settings.getFloat(String)` | `name` | `Float` |
| `Settings.getFloat(String, Float)` | `name, defaultValue` | `Float` |
| `Settings.getDouble(String)` | `name` | `Double` |
| `Settings.getDouble(String, Double)` | `name, defaultValue` | `Double` |

</details>

<details>
<summary>AbstractSettings 的 16 个方法签名</summary>

`net.hasor.cobble.setting.AbstractSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractSettings.getChar(String)` | `name` | `Character` |
| `AbstractSettings.getChar(String, Character)` | `name, defaultValue` | `Character` |
| `AbstractSettings.getString(String)` | `name` | `String` |
| `AbstractSettings.getString(String, String)` | `name, defaultValue` | `String` |
| `AbstractSettings.getBoolean(String)` | `name` | `Boolean` |
| `AbstractSettings.getBoolean(String, Boolean)` | `name, defaultValue` | `Boolean` |
| `AbstractSettings.getShort(String)` | `name` | `Short` |
| `AbstractSettings.getShort(String, Short)` | `name, defaultValue` | `Short` |
| `AbstractSettings.getInteger(String)` | `name` | `Integer` |
| `AbstractSettings.getInteger(String, Integer)` | `name, defaultValue` | `Integer` |
| `AbstractSettings.getLong(String)` | `name` | `Long` |
| `AbstractSettings.getLong(String, Long)` | `name, defaultValue` | `Long` |
| `AbstractSettings.getFloat(String)` | `name` | `Float` |
| `AbstractSettings.getFloat(String, Float)` | `name, defaultValue` | `Float` |
| `AbstractSettings.getDouble(String)` | `name` | `Double` |
| `AbstractSettings.getDouble(String, Double)` | `name, defaultValue` | `Double` |

</details>

<details>
<summary>SettingsWrap 的 16 个方法签名</summary>

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.getChar(String)` | `name` | `Character` |
| `SettingsWrap.getChar(String, Character)` | `name, defaultValue` | `Character` |
| `SettingsWrap.getString(String)` | `name` | `String` |
| `SettingsWrap.getString(String, String)` | `name, defaultValue` | `String` |
| `SettingsWrap.getBoolean(String)` | `name` | `Boolean` |
| `SettingsWrap.getBoolean(String, Boolean)` | `name, defaultValue` | `Boolean` |
| `SettingsWrap.getShort(String)` | `name` | `Short` |
| `SettingsWrap.getShort(String, Short)` | `name, defaultValue` | `Short` |
| `SettingsWrap.getInteger(String)` | `name` | `Integer` |
| `SettingsWrap.getInteger(String, Integer)` | `name, defaultValue` | `Integer` |
| `SettingsWrap.getLong(String)` | `name` | `Long` |
| `SettingsWrap.getLong(String, Long)` | `name, defaultValue` | `Long` |
| `SettingsWrap.getFloat(String)` | `name` | `Float` |
| `SettingsWrap.getFloat(String, Float)` | `name, defaultValue` | `Float` |
| `SettingsWrap.getDouble(String)` | `name` | `Double` |
| `SettingsWrap.getDouble(String, Double)` | `name, defaultValue` | `Double` |

</details>

### 指定转换类型 {#api-typed}

已知目标类时用 getToType。需要保留对象形式时使用 getObject。BasicSettings 实现实际查找，AbstractSettings 提供简写入口。

`net.hasor.cobble.setting.AbstractSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractSettings.getToType(String, Class<T>, T)` | `name, toType, defaultValue` | `T` |
| `AbstractSettings.getToType(String, Class<T>)` | `name, toType` | `T` |
| `AbstractSettings.getObject(String)` | `name` | `Object` |
| `AbstractSettings.getObject(String, Object)` | `name, defaultValue` | `Object` |

`net.hasor.cobble.setting.BasicSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicSettings.getToType(String, Class<T>, T)` | `name, toType, defaultValue` | `T` |

### 日期、枚举和路径取值 {#api-formats}

日期格式可显式给出或由同名键下的 format 提供。时间戳默认值以毫秒计。目录方法提取路径中的目录部分，目录输入保留末尾分隔符。

<details>
<summary>Settings 的 12 个方法签名</summary>

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.getDate(String)` | `name` | `Date` |
| `Settings.getDate(String, Date)` | `name, defaultValue` | `Date` |
| `Settings.getDate(String, long)` | `name, defaultValue` | `Date` |
| `Settings.getDate(String, String)` | `name, format` | `Date` |
| `Settings.getDate(String, String, Date)` | `name, format, defaultValue` | `Date` |
| `Settings.getDate(String, String, long)` | `name, format, defaultValue` | `Date` |
| `Settings.getEnum(String, Class<T>)` | `name, enmType` | `T` |
| `Settings.getEnum(String, Class<T>, T)` | `name, enmType, defaultValue` | `T` |
| `Settings.getFilePath(String)` | `name` | `String` |
| `Settings.getFilePath(String, String)` | `name, defaultValue` | `String` |
| `Settings.getDirectoryPath(String)` | `name` | `String` |
| `Settings.getDirectoryPath(String, String)` | `name, defaultValue` | `String` |

</details>

<details>
<summary>AbstractSettings 的 12 个方法签名</summary>

`net.hasor.cobble.setting.AbstractSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractSettings.getDate(String)` | `name` | `Date` |
| `AbstractSettings.getDate(String, Date)` | `name, defaultValue` | `Date` |
| `AbstractSettings.getDate(String, long)` | `name, defaultValue` | `Date` |
| `AbstractSettings.getDate(String, String)` | `name, format` | `Date` |
| `AbstractSettings.getDate(String, String, long)` | `name, format, defaultValue` | `Date` |
| `AbstractSettings.getDate(String, String, Date)` | `name, format, defaultValue` | `Date` |
| `AbstractSettings.getEnum(String, Class<T>)` | `name, enmType` | `T` |
| `AbstractSettings.getEnum(String, Class<T>, T)` | `name, enmType, defaultValue` | `T` |
| `AbstractSettings.getFilePath(String)` | `name` | `String` |
| `AbstractSettings.getFilePath(String, String)` | `name, defaultValue` | `String` |
| `AbstractSettings.getDirectoryPath(String)` | `name` | `String` |
| `AbstractSettings.getDirectoryPath(String, String)` | `name, defaultValue` | `String` |

</details>

<details>
<summary>SettingsWrap 的 12 个方法签名</summary>

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.getDate(String)` | `name` | `Date` |
| `SettingsWrap.getDate(String, Date)` | `name, defaultValue` | `Date` |
| `SettingsWrap.getDate(String, long)` | `name, defaultValue` | `Date` |
| `SettingsWrap.getDate(String, String)` | `name, format` | `Date` |
| `SettingsWrap.getDate(String, String, Date)` | `name, format, defaultValue` | `Date` |
| `SettingsWrap.getDate(String, String, long)` | `name, format, defaultValue` | `Date` |
| `SettingsWrap.getEnum(String, Class<T>)` | `name, enmType` | `T` |
| `SettingsWrap.getEnum(String, Class<T>, T)` | `name, enmType, defaultValue` | `T` |
| `SettingsWrap.getFilePath(String)` | `name` | `String` |
| `SettingsWrap.getFilePath(String, String)` | `name, defaultValue` | `String` |
| `SettingsWrap.getDirectoryPath(String)` | `name` | `String` |
| `SettingsWrap.getDirectoryPath(String, String)` | `name, defaultValue` | `String` |

</details>

## 延伸阅读 {#related}

- 需要读取嵌套对象或列表时，先看[YAML](formats/yaml.md) → [多值配置](structure/setting-multiple.md) → [配置节点](structure/setting-nodes.md)。
- 同一应用部署到多个环境时，先看[环境变量](environment/setting-env.md) → [配置合并](environment/configuration.md)。
- 需要在运行时更改配置时，先看[配置修改](updates/setting-updates.md) → [配置刷新](updates/setting-refresh.md)。
- 配置来自内存或上游服务时，按输入类型选择[文本加载](settings-sources.md#text-loading)或[输入流加载](settings-sources.md#stream-loading)。
