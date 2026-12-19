---
slug: /guides/methods
sidebar_position: 8
title: "调用重载方法 · MethodUtils"
sidebar_label: "调用重载方法"
description: "Cobble MethodUtils · 同名方法有多个重载时，invokeMethod 显式传入 int.class，避免把装箱后的 Integer 当成参数声明。这里比较一个下标和两个下标的截取结果。"
keywords: ["Cobble", "Java 17", "基础工具", "反射", "调用重载方法", "cobble-lang", "MethodUtils", "invokeMethod", "精确调用和兼容查找", "ConstructorUtils", "getConstructor", "getAccessibleConstructor"]
---

## 运行示例 {#example}

保存为 `src/main/java/MethodsDemo.java`。

```java
import net.hasor.cobble.reflect.MethodUtils;

public class MethodsDemo {
    public static void main(String[] args) throws Exception {
        var text = new StringBuilder("abc");
        System.out.println(MethodUtils.invokeMethod(text, "substring", new Object[]{1}, new Class<?>[]{int.class}));
        System.out.println(MethodUtils.invokeMethod(text, "substring", new Object[]{1, 2}, new Class<?>[]{int.class, int.class}));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MethodsDemo
```

## 结果说明 {#result}

```text
bc
b
```

这里比较一个下标和两个下标的截取结果。

## 精确调用和兼容查找 {#exact-calls}

构造器和方法都可先读取可访问成员。精确调用使用完全匹配的参数类型，再对照普通静态调用。

保存为 `src/main/java/ExactCalls.java`。

```java
import net.hasor.cobble.reflect.ConstructorUtils;
import net.hasor.cobble.reflect.MethodUtils;
import net.hasor.cobble.reflect.SFunction;

public class ExactCalls {
    public static void main(String[] args) throws Exception {
        var ctor = String.class.getConstructor(String.class);
        System.out.println(ConstructorUtils.getAccessibleConstructor(ctor) != null);
        System.out.println(ConstructorUtils.getMatchingAccessibleConstructor(String.class, new Class<?>[]{String.class}) != null);
        Object s = ConstructorUtils.invokeExactConstructor(String.class, "abc");
        var m = String.class.getMethod("concat", String.class);
        System.out.println(MethodUtils.getAccessibleMethod(m) != null);
        System.out.println(MethodUtils.getMatchingAccessibleMethod(String.class, "concat", new Class<?>[]{String.class}) != null);
        System.out.println(MethodUtils.invokeExactMethod(s, "concat", "d"));
        System.out.println(MethodUtils.invokeStaticMethod(Integer.class, "valueOf", "12"));
        System.out.println(MethodUtils.invokeExactStaticMethod(Integer.class, "valueOf", "13"));
        System.out.println(MethodUtils.lambdaMethodName((SFunction<String>) String::length).getName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=ExactCalls
```

```text
true
true
true
true
abcd
12
13
length
```

## 方法参考 {#api}

### 方法选择 {#api-method-selection}

精确匹配时显式传入声明的参数类型。静态调用提供 Class，实例调用提供对象。需要先检查可访问性时先取得 Method 再执行。

<details>
<summary>MethodUtils 的 17 个方法签名</summary>

`net.hasor.cobble.reflect.MethodUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `MethodUtils.getAccessibleMethod(Method)` | `method` | `Method` |
| `MethodUtils.getAccessibleMethod(Class<?>, String, Class<?>)` | `cls, methodName, parameterType` | `Method` |
| `MethodUtils.getAccessibleMethod(Class<?>, String, Class<?>[])` | `cls, methodName, parameterTypes` | `Method` |
| `MethodUtils.getMatchingAccessibleMethod(Class<?>, String, Class<?>[])` | `cls, methodName, parameterTypes` | `Method` |
| `MethodUtils.invokeExactMethod(Object, String, Object)` | `object, methodName, arg` | `Object` |
| `MethodUtils.invokeExactMethod(Object, String, Object[])` | `object, methodName, args` | `Object` |
| `MethodUtils.invokeExactMethod(Object, String, Object[], Class<?>[])` | `object, methodName, args, parameterTypes` | `Object` |
| `MethodUtils.invokeExactStaticMethod(Class<?>, String, Object)` | `cls, methodName, arg` | `Object` |
| `MethodUtils.invokeExactStaticMethod(Class<?>, String, Object[])` | `cls, methodName, args` | `Object` |
| `MethodUtils.invokeExactStaticMethod(Class<?>, String, Object[], Class<?>[])` | `cls, methodName, args, parameterTypes` | `Object` |
| `MethodUtils.invokeMethod(Object, String, Object)` | `object, methodName, arg` | `Object` |
| `MethodUtils.invokeMethod(Object, String, Object[])` | `object, methodName, args` | `Object` |
| `MethodUtils.invokeMethod(Object, String, Object[], Class<?>[])` | `object, methodName, args, parameterTypes` | `Object` |
| `MethodUtils.invokeStaticMethod(Class<?>, String, Object)` | `cls, methodName, arg` | `Object` |
| `MethodUtils.invokeStaticMethod(Class<?>, String, Object[])` | `objectClass, methodName, args` | `Object` |
| `MethodUtils.invokeStaticMethod(Class<?>, String, Object[], Class<?>[])` | `cls, methodName, args, parameterTypes` | `Object` |
| `MethodUtils.lambdaMethodName(SFunction<T>)` | `property` | `Method` |

</details>

## 延伸阅读 {#related}

- [调用构造器](members.md)
- [读写字段](fields.md)
- [查询继承关系](class-inspection.md)
