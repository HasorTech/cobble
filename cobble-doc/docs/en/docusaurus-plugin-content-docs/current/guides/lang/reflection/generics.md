---
slug: /guides/generics
sidebar_position: 4
title: "Resolve generic types · ResolvableType"
sidebar_label: "Resolve generic types"
description: "The subclass binds its element type in the extends clause. Inspect the generic superclass before selecting its first argument. An unresolved type may yield null."
keywords: ["Cobble", "Java 17", "Basic utilities", "Reflection", "Resolve generic types", "cobble-lang", "ResolvableType", "forClass", "getSuperType", "getGeneric", "Collection views and nested types", "TypeReference", "getRawType", "Resolving member types", "forField"]
---

## Run the example {#example}

Save the class as `src/main/java/GenericsDemo.java`.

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

## Reading the result {#result}

```text
java.lang.String
```

Inspect the generic superclass before selecting its first argument. An unresolved type may yield null.

## Collection views and nested types {#type-views}

Here TypeReference resolves the nested parameter to Object. Read the field declaration to recover the map arguments and follow the value type to its list element.

Save as `src/main/java/TypeViews.java`.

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

## Resolving member types {#member-types}

Resolve field, constructor, method parameter and return types separately. The receiver of `isAssignableFrom` is the destination type. Its argument is the source type. An `ArrayList` can be assigned to a `List` variable, so the method returns `true`.

Save as `src/main/java/MemberTypes.java`.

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

## Method reference {#api}

### Type sources {#api-type-sources}

Build context from a field, parameter, constructor or return value. A raw Class alone may no longer carry the declared type arguments.

<details>
<summary>ResolvableType · 22 signatures</summary>

`net.hasor.cobble.reflect.resolvable.ResolvableType`

| Signature | Parameters | Returns |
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

| Signature | Parameters | Returns |
| --- | --- | --- |
| `TypeReference.getRawType()` | — | `Class<?>` |
| `TypeReference.toString()` | — | `String` |

### Resolving the hierarchy {#api-resolving-the-hierarchy}

Navigate to the declaration with as or getSuperType before selecting a generic argument. A null resolution means the concrete class is unknown.

<details>
<summary>ResolvableType · 27 signatures</summary>

`net.hasor.cobble.reflect.resolvable.ResolvableType`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Inspect inheritance](class-inspection.md)
- [Read annotations](annotations.md)
- [Invoke a constructor](members.md)
