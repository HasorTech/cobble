---
slug: /category/schema-construction
sidebar_position: 2
omitLead: true
title: "构建结构"
description: "用代码声明字段和类型，或从 Java 类型、JSON Schema、OpenAPI、XSD 构建结构模型。"
keywords: ["Cobble", "Java 17", "cobble-schema", "构建结构", "Schema", "Structure", "BeanProvider", "SchemaProvider", "JSON Schema", "OpenAPI", "XSD"]
---

从头构建[结构模型](../model/index.md)时，用 `Structure` 声明对象的成员，再为 `Schema` 设置根类型。已有 Java 类型或规范文档时，可以直接从中提取声明。

```text
Structure                           -- setRootType --> Schema
Class<?> -- BeanProvider.of --> Type -- setRootType --> Schema
JSON Schema / OpenAPI / XSD         -- decode -------> Schema
```

## 建模方式 {#usage}

- `Schema` — [代码建模](build.md)。逐层声明字段、嵌套对象和数组，复用同一个地址结构。
- `BeanProvider` — [反射建模](bean.md)。从 Java 类型或方法提取模型，保留泛型实参和校验约束。
- `BeanMetadataResolver` — [元数据解析](bean.md#annotations)。自定义属性名、访问权限、说明和枚举值。
- `JsonSchemaProvider` — [字段约束建模](jsonschema.md)。从根定义读取字段、约束和引用，导出 JSON Schema。
- `OpenApiProvider` — [接口组件建模](openapi.md)。选择 OpenAPI 根组件，导出单个组件或完整文档。
- `XsdProvider` — [元素建模](xsd.md)。从全局元素读取子元素和 XML 属性，导出 XSD。
