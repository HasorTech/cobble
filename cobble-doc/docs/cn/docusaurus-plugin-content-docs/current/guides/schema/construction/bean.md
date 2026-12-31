---
slug: /guides/schema-bean
sidebar_position: 2
title: "反射建模"
description: "从 Java 类型和方法提取模型，映射 JSR 约束，用 BeanMetadataResolver 自定义属性、方法和枚举的元数据。"
keywords: ["Cobble", "Java 17", "cobble-schema", "Java 类型建模", "BeanProvider", "BeanSemantics.Options", "BeanMetadataResolver", "BeanProperty", "JSR 380"]
---

已有订单类时，把 `Order.class` 传给 `BeanProvider.of` 就能得到订单类型，无需创建订单实例。

## 订单类 {#example}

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

`List<OrderItem>` 保留了元素类型，路径 `items[].quantity` 指向明细数量。`orderNo` 声明为 `Object`，默认允许任意类型。

## 提取类型 {#result-type}

```java
Type order = BeanProvider.of(Order.class);
Schema schema = new Schema("Shop");
schema.setRootType(order);
System.out.println(schema.getProperty("items[].quantity").getName());
```

```text
quantity
```

这里的 `Type` 是 `net.hasor.cobble.schema.struct.Type`。也可以用 `schema.addType("Order", order)` 按名称登记。

## 复用类型 {#reuse}

`BeanProvider` 返回的类型已冻结。要在发货单中引用订单，并要求每张发货单都带有订单，只需在新字段上声明必填。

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

## 反射入口 {#inputs}

只需要明细列表时，传入 `items` 的反射字段。直接传 `List.class` 会丢失 `OrderItem` 这个类型实参。

```java
Type items = BeanProvider.of(Order.class.getDeclaredField("items"));
System.out.println(items instanceof ArrayType);
```

```text
true
```

| 输入 | 建模方法 | 读取的信息 |
| --- | --- | --- |
| `java.lang.reflect.Type` | `BeanProvider.of(type)` | 类、泛型实参、继承关系、数组、嵌套对象和递归引用 |
| `java.lang.reflect.Field` | `BeanProvider.of(field)` | 字段的泛型类型、说明和约束 |
| `java.lang.reflect.Parameter` | `BeanProvider.of(parameter)` | 参数的泛型类型、说明和约束 |
| `java.lang.reflect.Method` | `BeanProvider.ofReturnType(method)` | 返回类型、泛型实参和返回值约束 |
| `java.lang.reflect.Method` | `BeanProvider.ofMethod(method)` | 方法名、参数列表和返回类型，结果为 `Function` |

## 方法建模 {#return-type}

`BeanProvider.ofMethod` 保留完整的方法声明。只需要返回类型时，使用 `ofReturnType`。`void` 映射为 JSON Schema 的 `null` 类型。

内置解析器将 `javax.validation` 和 `jakarta.validation` 中支持的约束映射到模型。示例使用 [`javax.validation.constraints.Size`](../index.md#jsr380)。方法上的约束要求至少返回一个订单号，元素上的约束要求每个订单号至少两个字符。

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

## 建模选项 {#options}

每种输入都有接收 `BeanSemantics.Options` 的重载。`Options.defaults()` 默认优先使用 getter，关闭数值范围推导，开启校验注解映射。

| 选项 | 作用 |
| --- | --- |
| `AccessorPolicy.GETTER_FIRST` | 优先按 getter 确定可读属性 |
| `AccessorPolicy.FIELDS_ONLY` | 按字段确定成员 |
| `deriveRanges` | 是否为支持的 Java 数值类型推导范围约束 |
| `mapValidationAnnotations` | 是否把支持的校验注解映射为模型约束 |

`withoutValidationAnnotations()` 只移除内置 JSR 解析器，保留已注册的自定义解析器。使用 [Bean Validation 校验原始对象](../validation/jsr380.md)时，可用该选项避免重复校验。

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

## 元数据解析 {#annotations}

`BeanMetadataResolver` 把应用的约定或注解映射到模型。接口的八个方法都需要实现。`addResolver` 返回新配置，多个解析器按注册顺序执行。

| 回调 | 用途 |
| --- | --- |
| `resolveName` | 确定类、方法或参数名 |
| `resolveAccess` | 在建模前设置属性的外部名称、Java 类型和访问权限 |
| `resolveType` | 补充类、独立字段、参数、方法返回值或嵌套类型的说明和约束 |
| `resolveProperty` | 为对象属性设置说明、必填、默认值和约束 |
| `resolveStructure` | 在属性声明完成后补充对象结构信息 |
| `resolveParameter` | 为方法参数设置说明、默认值和约束 |
| `resolveFunction` | 在参数和返回类型确定后补充方法信息 |
| `resolveEnum` | 返回原枚举项，或替换其名称和对外取值 |

示例将 `orderNo` 映射为必填字符串 `order_no`，隐藏标有 `@Deprecated` 的属性，将订单状态输出为小写。排除旧属性是本例的应用约定。

<details>
<summary>订单元数据解析器</summary>

`Type` 和 `Function` 来自 `net.hasor.cobble.schema.struct`，`Parameter` 和 `EnumElement` 来自其 `types` 子包。反射参数使用全名 `java.lang.reflect.Parameter`。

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

`BeanProperty` 表示一个 Java 属性。`hasAnnotation` 同时检查字段、访问方法、记录组件和继承的声明。属性映射只能在 `resolveAccess` 中修改。`IGNORE` 排除整个属性，后续解析器无法恢复它。

`options.properties(Order.class)` 按外部名称索引属性，`getJavaName()` 保留 Java 名称。`setType` 指定建模和写入时使用的 Java 类型，`isTypeOverridden()` 标识类型是否由解析器指定。模型说明可随 [JSON Schema](jsonschema.md) 或 [OpenAPI 组件](openapi.md)导出。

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

## 复用读写规则 {#mapping}

[读取对象](../traversal/bean-input.md)和[写入对象](../processing/bean-output.md)时传入同一份配置。`READ_ONLY` 只允许读取，`WRITE_ONLY` 只允许写入。`READ_WRITE` 仍要求对象本身提供对应的读写入口。

`enumValue` 将枚举常量转换为外部值，`enumConstant` 根据外部值查找常量。外部值可以是字符串、数字或布尔值，同一枚举内的名称和值必须各自唯一。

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

## 方法参考 {#api}

### BeanProvider {#api-bean-provider}

`net.hasor.cobble.schema.provider.bean.BeanProvider`

| 方法签名 | 参数名 | 返回类型 |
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

| 方法签名 | 参数名 | 返回类型 |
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

| 方法签名 | 参数名 | 返回类型 |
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

| 方法签名 | 参数名 | 返回类型 |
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
