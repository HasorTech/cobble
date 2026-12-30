---
slug: /guides/schema-openapi
sidebar_position: 4
title: "接口组件建模"
description: "从 OpenAPI 的 components.schemas 读取组件目录，指定根组件或提取单个类型，解析本地引用并导出组件或新文档。"
keywords: ["Cobble", "Java 17", "cobble-schema", "OpenAPI 建模", "OpenApiProvider", "Schema", "Type", "OpenApiAttribute"]
---

`OpenApiProvider` 读取 OpenAPI 3.0、3.1 和 3.2 的 JSON 文档，处理 `components.schemas` 下的结构定义。导出时生成 OpenAPI 3.1.1 文档。

## 组件引用 {#references}

`Order` 的必填字段 `id` 引用同一文档中的 `OrderId` 组件。

```json
{
  "openapi": "3.1.0",
  "info": { "title": "Shop", "version": "1" },
  "paths": {},
  "components": {
    "schemas": {
      "OrderId": { "type": "integer" },
      "Order": {
        "type": "object",
        "required": ["id"],
        "properties": { "id": { "$ref": "#/components/schemas/OrderId" } }
      }
    }
  }
}
```

## 导入文档 {#example}

把上面的 JSON 文本赋给 `api`，用 `Order` 作为根组件。

```java
OpenApiProvider provider = new OpenApiProvider("Order");
Schema order = provider.decode(api);
System.out.println(order.getProperty("id").isRequired());
System.out.println(order.findType("OrderId") != null);
```

```text
true
true
```

## 组件目录 {#catalog}

`decode(document)` 把 `components.schemas` 中的每个组件登记为具名类型。通过 `findType(name)` 可以取得其中任意一个组件。组件引用必须指向当前文档中已有的定义。

## 选择根组件 {#component}

| 选择方式 | 结果 |
| --- | --- |
| 构造 `OpenApiProvider(name)` 时指定名称 | 以该组件为根，同时保留其他组件。找不到指定组件时抛出 `IllegalArgumentException` |
| 未指定名称，文档包含 `x-cobble-root` | 以标记指定的组件为根 |
| 未指定入口，只有一个组件 | 自动将该组件作为根 |
| 未指定入口，有多个组件 | 保留组件目录，`getRootType()` 返回 `null` |

## 提取组件 {#extract}

```java
Type orderId = OpenApiProvider.fromOpenApi(api, "OrderId");
```

`OpenApiProvider.fromOpenApi(document, name)` 接受 JSON 文本或已解析的映射，返回 `Type`。它从选定组件开始，只读取该组件及其本地引用可达的定义。返回类型可以直接关联到新字段。

## 文档属性 {#metadata}

`OpenApiAttribute` 提供了一组 `SchemaAttribute`，可以从 `Schema` 上读取标题、版本和选中的根组件。

```java
System.out.println(OpenApiAttribute.TITLE.get(order));
System.out.println(OpenApiAttribute.VERSION.get(order));
System.out.println(OpenApiAttribute.COMPONENT.get(order));
```

```text
Shop
1
Order
```

这里的 `1` 来自 `info.version`，表示 API 版本。输入文档使用的 OpenAPI 规范版本是 `3.1.0`。

## 导出文档 {#export}

`encode` 生成一份 OpenAPI 3.1.1 文档，`paths` 为空。需要在程序中继续编辑文档时，用 `toOpenApi` 得到文档对象。

```java
String json = provider.encode(order);
System.out.println(provider.decode(json).getProperty("id").isRequired());
Map<String, Object> document = OpenApiProvider.toOpenApi("Order", order.getRootType());
System.out.println(document.get("openapi"));
```

```text
true
3.1.1
```

## 导出单个组件 {#component-export}

已有接口文档时，用 `toComponent` 生成一个组件，写入原文档的 `components.schemas`。这样可以保留已有的接口路径和操作。

```java
Object component = OpenApiProvider.toComponent("Order", order.getRootType());
```

## 方法参考 {#api}

### OpenApiProvider {#api-open-api-provider}

`net.hasor.cobble.schema.provider.openapi.OpenApiProvider`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `OpenApiProvider.decode(String)` | `document` | `Schema` |
| `OpenApiProvider.encode(Schema)` | `schema` | `String` |
| `OpenApiProvider.toComponent(String, Type)` | `name, schema` | `Object` |
| `OpenApiProvider.toOpenApi(String, Type)` | `name, schema` | `Map<String, Object>` |
| `OpenApiProvider.toOpenApi(String, String, Map<String, Type>)` | `title, version, schemas` | `Map<String, Object>` |
| `OpenApiProvider.fromOpenApi(String, String)` | `json, name` | `Type` |
| `OpenApiProvider.fromOpenApi(Map<String, ?>, String)` | `document, name` | `Type` |

### SchemaAttribute {#api-schema-attribute}

`net.hasor.cobble.schema.provider.SchemaAttribute`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `SchemaAttribute.getCodeKey()` | `—` | `String` |
| `SchemaAttribute.contains(AttributeBag)` | `owner` | `boolean` |
| `SchemaAttribute.get(AttributeBag)` | `owner` | `T` |
| `SchemaAttribute.set(AttributeBag, T)` | `owner, value` | `void` |
