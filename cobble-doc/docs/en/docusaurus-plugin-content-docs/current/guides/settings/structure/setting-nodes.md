---
slug: /guides/setting-nodes
sidebar_position: 2
title: "Traverse the configuration tree with SettingNode"
sidebar_label: "Configuration nodes"
description: "Navigate a configuration tree with SettingNode and TreeNode. Compare child keys, nested paths, repeated nodes, map exports and XML output."
keywords: ["Cobble", "Java 17", "Configuration files", "Configuration nodes", "cobble-settings", "DefaultSettings", "SettingNode", "getNode", "getSubKeys", "getSubNode", "getFullName", "Child nodes and path lookup", "Repeated children and export", "Settings", "SettingsWrap", "AbstractSettings"]
---

When field names vary, start at the `app` node. Read a known field by its relative name and discover the others with `getSubKeys()`.

## Run the example {#example}

Save the code as `src/main/java/SettingNodesDemo.java`.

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

## Reading the output {#result}

```text
orders
app.name=orders
app.port=8080
```

The first lookup reads a known field with `getSubValue`. The loop visits child nodes and prints each parent-qualified path with `getFullName()`. Sorting the keys makes the output deterministic.

## Handling missing nodes {#missing-node}

The input defines both `app` and `name`. For optional subtrees, check the results of `getNode` and `getSubNode` before dereferencing them. For one optional value, a path lookup with a fallback is simpler.

## Child nodes and path lookup {#node-paths}

Read child keys relative to the current node. Use find methods for nested paths and findOrNew only when missing nodes should be created.

Save as `src/main/java/NodePaths.java`.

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

One port node holds two values. The last value, 81, is returned for a scalar read.

## Repeated children and export {#tree-output}

Create two children with the same name and compare lookup, filtering and traversal. Inspect the single-value and list-valued maps for repeated keys.

Save as `src/main/java/TreeOutput.java`.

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

The map retains B for the repeated name while the list-valued map retains both A and B.

## Method reference {#api}

### Accessing the tree {#api-node-views}

Use a single node for a known path and a node array for repeated elements with their own children.

`net.hasor.cobble.setting.Settings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Settings.getNode(String)` | `name` | `SettingNode` |
| `Settings.getNodeArray(String)` | `name` | `SettingNode[]` |

`net.hasor.cobble.setting.SettingsWrap`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingsWrap.getNode(String)` | `name` | `SettingNode` |
| `SettingsWrap.getNodeArray(String)` | `name` | `SettingNode[]` |

`net.hasor.cobble.setting.AbstractSettings`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `AbstractSettings.getNode(String)` | `name` | `SettingNode` |
| `AbstractSettings.getNodeArray(String)` | `name` | `SettingNode[]` |

### Node identity and values {#api-position}

A local name is relative to the parent. A full name includes ancestors. getValue returns the last value while getValues preserves the list.

`net.hasor.cobble.setting.SettingNode`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TreeNode.getParent()` | `—` | `TreeNode` |
| `TreeNode.getSpace()` | `—` | `String` |
| `TreeNode.isDefault()` | `—` | `boolean` |
| `TreeNode.getName()` | `—` | `String` |
| `TreeNode.getFullName()` | `—` | `String` |
| `TreeNode.getValue()` | `—` | `String` |
| `TreeNode.getValues()` | `—` | `String[]` |
| `TreeNode.isEmpty()` | `—` | `boolean` |

### Children and traversal {#api-traversal}

Use getSub methods for immediate children and find methods for nested paths. Pass a Predicate to filter children with the same name.

<details>
<summary>SettingNode · 12 signatures</summary>

`net.hasor.cobble.setting.SettingNode`

| Signature | Parameters | Returns |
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
<summary>TreeNode · 12 signatures</summary>

`net.hasor.cobble.setting.data.TreeNode`

| Signature | Parameters | Returns |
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

### Tree representations {#api-serialization}

Use toMap for a single value per path and toMapList for repeated values. Export structured objects or XML when the consumer needs a tree.

`net.hasor.cobble.setting.SettingNode`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SettingNode.toMap()` | `—` | `Map<String, String>` |
| `SettingNode.toMapList()` | `—` | `Map<String, List<String>>` |
| `SettingNode.toXml()` | `—` | `String` |

`net.hasor.cobble.setting.data.TreeNode`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TreeNode.toString()` | `—` | `String` |
| `TreeNode.toMap()` | `—` | `Map<String, String>` |
| `TreeNode.toMapList()` | `—` | `Map<String, List<String>>` |
| `TreeNode.toMapData()` | `—` | `Map<String, Object>` |
| `TreeNode.toXml()` | `—` | `String` |

## Related guides {#related}

- [Reading values](../setting-values.md)
- [Namespaces](setting-namespace.md)
