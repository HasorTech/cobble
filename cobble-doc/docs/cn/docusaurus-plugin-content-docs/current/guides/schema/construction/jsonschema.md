---
slug: /guides/schema-jsonschema
sidebar_position: 3
title: "字段约束建模"
description: "读取 JSON Schema 的草案、字段和组合约束，解析本地及外部引用，检查模型中的约束并导出对象或布尔定义。"
keywords: ["Cobble", "Java 17", "cobble-schema", "JSON Schema", "JsonSchemaProvider", "SchemaDraft", "$ref", "ReferenceType", "JsonPointers", "TypeResolver"]
---

用 `JsonSchemaProvider` 读取订单的结构定义。下面的订单要求数量 `qty` 必填，且最小值为 1。

## 订单定义 {#example}

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "Order",
  "type": "object",
  "properties": {
    "qty": { "type": "integer", "minimum": 1 }
  },
  "required": ["qty"]
}
```

## 导入文档 {#read}

将上面的 JSON 文本作为 `document` 传入。必填性保存在字段上，数值下界保存在字段类型上。

```java
SchemaProvider provider = new JsonSchemaProvider();
Schema order = provider.decode(document);
Property qty = order.getProperty("qty");
System.out.println(qty.isRequired());
System.out.println(qty.getType().getConstraints("minimum").get(0).getValue());
```

```text
true
1
```

| 输入 | 入口 |
| --- | --- |
| JSON 文本 | `decode(document)` 或 `JsonSchemaProvider.read(json)` |
| 已解析的对象定义 | `JsonSchemaProvider.read(document)`，参数为 `Map<String, Object>` |
| 布尔定义或其他已解析的定义 | `JsonSchemaProvider.compile(document, undeclared, metaschemas)` |

`SchemaProvider.decode` 接收规范文档的字符串。读取文件时，可用 `Files.readString(path)` 得到 `document`。

## 草案版本 {#draft}

支持 draft-03、04、06、07、2019-09 和 2020-12。`SchemaDraft.detect` 优先使用文档中可识别的 `$schema`。未声明或无法识别版本时，`JsonSchemaProvider` 默认使用 2020-12，`new JsonSchemaProvider(SchemaDraft.D07)` 可以把回退版本改为 draft-07。这个参数只影响读取，导出使用 2020-12 的写法。

对已解析的 `Map`，用 `detect` 读取草案。下面的文档声明了 draft-07，配置的 2020-12 只作后备。

```java
var header = Map.of("$schema", "http://json-schema.org/draft-07/schema#");
SchemaDraft fallback = SchemaDraft.ofVersion("2020");
System.out.println(SchemaDraft.detect(header, fallback).uri());
```

```text
http://json-schema.org/draft-07/schema#
```

## 声明映射 {#mapping}

| 来源 | 模型中的位置 |
| --- | --- |
| 根定义 | `Schema.getRootType()` |
| `$defs`、`definitions` | 用 `findType(name)` 读取具名类型 |
| `properties` | 对象结构上的 `Property`，通过 `getType()` 读取字段类型 |
| `required` | 对象上列出的必填字段，其 `Property.isRequired()` 返回 `true` |
| `default` | 用 `hasDefaultValue()` 判断是否声明默认值，再用 `getDefaultValue()` 取值 |
| `minimum` | 数值下界约束，允许等于指定值 |
| 数组的统一元素定义 | `ArrayType.getElementType()` |
| `anyOf`、`oneOf`、`allOf` | 对应的约束按声明顺序引用子定义 |
| `"type":["string","null"]` | `AnyType` 上的 `anyOf` 约束，允许字符串或空值 |

同一字段的出现要求、允许的值和默认值可以分别读取。对象成员声明也可能推导出结构形态，`isInferred()` 用于识别这种情况。

## 组合约束 {#composition}

订单编号可以是整数或字符串。定义只给出了 `anyOf`，没有指定单一类型，因而 `id` 的类型是 `AnyType`。允许哪些值由它携带的约束声明。已有明确类型时，例如 `type: "string"` 同时搭配 `oneOf`，字段仍为字符串类型。

```java
Schema schema = JsonSchemaProvider.read("""
        {"type":"object","properties":{
          "id":{"anyOf":[{"type":"integer"},{"type":"string"}]}
        }}
        """);
Type id = schema.getProperty("id").getType();
Constraint rule = id.getConstraints("anyOf").get(0);
System.out.println(id instanceof AnyType);
System.out.println(rule.getKind());
System.out.println(((List<?>) rule.getValue()).size());
```

```text
true
anyOf
2
```

这条约束引用的两个类型分别位于 `id.@constraint[0]<0>` 和 `id.@constraint[0]<1>`。检查具体数据时，参见[组合约束校验](../validation/branches.md)。

## 解析引用 {#references}

`$ref` 先定位目标资源，再用 URI 片段定位资源内的声明。导入时能够确定目标的引用可复用目标类型。目标取决于解析作用域时，模型通过 `ReferenceType` 保留引用。

### 文档内引用 {#local}

`#/$defs/OrderId` 从当前资源根部开始，依次找到 `$defs` 和 `OrderId`。定义和引用位于同一资源时，可直接读入文档。

### 外部引用 {#external}

外部定义需要按 URI 注册。下面的 `id` 引用了单独提供的整数定义。

```java
String uri = "https://example.org/order-id";
Schema source = JsonSchemaProvider.read("""
        {"type":"object","properties":{
          "id":{"$ref":"https://example.org/order-id"}}}
        """, SchemaDraft.D2020);
Schema orderId = JsonSchemaProvider.read("""
        {"type":"integer","minimum":1}
        """);
Schema linked = JsonSchemaProvider.withResource(source, uri, orderId);
```

`withResource` 返回新模型。注册下一个资源时，把上一次返回的模型作为第一个参数。

## 文档属性 {#metadata}

根定义的 `title` 保存在根类型的[属性袋](../model/attributes.md)中。通过 `JsonSchemaAttribute` 读取标题、格式或标识符。

```java
System.out.println(JsonSchemaAttribute.TITLE.get(order.getRootType()));
```

```text
Order
```

导出到其他工具时，`isModelExtension` 可以区分 Cobble 的模型扩展和标准关键字。

```java
System.out.println(JsonSchemaProvider.isModelExtension("$attributes"));
System.out.println(JsonSchemaProvider.isModelExtension("title"));
```

```text
true
false
```

## 导出文档 {#output}

把订单模型传给 `encode` 得到 JSON 文本。用 `Files.writeString(path, json)` 可以保存到文件。

```java
String json = provider.encode(order);
Schema restored = provider.decode(json);
System.out.println(restored.getProperty("qty").isRequired());
System.out.println(JsonSchemaProvider.toMap(order).get("required"));
```

```text
true
[qty]
```

`encode` 和 `write` 返回 JSON 文本。需要在程序里继续处理定义时，对象形式可以用 `toMap`。根定义可能是 `true` 或 `false` 时，用 `toValue` 保留布尔值。对布尔定义调用 `toMap` 会抛出 `IllegalStateException`。

## 方法参考 {#api}

### JsonSchemaProvider {#api-json-schema-provider}

`net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JsonSchemaProvider.decode(String)` | `document` | `Schema` |
| `JsonSchemaProvider.encode(Schema)` | `schema` | `String` |
| `JsonSchemaProvider.read(String)` | `json` | `Schema` |
| `JsonSchemaProvider.read(String, SchemaDraft)` | `json, undeclared` | `Schema` |
| `JsonSchemaProvider.read(String, SchemaDraft, Map<String, Object>)` | `json, undeclared, metaschemas` | `Schema` |
| `JsonSchemaProvider.read(Map<String, Object>)` | `document` | `Schema` |
| `JsonSchemaProvider.read(Map<String, Object>, SchemaDraft, Map<String, Object>)` | `document, undeclared, metaschemas` | `Schema` |
| `JsonSchemaProvider.compile(Object, SchemaDraft, Map<String, Object>)` | `document, undeclared, metaschemas` | `Schema` |
| `JsonSchemaProvider.withResource(Schema, String, Schema)` | `schema, uri, resource` | `Schema` |
| `JsonSchemaProvider.isModelExtension(String)` | `keyword` | `boolean` |
| `JsonSchemaProvider.toValue(Schema)` | `schema` | `Object` |
| `JsonSchemaProvider.toValue(Type)` | `type` | `Object` |
| `JsonSchemaProvider.toMap(Type)` | `type` | `Map<String, Object>` |
| `JsonSchemaProvider.toMap(Schema)` | `schema` | `Map<String, Object>` |
| `JsonSchemaProvider.write(Type)` | `type` | `String` |
| `JsonSchemaProvider.write(Schema)` | `schema` | `String` |

### SchemaDraft {#api-schema-draft}

`net.hasor.cobble.schema.provider.jsonschema.SchemaDraft`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SchemaDraft.detect(Object, SchemaDraft)` | `document, fallback` | `SchemaDraft` |
| `SchemaDraft.of(Object)` | `uri` | `SchemaDraft` |
| `SchemaDraft.before2019()` | `—` | `boolean` |
| `SchemaDraft.beforeDraftSix()` | `—` | `boolean` |
| `SchemaDraft.uri()` | `—` | `String` |
| `SchemaDraft.ofVersion(String)` | `version` | `SchemaDraft` |

### JsonPointers {#api-json-pointers}

`net.hasor.cobble.schema.provider.jsonschema.JsonPointers`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `JsonPointers.rewrite(Object, UnaryOperator<String>)` | `structure, rewrite` | `Object` |
| `JsonPointers.mapSchemas(Object, UnaryOperator<Map<String, Object>>)` | `structure, mapper` | `Object` |

### ReferenceType {#api-reference-type}

`net.hasor.cobble.schema.struct.types.ReferenceType`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ReferenceType.getReference()` | `—` | `String` |
| `ReferenceType.resolve(List<Type>)` | `scope` | `Type` |

### TypeResolver {#api-type-resolver}

`net.hasor.cobble.schema.struct.TypeResolver`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TypeResolver.resolve(String)` | `reference` | `Type` |
| `TypeResolver.location(Type)` | `type` | `String` |

### SchemaProvider {#api-schema-provider}

`net.hasor.cobble.schema.provider.SchemaProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SchemaProvider.decode(String)` | `document` | `Schema` |
| `SchemaProvider.encode(Schema)` | `schema` | `String` |
