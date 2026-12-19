---
slug: /guides/annotations
sidebar_position: 5
title: "Read annotations · Annotations"
sidebar_label: "Read annotations"
description: "Read class, field and method annotations with Annotations. Compare scalar and array values, resolve nested metadata and merge member indexes."
keywords: ["Cobble", "Java 17", "Basic utilities", "Reflection", "Read annotations", "cobble-lang", "Annotations", "ofClass", "getAnnotation", "getString", "getFieldAnnotation", "Scalar and array attributes", "Annotation", "putData", "Nested annotations and type attributes", "Indexing and merging members"]
---

## Run the example {#example}

Save the class as `src/main/java/AnnotationsDemo.java`.

```java
import net.hasor.cobble.reflect.Annotations;

public class AnnotationsDemo {
    @Deprecated(since = "2") public static class Legacy {
        @Deprecated public int id;
    }

    public static void main(String[] args) throws Exception {
        var info = Annotations.ofClass(Legacy.class);
        System.out.println(info.getAnnotation(Deprecated.class).getString("since"));
        System.out.println(info.getFieldAnnotation("id", Deprecated.class) != null);
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=AnnotationsDemo
```

## Reading the result {#result}

```text
2
true
```

Query the class-level since value separately from the field marker and supply the exact field name.

## Scalar and array attributes {#scalar-attributes}

Store typed attributes and compare scalar and list access. Append a second integer to inspect ordering under one key.

Save as `src/main/java/ScalarAttributes.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.reflect.Annotation;

public class ScalarAttributes {
    public static void main(String[] args) throws Exception {
        var a = Annotation.create();
        a.putData("boolean", true);
        a.putData("byte", (byte) 1);
        a.putData("short", (short) 2);
        a.putData("int", 3);
        a.putData("long", 4L);
        a.putData("float", 1.5f);
        a.putData("double", 2.5d);
        a.putData("char", 'X');
        a.putData("int", 5);
        System.out.println(Arrays.asList(a.getBoolean("boolean"), a.getBooleanArray("boolean")));
        System.out.println(Arrays.asList(a.getByte("byte"), a.getByteArray("byte")));
        System.out.println(Arrays.asList(a.getShort("short"), a.getShortArray("short")));
        System.out.println(Arrays.asList(a.getInt("int"), a.getIntArray("int")));
        System.out.println(Arrays.asList(a.getLong("long"), a.getLongArray("long")));
        System.out.println(Arrays.asList(a.getFloat("float"), a.getFloatArray("float")));
        System.out.println(Arrays.asList(a.getDouble("double"), a.getDoubleArray("double")));
        System.out.println(Arrays.asList(a.getChar("char"), a.getCharArray("char")));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ScalarAttributes
```

```text
[true, [true]]
[1, [1]]
[2, [2]]
[3, [3, 5]]
[4, [4]]
[1.5, [1.5]]
[2.5, [2.5]]
[X, [X]]
```

## Nested annotations and type attributes {#nested-attributes}

Store an enum, a class and a nested annotation. Supply the possible enum constants when reading, then follow a key into the nested value.

Save as `src/main/java/NestedAttributes.java`.

```java
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import net.hasor.cobble.reflect.Annotation;

public class NestedAttributes {
    public static void main(String[] args) throws Exception {
        var a = Annotation.create();
        var child = Annotation.create();
        child.putData("id", 7);
        a.putData("item", child);
        a.putData("class", String.class);
        a.putData("unit", TimeUnit.SECONDS);
        a.putData("tag", "a");
        a.putData("tag", "b");
        System.out.println(Arrays.asList(
                a.getStringArray("tag"), a.getClass("class"), a.getClassArray("class")));
        System.out.println(Arrays.asList(
                a.getEnum("unit", TimeUnit.values()), a.getEnumArray("unit", TimeUnit.values())));
        System.out.println(Arrays.asList(
                a.getAnnotation("item").getInt("id"), a.getAnnotationArray("item").size()));
        System.out.println(Annotation.empty().getInt("missing", -1));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=NestedAttributes
```

```text
[[a, b], class java.lang.String, [class java.lang.String]]
[SECONDS, [SECONDS]]
[7, 1]
-1
```

## Indexing and merging members {#member-metadata}

Parameter types disambiguate overloaded method keys. Build type, field and method indexes and merge with hierarchy metadata.

Save as `src/main/java/MemberMetadata.java`.

```java
import java.util.Arrays;
import net.hasor.cobble.reflect.Annotation;
import net.hasor.cobble.reflect.Annotations;

public class MemberMetadata {
    public static void main(String[] args) throws Exception {
        var info = Annotations.create();
        var member = Annotations.create();
        String tag = Deprecated.class.getName();
        member.putTypeData(tag, Annotation.create());
        info.putFieldData("id", member);
        String key = Annotations.toMethodName("find", String.class);
        info.putMethodData(key, member);
        var m = MemberMetadata.class.getMethod("find", String.class);
        System.out.println(Arrays.asList(key, Annotations.toConstructorName(String.class)));
        System.out.println(Arrays.asList(
                info.getField("id").getAnnotations(tag).size(), info.getFieldAnnotations("id", tag).size()));
        System.out.println(Arrays.asList(
                info.getMethod(m).getAnnotations(tag).size(), info.getMethodAnnotation(m, tag) != null));
        System.out.println(info.getMethodAnnotations(m, tag).size());
        var all = Annotations.merge(Annotations.empty(), info, Annotations.ofClassHierarchy(MemberMetadata.class));
        System.out.println(all.getFieldAnnotations("id", tag).size());
    }

    public static String find(String id) { return id; }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MemberMetadata
```

```text
[find(Ljava/lang/String;), (Ljava/lang/String;)]
[1, 1]
[1, true]
1
1
```

## Method reference {#api}

### Reading attribute values {#api-reading-attribute-values}

Match scalar and array accessors to declared attributes. Use annotation accessors for nested values and dedicated methods for enums and classes.

<details>
<summary>Annotation · 59 signatures</summary>

`net.hasor.cobble.reflect.Annotation`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Annotation.create()` | — | `Annotation` |
| `Annotation.empty()` | — | `Annotation` |
| `Annotation.getAnnotation(Class<?>)` | `name` | `Annotation` |
| `Annotation.getAnnotation(String)` | `name` | `Annotation` |
| `Annotation.getAnnotationArray(Class<?>)` | `name` | `List<Annotation>` |
| `Annotation.getAnnotationArray(String)` | `name` | `List<Annotation>` |
| `Annotation.getBoolean(String)` | `name` | `boolean` |
| `Annotation.getBoolean(String, boolean)` | `name, defaultValue` | `boolean` |
| `Annotation.getBooleanArray(String)` | `name` | `List<Boolean>` |
| `Annotation.getByte(String)` | `name` | `byte` |
| `Annotation.getByte(String, byte)` | `name, defaultValue` | `byte` |
| `Annotation.getByteArray(String)` | `name` | `List<Byte>` |
| `Annotation.getChar(String)` | `name` | `char` |
| `Annotation.getChar(String, char)` | `name, defaultValue` | `char` |
| `Annotation.getCharArray(String)` | `name` | `List<Character>` |
| `Annotation.getClass(String)` | `name` | `Class<?>` |
| `Annotation.getClass(String, ClassLoader)` | `name, classLoader` | `Class<?>` |
| `Annotation.getClass(String, boolean)` | `name, initialize` | `Class<?>` |
| `Annotation.getClass(String, ClassLoader, boolean)` | `name, classLoader, initialize` | `Class<?>` |
| `Annotation.getClassArray(String)` | `name` | `List<Class<?>>` |
| `Annotation.getClassArray(String, ClassLoader)` | `name, classLoader` | `List<Class<?>>` |
| `Annotation.getClassArray(String, boolean)` | `name, initialize` | `List<Class<?>>` |
| `Annotation.getClassArray(String, ClassLoader, boolean)` | `name, classLoader, initialize` | `List<Class<?>>` |
| `Annotation.getDouble(String)` | `name` | `double` |
| `Annotation.getDouble(String, double)` | `name, defaultValue` | `double` |
| `Annotation.getDoubleArray(String)` | `name` | `List<Double>` |
| `Annotation.getEnum(String, Enum<?>[])` | `name, values` | `Enum<?>` |
| `Annotation.getEnum(String, Enum<?>[], Enum<?>)` | `name, values, defaultValue` | `Enum<?>` |
| `Annotation.getEnum(String, Enum<?>[], Function<String, Enum<?>>)` | `name, values, passer` | `Enum<?>` |
| `Annotation.getEnum(String, Enum<?>[], Enum<?>, Function<String, Enum<?>>)` | `name, values, defaultValue, passer` | `Enum<?>` |
| `Annotation.getEnumArray(String, Enum<?>[])` | `name, values` | `List<Enum<?>>` |
| `Annotation.getEnumArray(String, Enum<?>[], Function<String, Enum<?>>)` | `name, values, passer` | `List<Enum<?>>` |
| `Annotation.getFloat(String)` | `name` | `float` |
| `Annotation.getFloat(String, float)` | `name, defaultValue` | `float` |
| `Annotation.getFloatArray(String)` | `name` | `List<Float>` |
| `Annotation.getInt(String)` | `name` | `int` |
| `Annotation.getInt(String, int)` | `name, defaultValue` | `int` |
| `Annotation.getIntArray(String)` | `name` | `List<Integer>` |
| `Annotation.getLong(String)` | `name` | `long` |
| `Annotation.getLong(String, long)` | `name, defaultValue` | `long` |
| `Annotation.getLongArray(String)` | `name` | `List<Long>` |
| `Annotation.getShort(String)` | `name` | `short` |
| `Annotation.getShort(String, short)` | `name, defaultValue` | `short` |
| `Annotation.getShortArray(String)` | `name` | `List<Short>` |
| `Annotation.getString(String)` | `name` | `String` |
| `Annotation.getString(String, String)` | `name, defaultValue` | `String` |
| `Annotation.getStringArray(String)` | `name` | `List<String>` |
| `Annotation.putData(String, Annotation)` | `name, value` | `void` |
| `Annotation.putData(String, Class<?>)` | `name, value` | `void` |
| `Annotation.putData(String, Enum<?>)` | `name, value` | `void` |
| `Annotation.putData(String, String)` | `name, value` | `void` |
| `Annotation.putData(String, boolean)` | `name, value` | `void` |
| `Annotation.putData(String, byte)` | `name, value` | `void` |
| `Annotation.putData(String, char)` | `name, value` | `void` |
| `Annotation.putData(String, double)` | `name, value` | `void` |
| `Annotation.putData(String, float)` | `name, value` | `void` |
| `Annotation.putData(String, int)` | `name, value` | `void` |
| `Annotation.putData(String, long)` | `name, value` | `void` |
| `Annotation.putData(String, short)` | `name, value` | `void` |

</details>

### Annotation locations {#api-annotation-locations}

Type, method and field annotations are stored separately. Identify overloads by signature and decide which hierarchy to merge.

<details>
<summary>Annotations · 28 signatures</summary>

`net.hasor.cobble.reflect.Annotations`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `Annotations.create()` | — | `Annotations` |
| `Annotations.empty()` | — | `Annotations` |
| `Annotations.getAnnotation(Class<?>)` | `annoType` | `Annotation` |
| `Annotations.getAnnotation(String)` | `annoType` | `Annotation` |
| `Annotations.getAnnotations(Class<?>)` | `annoType` | `List<Annotation>` |
| `Annotations.getAnnotations(String)` | `annoType` | `List<Annotation>` |
| `Annotations.getField(String)` | `field` | `Annotations` |
| `Annotations.getFieldAnnotation(String, Class<?>)` | `field, annoType` | `Annotation` |
| `Annotations.getFieldAnnotation(String, String)` | `field, annoType` | `Annotation` |
| `Annotations.getFieldAnnotations(String, Class<?>)` | `field, annoType` | `List<Annotation>` |
| `Annotations.getFieldAnnotations(String, String)` | `field, annoType` | `List<Annotation>` |
| `Annotations.getMethod(Method)` | `methodDesc` | `Annotations` |
| `Annotations.getMethod(String)` | `methodDesc` | `Annotations` |
| `Annotations.getMethodAnnotation(Method, Class<?>)` | `method, annoType` | `Annotation` |
| `Annotations.getMethodAnnotation(Method, String)` | `method, annoType` | `Annotation` |
| `Annotations.getMethodAnnotation(String, Class<?>)` | `methodDesc, annoType` | `Annotation` |
| `Annotations.getMethodAnnotation(String, String)` | `methodDesc, annoType` | `Annotation` |
| `Annotations.getMethodAnnotations(Method, Class<?>)` | `method, annoType` | `List<Annotation>` |
| `Annotations.getMethodAnnotations(Method, String)` | `method, annoType` | `List<Annotation>` |
| `Annotations.getMethodAnnotations(String, String)` | `methodDesc, annoType` | `List<Annotation>` |
| `Annotations.merge(Annotations...)` | `args` | `Annotations` |
| `Annotations.ofClass(Class<?>)` | `theClass` | `Annotations` |
| `Annotations.ofClassHierarchy(Class<?>)` | `theClass` | `Annotations` |
| `Annotations.putFieldData(String, Annotations)` | `name, value` | `void` |
| `Annotations.putMethodData(String, Annotations)` | `method, value` | `void` |
| `Annotations.putTypeData(String, Annotation)` | `name, value` | `void` |
| `Annotations.toConstructorName(Class<?>...)` | `args` | `String` |
| `Annotations.toMethodName(String, Class<?>...)` | `name, args` | `String` |

</details>

## Related guides {#related}

- [Inspect inheritance](class-inspection.md)
- [Resolve generic types](generics.md)
- [Invoke a constructor](members.md)
