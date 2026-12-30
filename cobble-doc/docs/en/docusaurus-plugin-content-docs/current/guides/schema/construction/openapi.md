---
slug: /guides/schema-openapi
sidebar_position: 4
title: "Modeling from OpenAPI · OpenApiProvider"
sidebar_label: "Modeling from OpenAPI"
description: "Read an OpenAPI component catalog, select a root or extract a single type, resolve local references and export a component or a new document."
keywords: ["Cobble", "Java 17", "cobble-schema", "Modeling from OpenAPI", "OpenApiProvider", "Schema", "Type", "OpenApiAttribute"]
---

`OpenApiProvider` reads JSON documents for OpenAPI 3.0, 3.1 and 3.2. It processes definitions under `components.schemas` and writes OpenAPI 3.1.1 documents.

## Component references {#references}

The required `id` field in `Order` references the `OrderId` component in the same document.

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

## Importing a document {#example}

Assign the JSON text above to `api` and select `Order` as the root component.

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

## Component catalog {#catalog}

`decode(document)` registers each component in `components.schemas` as a named type. Use `findType(name)` to retrieve a component. References must point to definitions in the same document.

## Selecting a root {#component}

| Selection | Result |
| --- | --- |
| Name passed to `OpenApiProvider(name)` | Selects that component as root and retains the other components. A missing component raises `IllegalArgumentException` |
| No constructor argument and an `x-cobble-root` marker | Selects the component named by the marker |
| No selection and one component | Uses the only component as the root |
| No selection and several components | Retains the catalog and returns `null` from `getRootType()` |

## Extracting a component {#extract}

```java
Type orderId = OpenApiProvider.fromOpenApi(api, "OrderId");
```

`OpenApiProvider.fromOpenApi(document, name)` accepts JSON text or a parsed map and returns a `Type`. It reads only the selected component and definitions reachable through its local references. The resulting type can be attached to a new field.

## Document attributes {#metadata}

Use the `SchemaAttribute` constants in `OpenApiAttribute` to read the title, version and selected component from the `Schema`.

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

The value `1` comes from `info.version` and identifies the API version. The document uses OpenAPI `3.1.0`.

## Exporting a document {#export}

`encode` produces an OpenAPI 3.1.1 document with an empty `paths` object. Use `toOpenApi` for a document you can edit in memory.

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

## Exporting one component {#component-export}

To keep existing paths and operations, generate one component with `toComponent` and place it in the original document’s `components.schemas`.

```java
Object component = OpenApiProvider.toComponent("Order", order.getRootType());
```

## Method reference {#api}

### OpenApiProvider {#api-open-api-provider}

`net.hasor.cobble.schema.provider.openapi.OpenApiProvider`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `SchemaAttribute.getCodeKey()` | `—` | `String` |
| `SchemaAttribute.contains(AttributeBag)` | `owner` | `boolean` |
| `SchemaAttribute.get(AttributeBag)` | `owner` | `T` |
| `SchemaAttribute.set(AttributeBag, T)` | `owner, value` | `void` |
