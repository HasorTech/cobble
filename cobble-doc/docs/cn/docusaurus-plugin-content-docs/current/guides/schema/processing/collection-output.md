---
slug: /guides/schema-collection-output
sidebar_position: 6
title: "集合与数组"
description: "JavaTarget 组合 list() 和 map()，将分组数据映射为嵌套的 Map、List 和 Java 数组。"
keywords: ["Cobble", "Java 17", "cobble-schema", "输出集合与数组", "DataTree", "JavaTarget"]
---

## 输入 {#input}

```json
{"east":[{"id":7},{"id":8}],"west":[]}
```

## 输出 {#result}

```text
east = 7, 8
west = 0
```

两个输出保留分组名。`east` 有两个用户，`west` 是空数组。

## 处理 {#example}

`MapType` 的值类型是 `ArrayType`，元素结构由 `User` 声明。先用 `target.list()` 得到 `List<User>` 的目标，再用 `.map()` 为每个分组生成列表。需要数组时将 `User[].class` 交给 `JavaTarget`。

保存为 `src/main/java/ReadGroups.java`。

```java
import java.util.List;
import java.util.Map;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.*;
import net.hasor.cobble.schema.traverse.DataTree;
import net.hasor.cobble.schema.traverse.JavaTarget;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class ReadGroups {
    public static class User {
        public int id;
    }

    public static void main(String[] args) {
        // 输入
        String input = """
                {"east":[{"id":7},{"id":8}],"west":[]}
                """;

        // 处理
        Structure user = new Structure("User");
        user.addProperty("id", BasicType.INTEGER);
        ArrayType members = new ArrayType("LIST", new StructureType(user));
        MapType groups = new MapType(BasicType.STRING, members);
        DataTree tree = JsonTraverser.of(groups).visit(input).output();

        // 输出
        JavaTarget<User> target = new JavaTarget<>(User.class);
        Map<String, List<User>> lists = tree.to(target.list().map());
        Map<String, User[]> arrays = tree.to(new JavaTarget<>(User[].class).map());
        List<User> east = lists.get("east");
        System.out.println("east = " + east.get(0).id + ", " + east.get(1).id);
        System.out.println("west = " + arrays.get("west").length);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ReadGroups
```

根节点是列表时，`tree.to(target.list())` 返回 `List<User>`。二维列表用 `target.list().list()`。`list()` 和 `map()` 都返回新目标，保留元素的字段映射。

Map 的键为字符串。各字段类型不同时，`tree.to(new JavaTarget<>(Object.class).map())` 返回 `Map<String, Object>`，保留树中的值。根集合需要明确指定元素目标，直接传 `List.class` 或 `Map.class` 会报错。

下一步可以查看[映射错误](/docs/guides/schema-mapping-errors/)。

## 方法参考 {#api}

### JavaTarget {#api-java-collections}

`net.hasor.cobble.schema.traverse.JavaTarget`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JavaTarget.list()` | `—` | `JavaTarget<List<T>>` |
| `JavaTarget.map()` | `—` | `JavaTarget<Map<String, T>>` |
