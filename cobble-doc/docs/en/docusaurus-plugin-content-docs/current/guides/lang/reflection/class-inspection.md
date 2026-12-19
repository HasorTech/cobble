---
slug: /guides/class-inspection
sidebar_position: 1
title: "Inspect inheritance · ClassUtils"
sidebar_label: "Inspect inheritance"
description: "Cobble ClassUtils · Inspect the nearest superclass of ArrayList and check its interfaces. getAllInterfaces includes inherited interfaces when examining a type hierarchy."
keywords: ["Cobble", "Java 17", "Basic utilities", "Reflection", "Inspect inheritance", "cobble-lang", "ClassUtils", "getAllSuperclasses", "getAllInterfaces", "getPackageName", "getShortClassName", "Names and runtime types", "getClassLoader"]
---

## Run the example {#example}

Save the class as `src/main/java/ClassInspectionDemo.java`.

```java
import java.util.ArrayList;
import java.util.List;
import net.hasor.cobble.ClassUtils;

public class ClassInspectionDemo {
    public static void main(String[] args) throws Exception {
        System.out.println(ClassUtils.getAllSuperclasses(ArrayList.class).get(0).getSimpleName());
        System.out.println(ClassUtils.getAllInterfaces(ArrayList.class).contains(List.class));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassInspectionDemo
```

## Reading the result {#result}

```text
AbstractList
true
```

getAllInterfaces includes inherited interfaces when examining a type hierarchy.

## Inspect a class name {#names}

Read the short name and package from a Class.

Save as `src/main/java/ClassInspectionNamesExample.java`.

```java
import net.hasor.cobble.ClassUtils;

public class ClassInspectionNamesExample {
    public static void main(String[] args) throws Exception {
        System.out.println(ClassUtils.getPackageName(java.util.List.class));
        System.out.println(ClassUtils.getShortClassName(java.util.List.class));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassInspectionNamesExample
```

```text
java.util
List
```

Filter by the complete package path and use the short name for display.

## Names and runtime types {#class-names}

Load by name, inspect the package and method description, then resolve a subclass's type argument. Classpath entries depend on the loader.

Save as `src/main/java/ClassNames.java`.

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.hasor.cobble.ClassUtils;

public class ClassNames {
    public static void main(String[] args) throws Exception {
        var loader = ClassUtils.getClassLoader(ClassNames.class.getClassLoader());
        System.out.println(Arrays.asList(
                ClassUtils.getClassPath(loader) != null, ClassUtils.getClass("java.lang.String")));
        var classes = ClassUtils.convertClassNamesToClasses(List.of("java.lang.String", "java.lang.Long"));
        System.out.println(ClassUtils.convertClassesToClassNames(classes));
        System.out.println(Arrays.asList(
                ClassUtils.getPackageCanonicalName("java.lang.String"),
                ClassUtils.getShortCanonicalName("java.lang.String")));
        System.out.println(Arrays.asList(
                ClassUtils.isInnerClass(Names.class), ClassUtils.isLangClass(String.class)));
        System.out.println(Arrays.asList(
                ClassUtils.newInstance(Names.class).size(),
                ClassUtils.getSuperClassGenricTypeCount(Names.class)));
        System.out.println(ClassUtils.getSuperClassGenricType(Names.class, 0));
        var m = ClassUtils.getPublicMethod(String.class, "length", new Class<?>[0]);
        System.out.println(ClassUtils.getDescName(m));
        System.out.println(ClassUtils.getDescNameWithOutModifiers(m));
    }

    public static class Names extends ArrayList<String> {}
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ClassNames
```

```text
[true, class java.lang.String]
[java.lang.String, java.lang.Long]
[java.lang, String]
[true, true]
[0, 1]
class java.lang.String
public int java.lang.String.length()
int java.lang.String.length()
```

## Method reference {#api}

### Class identity and loading {#api-class-identity-and-loading}

Inspect superclasses separately from interfaces. Use short names for display and qualified names for loading. A different loader may mean a different type identity.

<details>
<summary>ClassUtils · 31 signatures</summary>

`net.hasor.cobble.ClassUtils`

| Signature | Parameters | Returns |
| --- | --- | --- |
| `ClassUtils.convertClassesToClassNames(List<Class<?>>)` | `classes` | `List<String>` |
| `ClassUtils.convertClassNamesToClasses(List<String>)` | `classNames` | `List<Class<?>>` |
| `ClassUtils.getAllInterfaces(Class<?>)` | `cls` | `List<Class<?>>` |
| `ClassUtils.getAllSuperclasses(Class<?>)` | `cls` | `List<Class<?>>` |
| `ClassUtils.getClass(String)` | `className` | `Class<?>` |
| `ClassUtils.getClass(ClassLoader, String)` | `classLoader, className` | `Class<?>` |
| `ClassUtils.getClass(String, boolean)` | `className, initialize` | `Class<?>` |
| `ClassUtils.getClass(ClassLoader, String, boolean)` | `classLoader, className, initialize` | `Class<?>` |
| `ClassUtils.getClassLoader(ClassLoader)` | `classLoader` | `ClassLoader` |
| `ClassUtils.getClassPath(ClassLoader)` | `classLoader` | `List<URL>` |
| `ClassUtils.getDescName(Class<?>)` | `type` | `String` |
| `ClassUtils.getDescName(Method)` | `method` | `String` |
| `ClassUtils.getDescNameWithOutModifiers(Method)` | `method` | `String` |
| `ClassUtils.getPackageCanonicalName(Class<?>)` | `cls` | `String` |
| `ClassUtils.getPackageCanonicalName(String)` | `canonicalName` | `String` |
| `ClassUtils.getPackageCanonicalName(Object, String)` | `object, valueIfNull` | `String` |
| `ClassUtils.getPackageName(Class<?>)` | `cls` | `String` |
| `ClassUtils.getPackageName(String)` | `className` | `String` |
| `ClassUtils.getPackageName(Object, String)` | `object, valueIfNull` | `String` |
| `ClassUtils.getPublicMethod(Class<?>, String, Class<?>[])` | `cls, methodName, parameterTypes` | `Method` |
| `ClassUtils.getShortCanonicalName(Class<?>)` | `cls` | `String` |
| `ClassUtils.getShortCanonicalName(String)` | `canonicalName` | `String` |
| `ClassUtils.getShortCanonicalName(Object, String)` | `object, valueIfNull` | `String` |
| `ClassUtils.getShortClassName(Class<?>)` | `cls` | `String` |
| `ClassUtils.getShortClassName(String)` | `className` | `String` |
| `ClassUtils.getShortClassName(Object, String)` | `object, valueIfNull` | `String` |
| `ClassUtils.getSuperClassGenricType(Class<?>, int)` | `clazz, index` | `Class<?>` |
| `ClassUtils.getSuperClassGenricTypeCount(Class<?>)` | `clazz` | `int` |
| `ClassUtils.isInnerClass(Class<?>)` | `cls` | `boolean` |
| `ClassUtils.isLangClass(Class<?>)` | `target` | `boolean` |
| `ClassUtils.newInstance(Class<T>)` | `clazz` | `T` |

</details>

## Related guides {#related}

- [Resolve generic types](generics.md)
- [Read annotations](annotations.md)
- [Invoke a constructor](members.md)
