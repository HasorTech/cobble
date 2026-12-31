---
slug: /guides/schema-jsonschema
sidebar_position: 3
title: "Modeling from JSON Schema · JsonSchemaProvider"
sidebar_label: "Modeling from JSON Schema"
description: "Read JSON Schema drafts, fields and composition constraints, resolve local and external references, inspect constraints and export object or boolean schemas."
keywords: ["Cobble", "Java 17", "cobble-schema", "JSON Schema", "JsonSchemaProvider", "SchemaDraft", "$ref", "ReferenceType", "JsonPointers", "TypeResolver"]
---

Use `JsonSchemaProvider` to read an order definition. This order requires a quantity, `qty`, with a minimum value of 1.

## Order definition {#example}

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

## Importing a document {#read}

Pass the JSON text above as `document`. The field records whether it is required. Its type carries the minimum value.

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

| Input | Entry point |
| --- | --- |
| JSON text | `decode(document)` or `JsonSchemaProvider.read(json)` |
| Parsed object definition | `JsonSchemaProvider.read(document)` with a `Map<String, Object>` |
| Boolean or other parsed definition | `JsonSchemaProvider.compile(document, undeclared, metaschemas)` |

`SchemaProvider.decode` takes the schema document as a string. For a file, use `Files.readString(path)` to obtain `document`.

## Draft selection {#draft}

Supported drafts are draft-03, 04, 06, 07, 2019-09 and 2020-12. `SchemaDraft.detect` gives a recognized `$schema` precedence. If the draft is missing or unknown, `JsonSchemaProvider` defaults to 2020-12. Use `new JsonSchemaProvider(SchemaDraft.D07)` to fall back to draft-07. This setting affects reading only. The writer uses 2020-12 syntax.

For a parsed `Map`, `detect` reads the declared draft. This document selects draft-07 and uses 2020-12 only as a fallback.

```java
var header = Map.of("$schema", "http://json-schema.org/draft-07/schema#");
SchemaDraft fallback = SchemaDraft.ofVersion("2020");
System.out.println(SchemaDraft.detect(header, fallback).uri());
```

```text
http://json-schema.org/draft-07/schema#
```

## Declaration mapping {#mapping}

| Source | Model access |
| --- | --- |
| Root definition | `Schema.getRootType()` |
| `$defs`, `definitions` | Retrieve a named type with `findType(name)` |
| `properties` | A `Property` on the object structure. Read its type with `getType()` |
| `required` | `Property.isRequired()` returns `true` for fields listed on the object |
| `default` | Check `hasDefaultValue()` before reading `getDefaultValue()` |
| `minimum` | An inclusive lower bound on a number |
| Uniform array items | `ArrayType.getElementType()` |
| `anyOf`, `oneOf`, `allOf` | The constraint links to the subschemas in declaration order |
| `"type":["string","null"]` | An `anyOf` constraint on `AnyType` allows a string or null |

Presence, allowed values and defaults are independent. Member declarations can imply an object shape. Check `isInferred()` to identify inferred types.

## Composition constraints {#composition}

An order ID can be an integer or a string. The definition gives only `anyOf`, so `id` has type `AnyType`. Its constraint lists the allowed alternatives. If the definition declares a type such as `type: "string"` alongside `oneOf`, the field keeps its string type.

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

The two types have paths `id.@constraint[0]<0>` and `id.@constraint[0]<1>`. See [Validate alternative shapes](../validation/branches.md) to check actual values.

## Resolving references {#references}

A `$ref` identifies a resource and uses the URI fragment to locate a declaration within it. A reference resolved during import can reuse the target type. A scope-dependent reference can remain a `ReferenceType`.

### Local references {#local}

`#/$defs/OrderId` starts at the current resource root and follows `$defs` and then `OrderId`. If the definition and reference share a resource, read the document directly.

### External references {#external}

Register external definitions by URI. Here `id` references an integer definition supplied separately.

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

`withResource` returns a new model. Pass that model as the first argument when registering the next resource.

## Document attributes {#metadata}

The root type stores `title` in its [attribute bag](../model/attributes.md). Use `JsonSchemaAttribute` to read a title, format or identifier.

```java
System.out.println(JsonSchemaAttribute.TITLE.get(order.getRootType()));
```

```text
Order
```

When exporting to another tool, use `isModelExtension` to identify Cobble model extensions among the keywords.

```java
System.out.println(JsonSchemaProvider.isModelExtension("$attributes"));
System.out.println(JsonSchemaProvider.isModelExtension("title"));
```

```text
true
false
```

## Exporting a document {#output}

Pass the order model to `encode` to obtain JSON text. Save it with `Files.writeString(path, json)`.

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

`encode` and `write` return JSON text. For an object schema, use `toMap` to work with the result in memory. If the root can be `true` or `false`, use `toValue` to retain the boolean. Calling `toMap` on a boolean schema throws `IllegalStateException`.

## Method reference {#api}

### JsonSchemaProvider {#api-json-schema-provider}

`net.hasor.cobble.schema.provider.jsonschema.JsonSchemaProvider`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SchemaDraft.detect(Object, SchemaDraft)` | `document, fallback` | `SchemaDraft` |
| `SchemaDraft.of(Object)` | `uri` | `SchemaDraft` |
| `SchemaDraft.before2019()` | `—` | `boolean` |
| `SchemaDraft.beforeDraftSix()` | `—` | `boolean` |
| `SchemaDraft.uri()` | `—` | `String` |
| `SchemaDraft.ofVersion(String)` | `version` | `SchemaDraft` |

### JsonPointers {#api-json-pointers}

`net.hasor.cobble.schema.provider.jsonschema.JsonPointers`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `JsonPointers.rewrite(Object, UnaryOperator<String>)` | `structure, rewrite` | `Object` |
| `JsonPointers.mapSchemas(Object, UnaryOperator<Map<String, Object>>)` | `structure, mapper` | `Object` |

### ReferenceType {#api-reference-type}

`net.hasor.cobble.schema.struct.types.ReferenceType`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ReferenceType.getReference()` | `—` | `String` |
| `ReferenceType.resolve(List<Type>)` | `scope` | `Type` |

### TypeResolver {#api-type-resolver}

`net.hasor.cobble.schema.struct.TypeResolver`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TypeResolver.resolve(String)` | `reference` | `Type` |
| `TypeResolver.location(Type)` | `type` | `String` |

### SchemaProvider {#api-schema-provider}

`net.hasor.cobble.schema.provider.SchemaProvider`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SchemaProvider.decode(String)` | `document` | `Schema` |
| `SchemaProvider.encode(Schema)` | `schema` | `String` |
