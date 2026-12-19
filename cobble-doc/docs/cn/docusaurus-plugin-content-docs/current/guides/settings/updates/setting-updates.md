---
slug: /guides/setting-updates
sidebar_position: 1
title: "修改内存配置 · 追加、覆盖和删除"
sidebar_label: "配置修改"
description: "用 Settings 修改、追加和移除配置，比较 TreeNode 合并和替换子节点的效果，使用 DataNode 和 UpdateValue 按下标更新值。"
keywords: ["Cobble", "Java 17", "配置文件", "配置修改", "cobble-settings", "DefaultSettings", "addSetting", "setSetting", "removeSetting", "getStringArray", "追加、替换和清理", "按索引更新值", "Settings", "SettingsWrap", "BasicSettings"]
---

角色配置从单个读权限开始，追加写权限，再替换为管理员权限。最后删除整个配置项，验证后续读取使用缺省角色。

## 运行示例 {#example}

将代码保存为 `src/main/java/SettingUpdatesDemo.java`。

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

## 结果说明 {#result}

```text
[reader, writer]
[admin]
guest
```

`addSetting` 保留原值并追加一项。`setSetting` 把已有两项替换为单个 `admin`。删除 `role` 后，`guest` 来自这次查询的默认参数。

## 修改会保存到文件吗 {#persistence}

这些操作改变当前实例中的配置树，不会写回最初的配置文件。需要跨重启保存时，由应用更新配置来源。使用多个命名空间时，删除前要明确范围，`removeSetting(key)` 会遍历所有命名空间。

## 追加、替换和清理 {#tree-changes}

addNode 追加子节点，setNode 先清空已有子节点。清除值、清除子节点和按路径删除作用在不同范围。

保存为 `src/main/java/TreeChanges.java`。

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

合并后 app 下有 port 和 host。替换后只剩 host。

## 按索引更新值 {#update-slots}

用回调从配置上下文读取替换值。先更新独立的数据节点，再对树中的非空值执行相同操作。

保存为 `src/main/java/UpdateSlots.java`。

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

## 方法参考 {#api}

### 按键写入 {#api-key-edits}

setSetting 覆盖旧值，addSetting 扩展值列表。删除时选择与写入时一致的命名空间。

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.setSetting(String, Object)` | `key, value` | `void` |
| `Settings.setSetting(String, Object, String)` | `key, value, namespace` | `void` |
| `Settings.removeSetting(String)` | `s` | `void` |
| `Settings.removeSetting(String, String)` | `key, namespace` | `void` |
| `Settings.addSetting(String, Object)` | `key, value` | `void` |
| `Settings.addSetting(String, Object, String)` | `key, var, namespace` | `void` |

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.setSetting(String, Object)` | `key, value` | `void` |
| `SettingsWrap.setSetting(String, Object, String)` | `key, value, namespace` | `void` |
| `SettingsWrap.addSetting(String, Object, String)` | `key, value, namespace` | `void` |
| `SettingsWrap.removeSetting(String)` | `key` | `void` |
| `SettingsWrap.removeSetting(String, String)` | `key, namespace` | `void` |
| `SettingsWrap.addSetting(String, Object)` | `key, var` | `void` |

`net.hasor.cobble.setting.BasicSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BasicSettings.removeSetting(String)` | `key` | `void` |
| `BasicSettings.removeSetting(String, String)` | `key, namespace` | `void` |
| `BasicSettings.setSetting(String, Object, String)` | `key, value, namespace` | `void` |
| `BasicSettings.addSetting(String, Object, String)` | `key, value, namespace` | `void` |

### 创建和合并节点 {#api-create-nodes}

findOrNew 会复用已有路径。要保留多个同名末级节点使用 newLast。setNode 会先清空目标的子节点，addNode 追加内容。

`net.hasor.cobble.setting.SettingNode`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingNode.newNode(String)` | `elementName` | `SettingNode` |
| `SettingNode.newLast(String)` | `configKey` | `SettingNode` |
| `SettingNode.addSubNode(SettingNode)` | `target` | `SettingNode` |
| `SettingNode.addSubNode(String, SettingNode)` | `elementName, target` | `SettingNode` |
| `SettingNode.setNode(String, SettingNode)` | `configKey, target` | `void` |
| `SettingNode.addNode(String, SettingNode)` | `configKey, target` | `void` |
| `SettingNode.findOrNew(String)` | `configKey` | `SettingNode` |

<details>
<summary>TreeNode 的 10 个方法签名</summary>

`net.hasor.cobble.setting.data.TreeNode`

| 方法签名 | 参数名 | 返回类型 |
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

### 写值和局部清理 {#api-clear-nodes}

区分当前值、直接子节点和深层路径。清除前先确定范围，批量替换可把逻辑放进 update 回调。

<details>
<summary>SettingNode 的 10 个方法签名</summary>

`net.hasor.cobble.setting.SettingNode`

| 方法签名 | 参数名 | 返回类型 |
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
<summary>TreeNode 的 10 个方法签名</summary>

`net.hasor.cobble.setting.data.TreeNode`

| 方法签名 | 参数名 | 返回类型 |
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

### 值列表操作 {#api-slots}

DataNode 保存单个节点的值。replace 按从零开始的下标替换，回调可从 Settings 上下文查找新值。

<details>
<summary>DataNode 的 9 个方法签名</summary>

`net.hasor.cobble.setting.data.DataNode`

| 方法签名 | 参数名 | 返回类型 |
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

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `UpdateValue.update(DataNode, Settings)` | `dataNode, context` | `void` |

## 延伸阅读 {#related}

- [命名空间](../structure/setting-namespace.md)
- [配置刷新](setting-refresh.md)
