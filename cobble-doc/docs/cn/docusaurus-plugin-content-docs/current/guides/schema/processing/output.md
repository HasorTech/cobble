---
slug: /guides/schema-output
sidebar_position: 9
title: "自定义输出"
description: "用 DataTarget 返回自定义结果，用 DataWriter 逐项写出对象、字段和数组。"
keywords: ["Cobble", "Java 17", "cobble-schema", "自定义输出", "DataTree", "DataTarget", "DataWriter"]
---

## 输入 {#input}

```json
{"name": "Ada", "roles": ["reader", "editor"], "debug": true}
```

## 输出 {#result}

```text
User
object(2)
  name = Ada
  roles = array(2)
    reader
    editor
```

裁剪 `debug` 后，对象保留两个字段。`object(2)` 表示字段数，`array(2)` 表示角色列表中的元素数。

## 处理 {#example}

`result.output()` 返回只读数据树。`tree.root()` 和 `result.data()` 读取同一个值。对象和数组分别用 `Map` 和 `List` 表示，其余值为 `String`、`BigDecimal`、`Boolean` 或 `null`。

`DataTarget<T>` 返回类型为 `T` 的结果。示例从 `tree.type()` 读取结构名。该类型引用 `visit` 或 `visitAt` 选中的模型入口。手工构建的模型需要保持稳定时，可在遍历前调用 `schema.freeze()`。

`tree.writeTo(writer)` 按顺序写出处理后的数据。对象的每个字段先调用 `name`，再写出字段值。数组元素直接写出。示例用对象和数组的开始、结束回调控制缩进。

保存为 `src/main/java/Outline.java`。

```java
import java.io.IOException;
import net.hasor.cobble.schema.processor.prune.PruneProcessor;
import net.hasor.cobble.schema.struct.Structure;
import net.hasor.cobble.schema.struct.types.ArrayType;
import net.hasor.cobble.schema.struct.types.BasicType;
import net.hasor.cobble.schema.struct.types.StructureType;
import net.hasor.cobble.schema.traverse.DataTarget;
import net.hasor.cobble.schema.traverse.DataTree;
import net.hasor.cobble.schema.traverse.DataWriter;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class Outline implements DataWriter {
    private int depth;
    private String prefix = "";

    public static void main(String[] args) throws IOException {
        // 输入 · 用户资料包含调试字段
        String input = """
                {"name": "Ada", "roles": ["reader", "editor"], "debug": true}
                """;

        // 处理 · 裁剪 debug，只保留数据树
        Structure user = new Structure("User");
        user.addProperty("name", BasicType.STRING);
        user.addProperty("roles", new ArrayType(BasicType.STRING));
        JsonTraverser reader = JsonTraverser.of(new StructureType(user));
        DataTree tree = reader.visit(input, PruneProcessor.prune()).output();

        // 输出 · 按层级缩进显示字段和数组元素
        DataTarget<String> modelName = data -> ((StructureType) data.type()).getStructure().getName();
        System.out.println(tree.to(modelName));
        tree.writeTo(new Outline());
    }

    @Override
    public void name(String name) {
        prefix = name + " = ";
    }

    @Override
    public void value(Object value) {
        line(value);
    }

    private void line(Object value) {
        System.out.println("  ".repeat(depth) + prefix + value);
        prefix = "";
    }

    @Override
    public void beginObject(int size) {
        line("object(" + size + ")");
        depth++;
    }

    @Override
    public void endObject() {
        depth--;
    }

    @Override
    public void beginArray(int size) {
        line("array(" + size + ")");
        depth++;
    }

    @Override
    public void endArray() {
        depth--;
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=Outline
```

遍历结束后，数据树完整保留在内存中。再次调用 `writeTo` 可以换用其他输出器，无需重新读取输入或执行处理器。输出器由调用方管理。

下一步可以查看[内置校验规则](../validation/quickstart.md)。

## 方法参考 {#api}

### DataTree {#api-data-tree}

`net.hasor.cobble.schema.traverse.DataTree`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DataTree.type()` | `—` | `Type` |
| `DataTree.to(DataTarget<T>)` | `target` | `T` |
| `DataTree.root()` | `—` | `Object` |
| `DataTree.writeTo(DataWriter)` | `writer` | `void` |

### DataTarget {#api-data-target}

`net.hasor.cobble.schema.traverse.DataTarget`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DataTarget.convert(DataTree)` | `tree` | `T` |

### DataWriter {#api-data-writer}

`net.hasor.cobble.schema.traverse.DataWriter`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `DataWriter.beginObject(int)` | `size` | `void` |
| `DataWriter.name(String)` | `name` | `void` |
| `DataWriter.endObject()` | `—` | `void` |
| `DataWriter.beginArray(int)` | `size` | `void` |
| `DataWriter.endArray()` | `—` | `void` |
| `DataWriter.value(Object)` | `value` | `void` |
