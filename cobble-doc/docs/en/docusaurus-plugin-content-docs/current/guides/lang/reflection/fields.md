---
slug: /guides/fields
sidebar_position: 7
title: "Access fields · FieldUtils"
sidebar_label: "Access fields"
description: "Cobble FieldUtils · Read and write a public field by name without accessors. Here id is the field name and the assigned value must have a compatible numeric type."
keywords: ["Cobble", "Java 17", "Basic utilities", "Reflection", "Access fields", "cobble-lang", "FieldUtils", "writeField", "readField", "Instance and static fields", "writeStaticField"]
---

## Run the example {#example}

Save the class as `src/main/java/FieldsDemo.java`.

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

## Reading the result {#result}

```text
42
```

Here id is the field name and the assigned value must have a compatible numeric type.

## Instance and static fields {#field-storage}

Reuse a Field for a public static value and access declared members by name. Only this example's fields change.

Save as `src/main/java/FieldStorage.java`.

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

## Method reference {#api}

### Static fields {#api-static-fields}

Static values belong to a class and writes affect other users. Use the declaring class and field name and respect access controls.

`net.hasor.cobble.reflect.FieldUtils`

| Signature | Parameters | Returns |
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

### Instances and declarations {#api-instances-and-declarations}

General lookup can inspect the hierarchy. Declared operations target a declaration. Supply a compatible instance and value type.

<details>
<summary>FieldUtils · 16 signatures</summary>

`net.hasor.cobble.reflect.FieldUtils`

| Signature | Parameters | Returns |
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

## Related guides {#related}

- [Invoke a constructor](members.md)
- [Invoke overloaded methods](methods.md)
- [Inspect inheritance](class-inspection.md)
