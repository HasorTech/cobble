---
slug: /guides/setting-multiple
sidebar_position: 1
title: "Read all values of a configuration key"
sidebar_label: "Multiple values"
description: "Compare repeated keys with comma-separated text. Read typed arrays with Settings and see how path arrays collect files from separate namespaces."
keywords: ["Cobble", "Java 17", "Configuration files", "Multiple values", "cobble-settings", "DefaultSettings", "addSetting", "getStringArray", "getString", "setSetting", "Converting repeated values", "Date and path lists", "Settings", "getCharArray", "AbstractSettings"]
---

To try several regions in order, append each one with `addSetting` and retrieve them with `getStringArray`. Compare that with storing one comma-separated string.

## Run the example {#example}

Save the code as `src/main/java/SettingMultipleDemo.java`.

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

## Reading the output {#result}

```text
west
[east, west]
1
```

The scalar result is the last entry, `west`. The array contains both `east` and `west`. Replacing them with `"east,west"` produces an array of length `1` because the comma is part of the string.

## Handling comma-separated input {#list-input}

If you control the input, use a YAML list or repeated XML elements. For an existing comma-separated convention, define how the application splits fields and handles empty entries and whitespace.

## Converting repeated values {#typed-lists}

Set the initial value and append another. Read both values as different numeric types, then check ordering with flags and characters.

Save as `src/main/java/TypedLists.java`.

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

## Date and path lists {#deployment-lists}

Dates and enums use repeated values. Path arrays take one value per namespace. Sort the files and their directory portions for display.

Save as `src/main/java/DeploymentLists.java`.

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

## Method reference {#api}

### Converting value lists {#api-arrays}

Array elements use wrapper types. Check both cardinality and individual conversions. Repeated keys and a single comma-containing string represent different inputs.

<details>
<summary>Settings · 16 signatures</summary>

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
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
<summary>AbstractSettings · 18 signatures</summary>

`net.hasor.cobble.setting.AbstractSettings`

| Signature | Parameters | Returns |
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
<summary>SettingsWrap · 16 signatures</summary>

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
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
<summary>BasicSettings · 1 signatures</summary>

`net.hasor.cobble.setting.BasicSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicSettings.getToTypeArray(String, Class<T>, T)` | `name, toType, defaultValue` | `T[]` |

</details>

### Typed lists and paths {#api-list-formats}

A single pattern applies to all dates. An enum class defines the allowed constants. File and directory methods iterate over namespaces and skip blank paths.

<details>
<summary>Settings · 12 signatures</summary>

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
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
<summary>AbstractSettings · 12 signatures</summary>

`net.hasor.cobble.setting.AbstractSettings`

| Signature | Parameters | Returns |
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
<summary>SettingsWrap · 12 signatures</summary>

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [YAML](../formats/yaml.md)
- [XML](../formats/xml-settings.md)
- [Modifying settings](../updates/setting-updates.md)
