---
slug: /guides/generics
sidebar_position: 4
title: "解析泛型参数"
description: "Cobble ResolvableType · 子类在继承声明中绑定了元素类型。先定位泛型父类，再用 getGeneric 读取第一个参数，无法解析时 resolve 可能返回 null。"
keywords: ["Cobble", "Java 17", "基础工具", "反射", "解析泛型参数", "cobble-lang", "ResolvableType", "forClass", "getSuperType", "getGeneric", "集合视图和嵌套类型", "TypeReference", "getRawType", "从成员推导类型", "forField"]
---

## 运行示例 {#example}

保存为 `src/main/java/GenericsDemo.java`。

```java
import java.util.ArrayList;
import net.hasor.cobble.reflect.resolvable.ResolvableType;

public class GenericsDemo {
    public static class Names extends ArrayList<String> {}

    public static void main(String[] args) throws Exception {
        var type = ResolvableType.forClass(Names.class).getSuperType();
        System.out.println(type.getGeneric(0).resolve().getName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=GenericsDemo
```

## 结果说明 {#result}

```text
java.lang.String
```

先定位泛型父类，再用 getGeneric 读取第一个参数，无法解析时 resolve 可能返回 null。

## 集合视图和嵌套类型 {#type-views}

这里 TypeReference 对嵌套泛型只得到 Object。改从字段声明恢复 Map 的类型参数，再沿值类型找到列表元素。

保存为 `src/main/java/TypeViews.java`。

```java
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.hasor.cobble.reflect.TypeReference;
import net.hasor.cobble.reflect.resolvable.ResolvableType;

public class TypeViews {
    public static void main(String[] args) throws Exception {
        var ref = new TypeReference<Map<String, List<Integer>>>() {};
        System.out.println(Arrays.asList(ref.getRawType(), ref.toString().contains("Integer")));
        var type = ResolvableType.forType(TypeViews.class.getField("index").getGenericType()).asMap();
        System.out.println(Arrays.asList(
                type.getRawClass(), type.hasGenerics(), type.getGenerics().length));
        System.out.println(Arrays.asList(type.getType().getTypeName(), type.getSource() != null));
        System.out.println(Arrays.asList(
                type.resolveGeneric(1, 0), Arrays.toString(type.resolveGenerics())));
        var list = type.getNested(2).asCollection();
        System.out.println(Arrays.asList(list.toClass(), list.resolveGeneric(0), list.toString()));
    }

    public Map<String, List<Integer>> index;
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TypeViews
```

```text
[class java.lang.Object, false]
[interface java.util.Map, true, 2]
[java.util.Map<java.lang.String, java.util.List<java.lang.Integer>>, true]
[class java.lang.Integer, [class java.lang.String, interface java.util.List]]
[interface java.util.Collection, class java.lang.Integer, java.util.Collection<java.lang.Integer>]
```

## 从成员推导类型 {#member-types}

分别从字段、构造参数、方法参数和返回值恢复类型。`isAssignableFrom` 的调用方表示目标类型，参数表示来源类型。`ArrayList` 实例可以赋给 `List` 变量，判断结果为 `true`。

保存为 `src/main/java/MemberTypes.java`。

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.reflect.resolvable.ResolvableType;

public class MemberTypes {
    public static void main(String[] args) throws Exception {
        var c = MemberTypes.class;
        var method = c.getMethod("load", List.class);
        var f = ResolvableType.forField(c.getField("items"));
        System.out.println(Arrays.asList(
                f.resolveGeneric(0), ResolvableType.forConstructorParameter(c.getConstructor(List.class),
                0).resolveGeneric(0)));
        System.out.println(Arrays.asList(
                ResolvableType.forMethodParameter(method, 0).resolveGeneric(0),
                ResolvableType.forMethodReturnType(method).toClass()));
        var list = ResolvableType.forClassWithGenerics(ArrayList.class, String.class);
        System.out.println(Arrays.asList(
                list.as(List.class).resolveGeneric(0), list.getInterfaces().length > 0));
        System.out.println(ResolvableType.forRawClass(List.class).isAssignableFrom(ArrayList.class));
        var array = ResolvableType.forArrayComponent(f);
        System.out.println(Arrays.asList(array.isArray(), array.getComponentType().equals(f)));
        System.out.println(f.hashCode() == ResolvableType.forField(c.getField("items")).hashCode());
        ResolvableType.clearCache();
    }

    public List<String> items;
    public MemberTypes(List<String> values) { items = values; }
    public int load(List<Long> ids) { return ids.size(); }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MemberTypes
```

```text
[class java.lang.String, class java.lang.String]
[class java.lang.Long, int]
[class java.lang.String, true]
true
[true, true]
true
```

## 方法参考 {#api}

### 类型来源 {#api-type-sources}

从字段、参数、构造器或方法返回类型构造解析上下文。仅使用原始 Class 时，声明中的泛型实参可能已经丢失。

<details>
<summary>ResolvableType 的 22 个方法签名</summary>

`net.hasor.cobble.reflect.resolvable.ResolvableType`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ResolvableType.forArrayComponent(ResolvableType)` | `componentType` | `ResolvableType` |
| `ResolvableType.forClass(Class<?>)` | `clazz` | `ResolvableType` |
| `ResolvableType.forClass(Class<?>, Class<?>)` | `baseType, implementationClass` | `ResolvableType` |
| `ResolvableType.forClassWithGenerics(Class<?>, Class<?>...)` | `clazz, generics` | `ResolvableType` |
| `ResolvableType.forClassWithGenerics(Class<?>, ResolvableType...)` | `clazz, generics` | `ResolvableType` |
| `ResolvableType.forConstructorParameter(Constructor<?>, int)` | `constructor, parameterIndex` | `ResolvableType` |
| `ResolvableType.forConstructorParameter(Constructor<?>, int, Class<?>)` | `constructor, parameterIndex, implementationClass` | `ResolvableType` |
| `ResolvableType.forField(Field)` | `field` | `ResolvableType` |
| `ResolvableType.forField(Field, Class<?>)` | `field, implementationClass` | `ResolvableType` |
| `ResolvableType.forField(Field, ResolvableType)` | `field, implementationType` | `ResolvableType` |
| `ResolvableType.forField(Field, int)` | `field, nestingLevel` | `ResolvableType` |
| `ResolvableType.forField(Field, int, Class<?>)` | `field, nestingLevel, implementationClass` | `ResolvableType` |
| `ResolvableType.forMethodParameter(MethodParameter)` | `methodParameter` | `ResolvableType` |
| `ResolvableType.forMethodParameter(Method, int)` | `method, parameterIndex` | `ResolvableType` |
| `ResolvableType.forMethodParameter(MethodParameter, ResolvableType)` | `methodParameter, implementationType` | `ResolvableType` |
| `ResolvableType.forMethodParameter(MethodParameter, Type)` | `methodParameter, targetType` | `ResolvableType` |
| `ResolvableType.forMethodParameter(Method, int, Class<?>)` | `method, parameterIndex, implementationClass` | `ResolvableType` |
| `ResolvableType.forMethodReturnType(Method)` | `method` | `ResolvableType` |
| `ResolvableType.forMethodReturnType(Method, Class<?>)` | `method, implementationClass` | `ResolvableType` |
| `ResolvableType.forRawClass(Class<?>)` | `clazz` | `ResolvableType` |
| `ResolvableType.forType(Type)` | `type` | `ResolvableType` |
| `ResolvableType.forType(Type, ResolvableType)` | `type, owner` | `ResolvableType` |

</details>

`net.hasor.cobble.reflect.TypeReference`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `TypeReference.getRawType()` | — | `Class<?>` |
| `TypeReference.toString()` | — | `String` |

### 沿类型层次解析 {#api-resolving-the-hierarchy}

先用 as 或 getSuperType 定位声明类型，再按下标取泛型参数。resolve 的空结果表示无法确定具体类。

<details>
<summary>ResolvableType 的 27 个方法签名</summary>

`net.hasor.cobble.reflect.resolvable.ResolvableType`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ResolvableType.as(Class<?>)` | `type` | `ResolvableType` |
| `ResolvableType.asCollection()` | — | `ResolvableType` |
| `ResolvableType.asMap()` | — | `ResolvableType` |
| `ResolvableType.clearCache()` | — | `void` |
| `ResolvableType.equals(Object)` | `other` | `boolean` |
| `ResolvableType.getComponentType()` | — | `ResolvableType` |
| `ResolvableType.getGeneric(int...)` | `indexes` | `ResolvableType` |
| `ResolvableType.getGenerics()` | — | `ResolvableType[]` |
| `ResolvableType.getInterfaces()` | — | `ResolvableType[]` |
| `ResolvableType.getNested(int)` | `nestingLevel` | `ResolvableType` |
| `ResolvableType.getNested(int, Map<Integer, Integer>)` | `nestingLevel, typeIndexesPerLevel` | `ResolvableType` |
| `ResolvableType.getRawClass()` | — | `Class<?>` |
| `ResolvableType.getSource()` | — | `Object` |
| `ResolvableType.getSuperType()` | — | `ResolvableType` |
| `ResolvableType.getType()` | — | `Type` |
| `ResolvableType.hasGenerics()` | — | `boolean` |
| `ResolvableType.hashCode()` | — | `int` |
| `ResolvableType.isArray()` | — | `boolean` |
| `ResolvableType.isAssignableFrom(Class<?>)` | `other` | `boolean` |
| `ResolvableType.isAssignableFrom(ResolvableType)` | `other` | `boolean` |
| `ResolvableType.resolve()` | — | `Class<?>` |
| `ResolvableType.resolve(Class<?>)` | `fallback` | `Class<?>` |
| `ResolvableType.resolveGeneric(int...)` | `indexes` | `Class<?>` |
| `ResolvableType.resolveGenerics()` | — | `Class<?>[]` |
| `ResolvableType.resolveGenerics(Class<?>)` | `fallback` | `Class<?>[]` |
| `ResolvableType.toClass()` | — | `Class<?>` |
| `ResolvableType.toString()` | — | `String` |

</details>

## 延伸阅读 {#related}

- [查询继承关系](class-inspection.md)
- [读取注解](annotations.md)
- [调用构造器](members.md)
