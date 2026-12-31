---
slug: /guides/schema-bean
sidebar_position: 2
title: "Modeling from Java types"
description: "Derive models from Java types and methods, map JSR constraints and customize property, method and enum metadata with BeanMetadataResolver."
keywords: ["Cobble", "Java 17", "cobble-schema", "Modeling from Java types", "BeanProvider", "BeanSemantics.Options", "BeanMetadataResolver", "BeanProperty", "JSR 380"]
---

Pass `Order.class` to `BeanProvider.of` to derive the order type without constructing an order.

## Order classes {#example}

```java
public static class Order {
    public Object orderNo;
    public List<OrderItem> items;
    public Status status;
    @Deprecated
    public String legacyNo;
}

public static class OrderItem {
    public int quantity;
}

public enum Status { OPEN, PAID }
```

`List<OrderItem>` preserves the element type. The path `items[].quantity` points to the quantity in an order item. The `Object` declaration allows any type for `orderNo` by default.

## Deriving a type {#result-type}

```java
Type order = BeanProvider.of(Order.class);
Schema schema = new Schema("Shop");
schema.setRootType(order);
System.out.println(schema.getProperty("items[].quantity").getName());
```

```text
quantity
```

The result is a `net.hasor.cobble.schema.struct.Type`. You can also register it by name with `schema.addType("Order", order)`.

## Reusing a type {#reuse}

`BeanProvider` returns a frozen type. To require an order on each shipment, reuse the order type and mark the new field as required.

```java
Structure shipment = new Structure("Shipment");
Property linkedOrder = shipment.addProperty("order", order);
linkedOrder.setRequired(true);
System.out.println(order.isFrozen());
System.out.println(linkedOrder.isRequired());
```

```text
true
true
```

## Reflection inputs {#inputs}

To derive just the list, pass the reflected `items` field. Passing `List.class` alone loses the `OrderItem` type argument.

```java
Type items = BeanProvider.of(Order.class.getDeclaredField("items"));
System.out.println(items instanceof ArrayType);
```

```text
true
```

| Input | Method | Information read |
| --- | --- | --- |
| `java.lang.reflect.Type` | `BeanProvider.of(type)` | Class, type arguments, inheritance, arrays, nested objects and recursive references |
| `java.lang.reflect.Field` | `BeanProvider.of(field)` | Generic field type, description and constraints |
| `java.lang.reflect.Parameter` | `BeanProvider.of(parameter)` | Generic parameter type, description and constraints |
| `java.lang.reflect.Method` | `BeanProvider.ofReturnType(method)` | Return type, type arguments and return value constraints |
| `java.lang.reflect.Method` | `BeanProvider.ofMethod(method)` | A `Function` with the method name, parameter list and return type |

## Modeling methods {#return-type}

`BeanProvider.ofMethod` retains the full method declaration. Use `ofReturnType` for the return type alone. A `void` return maps to the JSON Schema type `null`.

The built-in resolver maps supported `javax.validation` and `jakarta.validation` constraints to the model. This example uses [`javax.validation.constraints.Size`](../index.md#jsr380). The method constraint requires at least one order number. The element constraint requires each number to have at least two characters.

```java
interface OrderQuery {
    Order find(String orderNo);

    @Size(min = 1)
    List<@Size(min = 2) String> orderNumbers();
}

Method find = OrderQuery.class.getMethod("find", String.class);
Function query = BeanProvider.ofMethod(find);
Type numbers = BeanProvider.ofReturnType(OrderQuery.class.getMethod("orderNumbers"));
Map<String, Object> definition = JsonSchemaProvider.toMap(numbers);
System.out.println(query.getName());
System.out.println(definition.get("minItems"));
System.out.println(((Map<?, ?>) definition.get("items")).get("minLength"));
```

```text
find
1
2
```

## Modeling options {#options}

Each input has an overload accepting `BeanSemantics.Options`. `Options.defaults()` prefers getters, disables numeric range inference and enables validation annotation mapping.

| Option | Effect |
| --- | --- |
| `AccessorPolicy.GETTER_FIRST` | Give getters priority when discovering readable properties |
| `AccessorPolicy.FIELDS_ONLY` | Determine members from fields |
| `deriveRanges` | Infer range constraints for supported Java numeric types |
| `mapValidationAnnotations` | Map supported validation annotations to model constraints |

`withoutValidationAnnotations()` removes only the built-in JSR resolver. Custom resolvers remain active. This option avoids duplicate checks when [Bean Validation validates the original object](../validation/jsr380.md).

```java
BeanSemantics.Options fields = new BeanSemantics.Options(
        BeanSemantics.AccessorPolicy.FIELDS_ONLY, false);
System.out.println(fields.policy());
System.out.println(fields.deriveRanges());
System.out.println(fields.withoutValidationAnnotations().mapValidationAnnotations());
```

```text
FIELDS_ONLY
false
false
```

## Metadata resolution {#annotations}

`BeanMetadataResolver` maps application conventions or annotations to the model. Implement all eight methods. Each call to `addResolver` returns new options. Resolvers run in registration order.

| Callback | Purpose |
| --- | --- |
| `resolveName` | Choose a class, method or parameter name |
| `resolveAccess` | Set the external property name, Java type and access before modeling |
| `resolveType` | Describe or constrain a class, standalone field, parameter, method return value or nested type |
| `resolveProperty` | Set a property description, required flag, default and constraints |
| `resolveStructure` | Customize a structure after declaring its properties |
| `resolveParameter` | Set a method parameter’s description, default and constraints |
| `resolveFunction` | Customize the method once the parameters and return type are known |
| `resolveEnum` | Keep an enum element or replace its name and external value |

This example exposes `orderNo` as a required string named `order_no` and writes order states in lowercase. The application also chooses to hide properties marked `@Deprecated`.

<details>
<summary>Order metadata resolver</summary>

`Type` and `Function` belong to `net.hasor.cobble.schema.struct`. `Parameter` and `EnumElement` belong to its `types` subpackage. The full name `java.lang.reflect.Parameter` identifies the reflection parameter.

```java
class OrderMetadata implements BeanMetadataResolver {
    private final Method find;

    OrderMetadata(Method find) {
        this.find = find;
    }

    @Override
    public String resolveName(AnnotatedElement source, String name) {
        if (source instanceof java.lang.reflect.Parameter p && p.getDeclaringExecutable().equals(find)) {
            return "order_no";
        }
        return name;
    }

    @Override
    public void resolveAccess(BeanProperty property) {
        if (property.hasAnnotation(Deprecated.class)) {
            property.setAccess(BeanProperty.Access.IGNORE);
        } else if (property.getComponent() != null) {
            property.setAccess(BeanProperty.Access.READ_ONLY);
        } else if (property.getOwner() == Order.class && property.getJavaName().equals("orderNo")) {
            property.setName("order_no");
            property.setType(String.class);
        }
    }

    @Override
    public void resolveType(AnnotatedElement source, Type target) {
        if (find.equals(source)) {
            target.setDescription("Matching order");
        }
    }

    @Override
    public void resolveProperty(BeanProperty source, Property target) {
        if (source.getOwner() == Order.class && source.getName().equals("order_no")) {
            target.setDescription("Order number");
            target.setRequired(true);
        }
    }

    @Override
    public void resolveStructure(Class<?> source, Structure target) {
        if (source == Order.class) {
            target.setDescription("Sales order");
        }
    }

    @Override
    public void resolveParameter(java.lang.reflect.Parameter source, Parameter target) {
        if (source.getDeclaringExecutable().equals(find)) {
            target.setDescription("Order number");
        }
    }

    @Override
    public void resolveFunction(Method source, Function target) {
        if (find.equals(source)) {
            target.setDescription("Find an order");
        }
    }

    @Override
    public EnumElement resolveEnum(Field source, EnumElement target) {
        if (source.getDeclaringClass() == Status.class) {
            return new EnumElement(target.getName(), source.getName().toLowerCase(Locale.ROOT));
        }
        return target;
    }
}
```

</details>

`BeanProperty` represents one Java property. `hasAnnotation` checks its field, accessors, record component and inherited declarations. Only `resolveAccess` can change the mapping. Once a resolver sets `IGNORE`, later resolvers cannot restore the property.

`options.properties(Order.class)` indexes properties by external name. `getJavaName()` keeps the Java name. `setType` selects a Java type for modeling and assignment. `isTypeOverridden()` reports whether a resolver supplied the type. Descriptions can be exported to [JSON Schema](jsonschema.md) and [OpenAPI components](openapi.md).

```java
BeanSemantics.Options options = BeanSemantics.Options.defaults().addResolver(new OrderMetadata(find));
BeanProperty number = options.properties(Order.class).get("order_no");
System.out.println(number.getJavaName() + " " + number.getType().getTypeName());
System.out.println(number.getAccess());

Schema sales = new Schema("Sales");
sales.setRootType(BeanProvider.of(Order.class, options));
System.out.println(sales.getProperty("order_no").isRequired());
Function lookup = BeanProvider.ofMethod(find, options);
System.out.println(lookup.getDescription());
System.out.println(lookup.getType().getParameters().get(0).getName());
```

```text
orderNo java.lang.String
READ_WRITE
true
Find an order
order_no
```

## Sharing read and write rules {#mapping}

Pass the same options when [reading a bean](../traversal/bean-input.md) and [writing a bean](../processing/bean-output.md). `READ_ONLY` allows reads and `WRITE_ONLY` allows writes. With `READ_WRITE`, the bean still needs a readable or writable member for the corresponding operation.

`enumValue` maps a constant to its external value. `enumConstant` looks up a constant by this value. External values can be strings, numbers or booleans. Each enum must have unique names and unique values.

```java
Order input = new Order();
input.orderNo = "A12";
input.legacyNo = "old";
input.status = Status.PAID;
DataTree tree = BeanTraverser.of(sales, options).visit(input).output();
Map<?, ?> data = (Map<?, ?>) tree.root();
System.out.println(data.get("order_no") + " " + data.get("status"));
System.out.println(data.containsKey("legacyNo"));

Order copy = tree.to(new JavaTarget<>(Order.class, options));
System.out.println(copy.orderNo + " " + copy.status);
```

```text
A12 paid
false
A12 PAID
```

## Method reference {#api}

### BeanProvider {#api-bean-provider}

`net.hasor.cobble.schema.provider.bean.BeanProvider`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanProvider.of(Type)` | `type` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Type, BeanSemantics.Options)` | `type, options` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Parameter)` | `parameter` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Parameter, BeanSemantics.Options)` | `parameter, options` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Field)` | `field` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.of(Field, BeanSemantics.Options)` | `field, options` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.ofReturnType(Method)` | `method` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.ofReturnType(Method, BeanSemantics.Options)` | `method, options` | `net.hasor.cobble.schema.struct.Type` |
| `BeanProvider.ofMethod(Method)` | `method` | `Function` |
| `BeanProvider.ofMethod(Method, BeanSemantics.Options)` | `method, options` | `Function` |

### BeanSemantics.Options {#api-bean-semantics-options}

`net.hasor.cobble.schema.provider.bean.BeanSemantics.Options`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanSemantics.Options.policy()` | `—` | `AccessorPolicy` |
| `BeanSemantics.Options.deriveRanges()` | `—` | `boolean` |
| `BeanSemantics.Options.mapValidationAnnotations()` | `—` | `boolean` |
| `BeanSemantics.Options.withoutValidationAnnotations()` | `—` | `Options` |
| `BeanSemantics.Options.fieldsOnly()` | `—` | `boolean` |
| `BeanSemantics.Options.defaults()` | `—` | `Options` |
| `BeanSemantics.Options.addResolver(BeanMetadataResolver)` | `resolver` | `Options` |
| `BeanSemantics.Options.properties(Class<?>)` | `beanType` | `Map<String, BeanProperty>` |
| `BeanSemantics.Options.enumValue(Enum<?>)` | `value` | `Object` |
| `BeanSemantics.Options.enumConstant(Class<?>, Object)` | `type, value` | `Enum<?>` |

### BeanMetadataResolver {#api-bean-metadata-resolver}

`net.hasor.cobble.schema.provider.bean.BeanMetadataResolver`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanMetadataResolver.resolveName(AnnotatedElement, String)` | `source, name` | `String` |
| `BeanMetadataResolver.resolveAccess(BeanProperty)` | `property` | `void` |
| `BeanMetadataResolver.resolveType(AnnotatedElement, Type)` | `source, target` | `void` |
| `BeanMetadataResolver.resolveProperty(BeanProperty, Property)` | `source, target` | `void` |
| `BeanMetadataResolver.resolveStructure(Class<?>, Structure)` | `source, target` | `void` |
| `BeanMetadataResolver.resolveParameter(java.lang.reflect.Parameter, Parameter)` | `source, target` | `void` |
| `BeanMetadataResolver.resolveFunction(Method, Function)` | `source, target` | `void` |
| `BeanMetadataResolver.resolveEnum(Field, EnumElement)` | `source, target` | `EnumElement` |

### BeanProperty {#api-bean-property}

`net.hasor.cobble.schema.provider.bean.BeanProperty`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `BeanProperty.getJavaName()` | `—` | `String` |
| `BeanProperty.getName()` | `—` | `String` |
| `BeanProperty.setName(String)` | `name` | `void` |
| `BeanProperty.getType()` | `—` | `Type` |
| `BeanProperty.setType(Type)` | `type` | `void` |
| `BeanProperty.isTypeOverridden()` | `—` | `boolean` |
| `BeanProperty.getField()` | `—` | `Field` |
| `BeanProperty.getGetter()` | `—` | `Method` |
| `BeanProperty.getSetter()` | `—` | `Method` |
| `BeanProperty.getComponent()` | `—` | `RecordComponent` |
| `BeanProperty.getOwner()` | `—` | `Class<?>` |
| `BeanProperty.getAccess()` | `—` | `Access` |
| `BeanProperty.setAccess(Access)` | `access` | `void` |
| `BeanProperty.isReadable()` | `—` | `boolean` |
| `BeanProperty.isWritable()` | `—` | `boolean` |
| `BeanProperty.hasAnnotation(Class<? extends Annotation>)` | `annotation` | `boolean` |
