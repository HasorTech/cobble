---
slug: /guides/setting-updates
sidebar_position: 1
title: "Append, replace and remove settings in memory"
sidebar_label: "Modifying settings"
description: "Modify settings, merge or replace TreeNode children and clear individual paths. Update a value by index with DataNode and UpdateValue."
keywords: ["Cobble", "Java 17", "Configuration files", "Modifying settings", "cobble-settings", "DefaultSettings", "addSetting", "setSetting", "removeSetting", "getStringArray", "Append, replace and clear", "Updating a value by index", "Settings", "SettingsWrap", "BasicSettings"]
---

Start with a reader role, append a writer role, then replace both with an administrator role. Remove the key to restore the fallback role.

## Run the example {#example}

Save the code as `src/main/java/SettingUpdatesDemo.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;

public class SettingUpdatesDemo {
    public static void main(String[] args) throws Exception {
        var cfg = new DefaultSettings();
        cfg.setSetting("role", "reader");
        cfg.addSetting("role", "writer");
        System.out.println(Arrays.toString(cfg.getStringArray("role")));
        cfg.setSetting("role", "admin");
        System.out.println(Arrays.toString(cfg.getStringArray("role")));
        cfg.removeSetting("role");
        System.out.println(cfg.getString("role", "guest"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingUpdatesDemo
```

## Reading the output {#result}

```text
[reader, writer]
[admin]
guest
```

`addSetting` preserves the first role and appends another. `setSetting` replaces both entries with `admin`. After removal, `guest` comes from the lookup argument.

## Do updates persist? {#persistence}

These methods change the in-memory tree. To persist a change across restarts, update the underlying configuration source. When namespaces are in use, note that `removeSetting(key)` visits all namespaces.

## Append, replace and clear {#tree-changes}

addNode appends children. setNode clears the existing children first. Clear a value, a group of children or a nested path independently.

Save as `src/main/java/TreeChanges.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.setting.SettingNode;
import net.hasor.cobble.setting.data.TreeNode;

public class TreeChanges {
    public static void main(String[] args) throws Throwable {
        SettingNode root = new TreeNode("root");
        var app = root.addSubNode(new TreeNode("app"));
        app.newNode("port").setValue("80");
        var patch = new TreeNode("patch");
        patch.newNode("host").setValue("local");
        root.addNode("app", patch);
        System.out.println(app.getSubNodes().length);
        root.setNode("app", patch);
        System.out.println(app.getSubNodes().length);
        root.setValue("app.name", "api");
        root.addValue("app.name", "web");
        System.out.println(Arrays.toString(root.findValues("app.name")));
        root.findNode("app.name").clearValue();
        root.findClear("app.name");
        root.clearSub("app");
        System.out.println(root.findNode("app") == null);
        root.clearSub();
        root.clear();
        System.out.println(root.isEmpty());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TreeChanges
```

```text
2
1
[api, web]
true
true
```

The merge keeps port and host under app. Replacement leaves only host.

## Updating a value by index {#update-slots}

Read a replacement from the settings context in a callback. Apply it to a standalone data node and then to nonempty values in a tree.

Save as `src/main/java/UpdateSlots.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.SettingNode;
import net.hasor.cobble.setting.Settings;
import net.hasor.cobble.setting.data.DataNode;
import net.hasor.cobble.setting.data.TreeNode;
import net.hasor.cobble.setting.data.UpdateValue;

public class UpdateSlots {
    public static void main(String[] args) throws Throwable {
        Settings cfg = new DefaultSettings();
        cfg.setSetting("current", "blue");
        var tree = new TreeNode("root");
        var data = new DataNode(tree);
        data.setValue("red");
        data.addValue("green");
        UpdateValue replace = (slot, ctx) -> {
            if (!slot.isEmpty()) slot.replace(0, ctx.getString("current"));
        };
        data.update(replace, cfg);
        System.out.println(Arrays.asList(
                data.toString(), data.getValue(), Arrays.toString(data.getValues())));
        data.clear();
        System.out.println(data.isEmpty());
        SettingNode root = tree;
        root.setValue("color", "red");
        root.update(replace, cfg);
        System.out.println(root.findValue("color"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=UpdateSlots
```

```text
[[blue,green], green, [blue, green]]
true
blue
```

## Method reference {#api}

### Writing by key {#api-key-edits}

setSetting replaces existing values and addSetting extends the list. Target the same namespace when removing a setting.

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Settings.setSetting(String, Object)` | `key, value` | `void` |
| `Settings.setSetting(String, Object, String)` | `key, value, namespace` | `void` |
| `Settings.removeSetting(String)` | `s` | `void` |
| `Settings.removeSetting(String, String)` | `key, namespace` | `void` |
| `Settings.addSetting(String, Object)` | `key, value` | `void` |
| `Settings.addSetting(String, Object, String)` | `key, var, namespace` | `void` |

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingsWrap.setSetting(String, Object)` | `key, value` | `void` |
| `SettingsWrap.setSetting(String, Object, String)` | `key, value, namespace` | `void` |
| `SettingsWrap.addSetting(String, Object, String)` | `key, value, namespace` | `void` |
| `SettingsWrap.removeSetting(String)` | `key` | `void` |
| `SettingsWrap.removeSetting(String, String)` | `key, namespace` | `void` |
| `SettingsWrap.addSetting(String, Object)` | `key, var` | `void` |

`net.hasor.cobble.setting.BasicSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BasicSettings.removeSetting(String)` | `key` | `void` |
| `BasicSettings.removeSetting(String, String)` | `key, namespace` | `void` |
| `BasicSettings.setSetting(String, Object, String)` | `key, value, namespace` | `void` |
| `BasicSettings.addSetting(String, Object, String)` | `key, value, namespace` | `void` |

### Creating and merging nodes {#api-create-nodes}

findOrNew reuses an existing path. Use newLast for repeated leaves. setNode clears children before merging and addNode appends content.

`net.hasor.cobble.setting.SettingNode`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingNode.newNode(String)` | `elementName` | `SettingNode` |
| `SettingNode.newLast(String)` | `configKey` | `SettingNode` |
| `SettingNode.addSubNode(SettingNode)` | `target` | `SettingNode` |
| `SettingNode.addSubNode(String, SettingNode)` | `elementName, target` | `SettingNode` |
| `SettingNode.setNode(String, SettingNode)` | `configKey, target` | `void` |
| `SettingNode.addNode(String, SettingNode)` | `configKey, target` | `void` |
| `SettingNode.findOrNew(String)` | `configKey` | `SettingNode` |

<details>
<summary>TreeNode · 10 signatures</summary>

`net.hasor.cobble.setting.data.TreeNode`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TreeNode.newNode(String)` | `elementName` | `TreeNode` |
| `TreeNode.newNode(String, boolean)` | `elementName, setDefault` | `TreeNode` |
| `TreeNode.newLast(String)` | `configKey` | `TreeNode` |
| `TreeNode.addSubNode(SettingNode)` | `treeNode` | `SettingNode` |
| `TreeNode.addSubNode(SettingNode, boolean)` | `target, setDefault` | `SettingNode` |
| `TreeNode.addSubNode(String, SettingNode)` | `elementName, target` | `SettingNode` |
| `TreeNode.addSubNode(String, SettingNode, boolean)` | `elementName, target, setDefault` | `SettingNode` |
| `TreeNode.setNode(String, SettingNode)` | `configKey, target` | `void` |
| `TreeNode.addNode(String, SettingNode)` | `configKey, target` | `void` |
| `TreeNode.findOrNew(String)` | `configKey` | `TreeNode` |

</details>

### Values and selective clearing {#api-clear-nodes}

Distinguish current values, direct children and nested paths before clearing. Put bulk replacement logic in an update callback.

<details>
<summary>SettingNode · 10 signatures</summary>

`net.hasor.cobble.setting.SettingNode`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingNode.setValue(String)` | `value` | `void` |
| `SettingNode.addValue(String)` | `value` | `void` |
| `SettingNode.clearValue()` | `—` | `void` |
| `SettingNode.clearSub()` | `—` | `void` |
| `SettingNode.clearSub(String)` | `elementName` | `void` |
| `SettingNode.setValue(String, String)` | `configKey, value` | `void` |
| `SettingNode.addValue(String, String)` | `configKey, value` | `void` |
| `SettingNode.clear()` | `—` | `void` |
| `SettingNode.findClear(String)` | `configKey` | `void` |
| `SettingNode.update(UpdateValue, Settings)` | `updateValue, context` | `void` |

</details>

<details>
<summary>TreeNode · 10 signatures</summary>

`net.hasor.cobble.setting.data.TreeNode`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TreeNode.setValue(String)` | `value` | `void` |
| `TreeNode.addValue(String)` | `value` | `void` |
| `TreeNode.setValue(String, String)` | `configKey, value` | `void` |
| `TreeNode.addValue(String, String)` | `configKey, value` | `void` |
| `TreeNode.clear()` | `—` | `void` |
| `TreeNode.clearValue()` | `—` | `void` |
| `TreeNode.clearSub()` | `—` | `void` |
| `TreeNode.clearSub(String)` | `elementName` | `void` |
| `TreeNode.findClear(String)` | `configKey` | `void` |
| `TreeNode.update(UpdateValue, Settings)` | `updateValue, context` | `void` |

</details>

### Value slots {#api-slots}

DataNode stores the values of one node. replace uses a zero-based index. The callback can obtain replacements from the Settings context.

<details>
<summary>DataNode · 9 signatures</summary>

`net.hasor.cobble.setting.data.DataNode`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `DataNode.getValue()` | `—` | `String` |
| `DataNode.getValues()` | `—` | `String[]` |
| `DataNode.setValue(String...)` | `values` | `void` |
| `DataNode.addValue(String...)` | `values` | `void` |
| `DataNode.clear()` | `—` | `void` |
| `DataNode.update(UpdateValue, Settings)` | `updateValue, context` | `void` |
| `DataNode.replace(int, String)` | `index, newVar` | `void` |
| `DataNode.toString()` | `—` | `String` |
| `DataNode.isEmpty()` | `—` | `boolean` |

</details>

`net.hasor.cobble.setting.data.UpdateValue`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `UpdateValue.update(DataNode, Settings)` | `dataNode, context` | `void` |

## Related guides {#related}

- [Namespaces](../structure/setting-namespace.md)
- [Refreshing settings](setting-refresh.md)
