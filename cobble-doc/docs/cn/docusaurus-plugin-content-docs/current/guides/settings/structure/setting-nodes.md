---
slug: /guides/setting-nodes
sidebar_position: 2
title: "遍历配置节点 · SettingNode"
sidebar_label: "配置节点"
description: "用 SettingNode 和 TreeNode 遍历配置树，对比直接子键、多级路径和重复节点，检查单值映射、列表映射和 XML 导出的差异。"
keywords: ["Cobble", "Java 17", "配置文件", "配置节点", "cobble-settings", "DefaultSettings", "SettingNode", "getNode", "getSubKeys", "getSubNode", "getFullName", "直接子节点和路径查找", "重复节点和导出", "Settings", "SettingsWrap", "AbstractSettings"]
---

当字段名由用户提供时，可以从 `app` 节点开始遍历。已知的字段按相对名称查询，未知字段通过 `getSubKeys()` 枚举。

## 运行示例 {#example}

将代码保存为 `src/main/java/SettingNodesDemo.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.DefaultSettings;
import net.hasor.cobble.setting.SettingNode;
import net.hasor.cobble.setting.provider.StreamType;

public class SettingNodesDemo {
    public static void main(String[] args) throws Exception {
        var cfg = new DefaultSettings();
        cfg.loadStringBody("app:\n  name: orders\n  port: 8080", StreamType.Yaml);
        SettingNode app = cfg.getNode("app");
        System.out.println(app.getSubValue("name"));
        String[] keys = app.getSubKeys();
        Arrays.sort(keys);
        for (String key : keys) {
            SettingNode node = app.getSubNode(key);
            System.out.println(node.getFullName() + "=" + node.getValue());
        }
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=SettingNodesDemo
```

## 结果说明 {#result}

```text
orders
app.name=orders
app.port=8080
```

第一行用 `getSubValue` 读取已知字段。循环依次取得子节点，`getFullName()` 包含父路径。示例先排序键名，输出顺序不依赖解析器。

## 节点缺失怎么办 {#missing-node}

示例的 `app` 和 `name` 都由输入提供。读取可选子树时，先检查 `getNode` 和 `getSubNode` 的结果再访问节点。只需要一个可选值时，直接使用带默认参数的路径查询更简单。

## 直接子节点和路径查找 {#node-paths}

直接子键从当前节点开始。多级路径用 find 系列查找，缺失路径需要创建时才调用 findOrNew。

保存为 `src/main/java/NodePaths.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.setting.SettingNode;
import net.hasor.cobble.setting.data.TreeNode;

public class NodePaths {
    public static void main(String[] args) throws Throwable {
        SettingNode root = new TreeNode("root");
        SettingNode app = root.newNode("app");
        var port = app.newNode("port");
        port.setValue("80");
        port.addValue("81");
        System.out.println(Arrays.asList(port.getParent() == app, port.getName(), port.getFullName()));
        System.out.println(Arrays.asList(port.getSpace(), port.isDefault(), port.isEmpty()));
        System.out.println(Arrays.asList(port.getValue(), Arrays.toString(port.getValues())));
        System.out.println(Arrays.asList(
                app.getSubValue("port"), Arrays.toString(app.getSubValues("port"))));
        System.out.println(Arrays.asList(
                app.getSubNode("port") == port, app.getSubNodes("port").length));
        System.out.println(Arrays.asList(
                Arrays.toString(app.getSubKeys()), root.findNode("app.port") == port));
        System.out.println(Arrays.asList(
                root.findValue("app.port"), Arrays.toString(root.findValues("app.port"))));
        System.out.println(Arrays.asList(
                root.findNodes("app.port").size(), root.findOrNew("app.host").getName()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NodePaths
```

```text
[true, port, root.app.port]
[, true, false]
[81, [80, 81]]
[81, [80, 81]]
[true, 1]
[[port], true]
[81, [80, 81]]
[1, host]
```

port 只有一个节点，节点里保存两个值。最后写入的 81 是单值结果。

## 重复节点和导出 {#tree-output}

创建两个同名节点，分别检查按名查找、条件过滤和遍历。单值映射和列表映射对重复值的保留方式可直接对照。

保存为 `src/main/java/TreeOutput.java`。

```java
import java.util.ArrayList;
import java.util.Arrays;
import net.hasor.cobble.setting.SettingNode;
import net.hasor.cobble.setting.data.TreeNode;

public class TreeOutput {
    public static void main(String[] args) throws Throwable {
        var tree = new TreeNode("root");
        SettingNode root = tree;
        root.newLast("item").setValue("A");
        root.newLast("item").setValue("B");
        System.out.println(Arrays.asList(
                root.getSubNodes().length,
                root.getSubNodes("item", n -> "B".equals(n.getValue())).length));
        var names = new ArrayList<String>();
        root.visitNodes(n -> names.add(n.getName()));
        System.out.println(names);
        System.out.println(Arrays.asList(root.toMap(), root.toMapList()));
        System.out.println(Arrays.asList(
                tree.toMapData().size(), root.toXml().contains("item"), !tree.toString().isEmpty()));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TreeOutput
```

```text
[2, 1]
[item, item]
[{root.item=B}, {root.item=[A, B]}]
[1, true, true]
```

同名节点在 toMap 中只留下 B，toMapList 则保留 A 和 B。

## 方法参考 {#api}

### 进入配置树 {#api-node-views}

单节点读取适合已知路径，重复元素使用节点数组以保留每项自己的子键。

`net.hasor.cobble.setting.Settings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Settings.getNode(String)` | `name` | `SettingNode` |
| `Settings.getNodeArray(String)` | `name` | `SettingNode[]` |

`net.hasor.cobble.setting.SettingsWrap`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingsWrap.getNode(String)` | `name` | `SettingNode` |
| `SettingsWrap.getNodeArray(String)` | `name` | `SettingNode[]` |

`net.hasor.cobble.setting.AbstractSettings`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `AbstractSettings.getNode(String)` | `name` | `SettingNode` |
| `AbstractSettings.getNodeArray(String)` | `name` | `SettingNode[]` |

### 节点位置和值 {#api-position}

短名称相对于父节点，完整名称包含上级路径。getValue 返回最后一个值，getValues 保留多值。

`net.hasor.cobble.setting.SettingNode`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingNode.getParent()` | `—` | `SettingNode` |
| `SettingNode.getSpace()` | `—` | `String` |
| `SettingNode.isDefault()` | `—` | `boolean` |
| `SettingNode.isEmpty()` | `—` | `boolean` |
| `SettingNode.getName()` | `—` | `String` |
| `SettingNode.getFullName()` | `—` | `String` |
| `SettingNode.getValue()` | `—` | `String` |
| `SettingNode.getValues()` | `—` | `String[]` |

`net.hasor.cobble.setting.data.TreeNode`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TreeNode.getParent()` | `—` | `TreeNode` |
| `TreeNode.getSpace()` | `—` | `String` |
| `TreeNode.isDefault()` | `—` | `boolean` |
| `TreeNode.getName()` | `—` | `String` |
| `TreeNode.getFullName()` | `—` | `String` |
| `TreeNode.getValue()` | `—` | `String` |
| `TreeNode.getValues()` | `—` | `String[]` |
| `TreeNode.isEmpty()` | `—` | `boolean` |

### 子键和遍历 {#api-traversal}

getSub 系列面向直接子节点。find 系列接受多级路径。需要筛选同名子节点时传入 Predicate。

<details>
<summary>SettingNode 的 12 个方法签名</summary>

`net.hasor.cobble.setting.SettingNode`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingNode.getSubValue(String)` | `elementName` | `String` |
| `SettingNode.getSubValues(String)` | `elementName` | `String[]` |
| `SettingNode.getSubNode(String)` | `elementName` | `SettingNode` |
| `SettingNode.getSubNodes(String)` | `elementName` | `SettingNode[]` |
| `SettingNode.getSubNodes(String, Predicate<SettingNode>)` | `elementName, predicate` | `SettingNode[]` |
| `SettingNode.getSubKeys()` | `—` | `String[]` |
| `SettingNode.getSubNodes()` | `—` | `SettingNode[]` |
| `SettingNode.findNode(String)` | `configKey` | `SettingNode` |
| `SettingNode.findNodes(String)` | `configKey` | `List<SettingNode>` |
| `SettingNode.findValue(String)` | `configKey` | `String` |
| `SettingNode.findValues(String)` | `configKey` | `String[]` |
| `SettingNode.visitNodes(Consumer<SettingNode>)` | `consumer` | `void` |

</details>

<details>
<summary>TreeNode 的 12 个方法签名</summary>

`net.hasor.cobble.setting.data.TreeNode`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TreeNode.getSubValue(String)` | `elementName` | `String` |
| `TreeNode.getSubValues(String)` | `elementName` | `String[]` |
| `TreeNode.getSubNode(String)` | `elementName` | `TreeNode` |
| `TreeNode.getSubNodes(String)` | `elementName` | `SettingNode[]` |
| `TreeNode.getSubNodes(String, Predicate<SettingNode>)` | `elementName, predicate` | `SettingNode[]` |
| `TreeNode.getSubKeys()` | `—` | `String[]` |
| `TreeNode.getSubNodes()` | `—` | `TreeNode[]` |
| `TreeNode.findNode(String)` | `configKey` | `TreeNode` |
| `TreeNode.findValue(String)` | `configKey` | `String` |
| `TreeNode.findNodes(String)` | `configKey` | `List<SettingNode>` |
| `TreeNode.findValues(String)` | `configKey` | `String[]` |
| `TreeNode.visitNodes(Consumer<SettingNode>)` | `consumer` | `void` |

</details>

### 树的输出形式 {#api-serialization}

toMap 适合单值索引。保留同名多值时使用 toMapList，需要结构化对象或 XML 时选择对应导出方法。

`net.hasor.cobble.setting.SettingNode`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SettingNode.toMap()` | `—` | `Map<String, String>` |
| `SettingNode.toMapList()` | `—` | `Map<String, List<String>>` |
| `SettingNode.toXml()` | `—` | `String` |

`net.hasor.cobble.setting.data.TreeNode`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TreeNode.toString()` | `—` | `String` |
| `TreeNode.toMap()` | `—` | `Map<String, String>` |
| `TreeNode.toMapList()` | `—` | `Map<String, List<String>>` |
| `TreeNode.toMapData()` | `—` | `Map<String, Object>` |
| `TreeNode.toXml()` | `—` | `String` |

## 延伸阅读 {#related}

- [配置取值](../setting-values.md)
- [命名空间](setting-namespace.md)
