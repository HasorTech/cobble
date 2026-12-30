---
slug: /guides/schema-text-output
sidebar_position: 8
title: "文本序列化"
description: "将同一份处理结果写成 JSON、XML 和 YAML 文本。指定 XML 根元素，区分属性、文本和重复元素。"
keywords: ["Cobble", "Java 17", "cobble-schema", "输出 JSON、XML 和 YAML", "DataTree", "JsonTarget", "XmlTarget", "YmlTarget"]
---

## 输入 {#input}

```json
{"@id":7,"name":"Ada","roles":["reader","editor"]}
```

## 输出 {#result}

```text
{"@id":7,"name":"Ada","roles":["reader","editor"]}
<user id="7"><name>Ada</name><roles>reader</roles><roles>editor</roles></user>
"@id": 7
"name": "Ada"
"roles":
  - "reader"
  - "editor"
```

第一行是 JSON，第二行是 XML，后面是 YAML。三个目标都返回 `String`。

## 处理 {#example}

`AnyType` 接受任意数据结构。`DataTree` 保留处理后的字段顺序，每个输出目标按自己的格式写出这些值。

保存为 `src/main/java/WriteFormats.java`。

```java
import net.hasor.cobble.schema.struct.types.AnyType;
import net.hasor.cobble.schema.traverse.*;
import net.hasor.cobble.schema.traverse.json.JsonTraverser;

public class WriteFormats {
    public static void main(String[] args) {
        // 输入
        String input = """
                {"@id":7,"name":"Ada","roles":["reader","editor"]}
                """;

        // 处理
        DataTree tree = JsonTraverser.of(new AnyType()).visit(input).output();

        // 输出
        String json = tree.to(new JsonTarget());
        String xml = tree.to(new XmlTarget("user"));
        String yaml = tree.to(new YmlTarget());
        System.out.println(json);
        System.out.println(xml);
        System.out.print(yaml);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=WriteFormats
```

- `JsonTarget` 保留字段名和数字精度。
- `XmlTarget` 用构造参数指定根元素。`@id` 写为属性，`#text` 写为文本。列表字段重复同名子元素，空列表字段省略。根列表用 `item`，元素值为 `null` 时用 `xsi:nil`。
- `YmlTarget` 给字符串和键加双引号，保留 `"007"` 和 `"yes"` 等文本。写出 YAML 只需 `cobble-schema` 及其传递依赖。[读取 YAML](../traversal/yaml.md) 需要 SnakeYAML。

XML 文本本身不区分数字和字符串。回读 `<ref code="01">007</ref>` 时，将 `#text` 声明为字符串即可保留前导零。单个重复元素也需要数组声明才能读为列表。

下一步可以查看[自定义输出](/docs/guides/schema-output/)。

## 方法参考 {#api}

### JsonTarget {#api-json-target}

`net.hasor.cobble.schema.traverse.JsonTarget`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JsonTarget.convert(DataTree)` | `tree` | `String` |

### XmlTarget {#api-xml-target}

`net.hasor.cobble.schema.traverse.XmlTarget`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `XmlTarget.convert(DataTree)` | `tree` | `String` |

### YmlTarget {#api-yml-target}

`net.hasor.cobble.schema.traverse.YmlTarget`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `YmlTarget.convert(DataTree)` | `tree` | `String` |
