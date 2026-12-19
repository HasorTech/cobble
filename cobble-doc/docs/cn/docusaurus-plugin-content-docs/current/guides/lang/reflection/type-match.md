---
slug: /guides/type-match
sidebar_position: 2
title: "类型兼容和装箱 · ClassUtils"
sidebar_label: "类型兼容和装箱"
description: "检查方法参数是否兼容时，把实参类型放在前面，目标类型放在后面。显式指定是否允许自动装箱，便于区分 int 与 Integer。"
keywords: ["Cobble", "Java 17", "cobble-lang", "反射", "类型兼容和装箱", "ClassUtils", "isAssignable", "primitiveToWrapper", "wrapperToPrimitive"]
---

## 运行示例 {#example}

保存为 `src/main/java/TypeMatchGuide.java`。

```java
import net.hasor.cobble.ClassUtils;

public class TypeMatchGuide {
    public static void main(String[] args) throws Exception {
        System.out.println(ClassUtils.isAssignable(Integer.class, Number.class));
        System.out.println(ClassUtils.isAssignable(int.class, Integer.class, false));
        System.out.println(ClassUtils.primitiveToWrapper(int.class));
        System.out.println(ClassUtils.wrapperToPrimitive(Integer.class));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=TypeMatchGuide
```

## 运行结果 {#result}

```text
true
false
class java.lang.Integer
int
```

## 方法参考 {#api}

### 装箱和兼容性 {#api-boxing-and-compatibility}

将参数数组转换为类型列表时保留顺序。判断能否赋值时按来源、目标排列，显式决定是否允许基本类型装箱。

`net.hasor.cobble.ClassUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ClassUtils.isAssignable(Class<?>, Class<?>)` | `cls, toClass` | `boolean` |
| `ClassUtils.isAssignable(Class<?>[], Class<?>[])` | `classArray, toClassArray` | `boolean` |
| `ClassUtils.isAssignable(Class<?>, Class<?>, boolean)` | `cls, toClass, autoboxing` | `boolean` |
| `ClassUtils.isAssignable(Class<?>[], Class<?>[], boolean)` | `classArray, toClassArray, autoboxing` | `boolean` |
| `ClassUtils.primitivesToWrappers(Class<?>[])` | `classes` | `Class<?>[]` |
| `ClassUtils.primitiveToWrapper(Class<?>)` | `cls` | `Class<?>` |
| `ClassUtils.toClass(Object[])` | `array` | `Class<?>[]` |
| `ClassUtils.wrappersToPrimitives(Class<?>[])` | `classes` | `Class<?>[]` |
| `ClassUtils.wrapperToPrimitive(Class<?>)` | `cls` | `Class<?>` |

## 延伸阅读 {#related}

- [查询继承关系](class-inspection.md)
- [反射](index.md)
