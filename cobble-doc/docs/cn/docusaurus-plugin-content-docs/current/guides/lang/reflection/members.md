---
slug: /guides/members
sidebar_position: 6
title: "调用构造器 · ConstructorUtils"
sidebar_label: "调用构造器"
description: "Cobble ConstructorUtils · 反射创建对象时，invokeConstructor 根据实参寻找匹配的公开构造器。这里用字符串作为初始内容，结果按 Object 接收。"
keywords: ["Cobble", "Java 17", "基础工具", "反射", "调用构造器", "cobble-lang", "ConstructorUtils", "invokeConstructor"]
---

## 运行示例 {#example}

保存为 `src/main/java/MembersDemo.java`。

```java
import net.hasor.cobble.reflect.ConstructorUtils;

public class MembersDemo {
    public static void main(String[] args) throws Exception {
        Object result = ConstructorUtils.invokeConstructor(StringBuilder.class, "seed");
        System.out.println(result);
        System.out.println(result.getClass().getSimpleName());
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=MembersDemo
```

## 结果说明 {#result}

```text
seed
StringBuilder
```

这里用字符串作为初始内容，结果按 Object 接收。

## 方法参考 {#api}

### 精确匹配 {#api-exact-matching}

明确知道构造器参数类型时使用精确调用。允许兼容类型时采用匹配查找，传 null 时显式给出参数类型以减少歧义。

`net.hasor.cobble.reflect.ConstructorUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `ConstructorUtils.getAccessibleConstructor(Constructor<?>)` | `ctor` | `Constructor<?>` |
| `ConstructorUtils.getAccessibleConstructor(Class<?>, Class<?>)` | `cls, parameterType` | `Constructor<?>` |
| `ConstructorUtils.getAccessibleConstructor(Class<?>, Class<?>[])` | `cls, parameterTypes` | `Constructor<?>` |
| `ConstructorUtils.getMatchingAccessibleConstructor(Class<?>, Class<?>[])` | `cls, parameterTypes` | `Constructor<?>` |
| `ConstructorUtils.invokeConstructor(Class<?>, Object)` | `cls, arg` | `Object` |
| `ConstructorUtils.invokeConstructor(Class<?>, Object[])` | `cls, args` | `Object` |
| `ConstructorUtils.invokeConstructor(Class<?>, Object[], Class<?>[])` | `cls, args, parameterTypes` | `Object` |
| `ConstructorUtils.invokeExactConstructor(Class<?>, Object)` | `cls, arg` | `Object` |
| `ConstructorUtils.invokeExactConstructor(Class<?>, Object[])` | `cls, args` | `Object` |
| `ConstructorUtils.invokeExactConstructor(Class<?>, Object[], Class<?>[])` | `cls, args, parameterTypes` | `Object` |

## 延伸阅读 {#related}

- [读写字段](fields.md)
- [调用重载方法](methods.md)
- [查询继承关系](class-inspection.md)
