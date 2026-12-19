---
slug: /guides/class-inspection
sidebar_position: 1
title: "查询继承关系 · ClassUtils"
sidebar_label: "查询继承关系"
description: "Cobble ClassUtils · 检查 ArrayList 的直接父类和实现接口。getAllInterfaces 也会收集继承得到的接口，适合判断实现关系。"
keywords: ["Cobble", "Java 17", "基础工具", "反射", "查询继承关系", "cobble-lang", "ClassUtils", "getAllSuperclasses", "getAllInterfaces", "getPackageName", "getShortClassName", "类名和类型信息", "getClassLoader"]
---

## 运行示例 {#example}

保存为 `src/main/java/ClassInspectionDemo.java`。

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

## 结果说明 {#result}

```text
AbstractList
true
```

getAllInterfaces 也会收集继承得到的接口，适合判断实现关系。

## 拆分类名 {#names}

从 Class 中分别取得简短类名和包名。

保存为 `src/main/java/ClassInspectionNamesExample.java`。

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

按包名筛选时使用完整包路径，展示名称时再用简短类名。

## 类名和类型信息 {#class-names}

按名称加载类，查看包名和方法说明，再读取子类声明的泛型参数。类路径条目取决于加载器。

保存为 `src/main/java/ClassNames.java`。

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

## 方法参考 {#api}

### 类型和类加载器 {#api-class-identity-and-loading}

继承检查要区分父类和接口。短名称适合展示，动态加载要用完整类名，并考虑类加载器对类型身份的影响。

<details>
<summary>ClassUtils 的 31 个方法签名</summary>

`net.hasor.cobble.ClassUtils`

| 方法签名 | 参数名 | 返回类型 |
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

## 延伸阅读 {#related}

- [解析泛型参数](generics.md)
- [读取注解](annotations.md)
- [调用构造器](members.md)
