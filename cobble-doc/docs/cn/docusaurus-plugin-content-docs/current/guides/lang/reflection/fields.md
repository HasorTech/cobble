---
slug: /guides/fields
sidebar_position: 7
title: "读写字段 · FieldUtils"
sidebar_label: "读写字段"
description: "Cobble FieldUtils · 没有访问器时，可以按名称直接读写公开字段。示例中的 id 是字段名，写入时应提供兼容的数值类型。"
keywords: ["Cobble", "Java 17", "基础工具", "反射", "读写字段", "cobble-lang", "FieldUtils", "writeField", "readField", "实例字段和静态字段", "writeStaticField"]
---

## 运行示例 {#example}

保存为 `src/main/java/FieldsDemo.java`。

```java
import net.hasor.cobble.reflect.FieldUtils;

public class FieldsDemo {
    public static class Row {
        public int id;
    }

    public static void main(String[] args) throws Exception {
        var row = new Row();
        FieldUtils.writeField(row, "id", 42);
        System.out.println(FieldUtils.readField(row, "id"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FieldsDemo
```

## 结果说明 {#result}

```text
42
```

示例中的 id 是字段名，写入时应提供兼容的数值类型。

## 实例字段和静态字段 {#field-storage}

对公开静态字段复用 Field，对本类声明的字段按名读写。示例只修改自己的字段。

保存为 `src/main/java/FieldStorage.java`。

```java
import java.util.Arrays;
import net.hasor.cobble.reflect.FieldUtils;

public class FieldStorage {
    public static void main(String[] args) throws Exception {
        var c = FieldStorage.class;
        var f = FieldUtils.getField(c, "label");
        FieldUtils.writeStaticField(f, "one");
        System.out.println(FieldUtils.readStaticField(f));
        FieldUtils.writeDeclaredStaticField(c, "label", "two");
        System.out.println(FieldUtils.readDeclaredStaticField(c, "label"));
        var obj = new FieldStorage();
        FieldUtils.writeDeclaredField(obj, "id", 3);
        System.out.println(Arrays.asList(
                FieldUtils.getDeclaredField(c, "id").getType(), FieldUtils.readDeclaredField(obj, "id")));
    }

    public static String label;
    public int id;
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=FieldStorage
```

```text
one
two
[int, 3]
```

## 方法参考 {#api}

### 静态字段 {#api-static-fields}

静态字段属于类，写入会影响同一类的其他使用方。使用声明类和字段名定位，注意访问权限。

`net.hasor.cobble.reflect.FieldUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FieldUtils.readDeclaredStaticField(Class<?>, String)` | `cls, fieldName` | `Object` |
| `FieldUtils.readDeclaredStaticField(Class<?>, String, boolean)` | `cls, fieldName, forceAccess` | `Object` |
| `FieldUtils.readStaticField(Field)` | `field` | `Object` |
| `FieldUtils.readStaticField(Class<?>, String)` | `cls, fieldName` | `Object` |
| `FieldUtils.readStaticField(Field, boolean)` | `field, forceAccess` | `Object` |
| `FieldUtils.readStaticField(Class<?>, String, boolean)` | `cls, fieldName, forceAccess` | `Object` |
| `FieldUtils.writeDeclaredStaticField(Class<?>, String, Object)` | `cls, fieldName, value` | `void` |
| `FieldUtils.writeDeclaredStaticField(Class<?>, String, Object, boolean)` | `cls, fieldName, value, forceAccess` | `void` |
| `FieldUtils.writeStaticField(Field, Object)` | `field, value` | `void` |
| `FieldUtils.writeStaticField(Class<?>, String, Object)` | `cls, fieldName, value` | `void` |
| `FieldUtils.writeStaticField(Field, Object, boolean)` | `field, value, forceAccess` | `void` |
| `FieldUtils.writeStaticField(Class<?>, String, Object, boolean)` | `cls, fieldName, value, forceAccess` | `void` |

### 实例和声明范围 {#api-instances-and-declarations}

普通查找可检查继承层次，Declared 系列定位声明位置。对实例字段要提供兼容对象，写入值应符合字段类型。

<details>
<summary>FieldUtils 的 16 个方法签名</summary>

`net.hasor.cobble.reflect.FieldUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `FieldUtils.getDeclaredField(Class<?>, String)` | `cls, fieldName` | `Field` |
| `FieldUtils.getDeclaredField(Class<?>, String, boolean)` | `cls, fieldName, forceAccess` | `Field` |
| `FieldUtils.getField(Class<?>, String)` | `cls, fieldName` | `Field` |
| `FieldUtils.getField(Class<?>, String, boolean)` | `cls, fieldName, forceAccess` | `Field` |
| `FieldUtils.readDeclaredField(Object, String)` | `target, fieldName` | `Object` |
| `FieldUtils.readDeclaredField(Object, String, boolean)` | `target, fieldName, forceAccess` | `Object` |
| `FieldUtils.readField(Field, Object)` | `field, target` | `Object` |
| `FieldUtils.readField(Object, String)` | `target, fieldName` | `Object` |
| `FieldUtils.readField(Field, Object, boolean)` | `field, target, forceAccess` | `Object` |
| `FieldUtils.readField(Object, String, boolean)` | `target, fieldName, forceAccess` | `Object` |
| `FieldUtils.writeDeclaredField(Object, String, Object)` | `target, fieldName, value` | `void` |
| `FieldUtils.writeDeclaredField(Object, String, Object, boolean)` | `target, fieldName, value, forceAccess` | `void` |
| `FieldUtils.writeField(Field, Object, Object)` | `field, target, value` | `void` |
| `FieldUtils.writeField(Object, String, Object)` | `target, fieldName, value` | `void` |
| `FieldUtils.writeField(Field, Object, Object, boolean)` | `field, target, value, forceAccess` | `void` |
| `FieldUtils.writeField(Object, String, Object, boolean)` | `target, fieldName, value, forceAccess` | `void` |

</details>

## 延伸阅读 {#related}

- [调用构造器](members.md)
- [调用重载方法](methods.md)
- [查询继承关系](class-inspection.md)
