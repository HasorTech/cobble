---
slug: /guides/property-access
sidebar_position: 10
title: "属性访问器"
description: "多个对象重复访问同一字段时，可先用 getFieldFunc 取得 Property，再把不同实例传给 get 和 set。访问器本身不保存当前对象。"
keywords: ["Cobble", "Java 17", "cobble-lang", "对象", "复用属性访问器", "BeanUtils", "Property", "getFieldFunc", "set", "get"]
---

## 运行示例 {#example}

保存为 `src/main/java/PropertyAccessGuide.java`。

```java
import net.hasor.cobble.BeanUtils;
import net.hasor.cobble.function.Property;

public class PropertyAccessGuide {
    public static class Item {
        public int count;
    }

    public static void main(String[] args) throws Exception {
        System.out.println(BeanUtils.getDeclaredReadableProperties(Item.class, true).keySet());
        Property count = BeanUtils.getFieldFunc(Item.class, "count");
        var first = new Item();
        var second = new Item();
        count.set(first, 7);
        System.out.println(count.get(first));
        System.out.println(count.get(second));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=PropertyAccessGuide
```

## 运行结果 {#result}

```text
[count]
7
0
```

传入 `true` 只列出当前类声明的可读字段。两个对象共用 `count` 访问器，修改第一个对象不影响第二个。

## 方法参考 {#api}

### 字段和属性访问器 {#api-field-and-property-handles}

字段访问器操作字段，属性访问器遵循 Bean 读写方法。对动态键值结构使用 Map 访问器。复用时传入兼容的目标对象。

`net.hasor.cobble.BeanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanUtils.createMapPropertyFunc(String)` | `property` | `Property` |
| `BeanUtils.getDeclaredReadableProperties(Class<?>, boolean)` | `target, fieldsOnly` | `Map<String, Property>` |
| `BeanUtils.getFieldFunc(Class<?>)` | `target` | `Map<String, Property>` |
| `BeanUtils.getFieldFunc(Class<?>, String)` | `target, property` | `Property` |
| `BeanUtils.getPropertyFunc(Class<?>)` | `target` | `Map<String, Property>` |
| `BeanUtils.getPropertyFunc(Class<?>, String)` | `target, property` | `Property` |

`getDeclaredReadableProperties(Item.class, false)` 返回当前类声明的可读属性，优先选择 getter，再补充 public 和 protected 实例字段。传入 `true` 时只读字段。两种模式都排除独立的 static 和 transient 字段，record 始终按组件读取。需要继承的属性时，逐级查询父类，优先保留子类的同名属性。

### 使用属性读写入口 {#api-invoking-property-handles}

`Property` 是可复用的访问器类。`getReaderHandler()` 和 `getWriterHandler()` 分别返回读写方法，缺少方法时回退到对应字段。final 字段不能充当写入入口。Map 键没有反射入口，两者都返回 `null`，仍可通过 `get` 和 `set` 读写。

`net.hasor.cobble.function.Property`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Property.get(Object)` | `instance` | `Object` |
| `Property.getField()` | — | `Field` |
| `Property.getReaderHandler()` | — | `AccessibleObject` |
| `Property.getWriterHandler()` | — | `AccessibleObject` |
| `Property.isReadOnly()` | — | `boolean` |
| `Property.set(Object, Object)` | `instance, value` | `void` |
| `Property.setField(Field)` | `field` | `void` |
| `Property.setReader(Method)` | `readerMethod` | `void` |
| `Property.setWriter(Method)` | `writerMethod` | `void` |

## 延伸阅读 {#related}

- [直接访问字段](bean-field.md)
- [对象](index.md)
