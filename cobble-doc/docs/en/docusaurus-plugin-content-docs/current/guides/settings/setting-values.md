---
slug: /guides/setting-values
sidebar_position: 3
title: "Read typed settings and defaults with getInteger"
sidebar_label: "Reading values"
description: "Read scalar values, dates, enums and paths with Settings and SettingsWrap. Compare fallbacks, date patterns and explicit type conversion."
keywords: ["Cobble", "Java 17", "Configuration files", "Reading values", "cobble-settings", "DefaultSettings", "Settings", "getInteger", "setSetting", "Scalar types and defaults", "Dates, enums and paths", "getChar", "AbstractSettings", "SettingsWrap"]
---

A fallback passed to `getInteger` covers only some inputs. Test the same fallback of `10` with a number, an absent key, zero, an empty string and invalid text.

## Run the example {#example}

Save the code as `src/main/java/SettingValuesDemo.java`.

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

## Reading the output {#result}

```text
20
10
0
0
0
```

Only the missing key on line two returns `10`. Line three is an explicit zero. The empty string and `oops` on the last two lines both convert to `0` in this example.

## Distinguishing invalid input from zero {#validation}

When zero is meaningful, read the raw text with `getString`. Check for a missing or blank value before using `Integer.parseInt` and validating the range. The converted integer alone cannot distinguish the last three cases.

## Scalar types and defaults {#typed-options}

Wrap in-memory settings with SettingsWrap. Convert strings to characters, flags and numbers of different widths. Supply a fallback for a missing key.

Save as `src/main/java/TypedOptions.java`.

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

## Dates, enums and paths {#config-formats}

Provide a pattern for a date and a class for an enum. Compare file and directory handling, raw object access and typed conversion with a fallback.

Save as `src/main/java/ConfigFormats.java`.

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

The trailing slash keeps logs in the directory portion.

## Method reference {#api}

### Scalar accessors {#api-scalar}

Use a single argument to read the current value. Keep the boxed result when absence must be distinguished from zero. Use the fallback overload when they can be treated alike.

<details>
<summary>Settings · 16 signatures</summary>

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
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
<summary>AbstractSettings · 16 signatures</summary>

`net.hasor.cobble.setting.AbstractSettings`

| Signature | Parameters | Returns |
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
<summary>SettingsWrap · 16 signatures</summary>

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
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

### Explicit target types {#api-typed}

Use getToType with a target class or getObject for an object result. BasicSettings supplies the lookup behind the shorthand methods on AbstractSettings.

`net.hasor.cobble.setting.AbstractSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractSettings.getToType(String, Class<T>, T)` | `name, toType, defaultValue` | `T` |
| `AbstractSettings.getToType(String, Class<T>)` | `name, toType` | `T` |
| `AbstractSettings.getObject(String)` | `name` | `Object` |
| `AbstractSettings.getObject(String, Object)` | `name, defaultValue` | `Object` |

`net.hasor.cobble.setting.BasicSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicSettings.getToType(String, Class<T>, T)` | `name, toType, defaultValue` | `T` |

### Date, enum and path accessors {#api-formats}

Pass a date pattern or supply format under the same key. Timestamp fallbacks use milliseconds. Directory accessors extract the directory portion, so keep the trailing separator on a directory input.

<details>
<summary>Settings · 12 signatures</summary>

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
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
<summary>AbstractSettings · 12 signatures</summary>

`net.hasor.cobble.setting.AbstractSettings`

| Signature | Parameters | Returns |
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
<summary>SettingsWrap · 12 signatures</summary>

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- For nested objects or lists, start with [YAML](formats/yaml.md) → [Multiple values](structure/setting-multiple.md) → [Configuration nodes](structure/setting-nodes.md).
- For deployments across environments, see [Environment variables](environment/setting-env.md) → [Merging settings](environment/configuration.md).
- For changes at runtime, see [Modifying settings](updates/setting-updates.md) → [Refreshing settings](updates/setting-refresh.md).
- For in-memory data or service responses, choose the matching input type from [Text loading](settings-sources.md#text-loading) or [Stream loading](settings-sources.md#stream-loading).
