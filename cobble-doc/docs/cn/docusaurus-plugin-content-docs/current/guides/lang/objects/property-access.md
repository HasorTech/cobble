---
slug: /guides/property-access
sidebar_position: 10
title: "复用属性访问器 · BeanUtils"
sidebar_label: "复用属性访问器"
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
7
0
```

## 方法参考 {#api}

### 字段和属性访问器 {#api-field-and-property-handles}

字段访问器操作字段，属性访问器遵循 Bean 读写方法。对动态键值结构使用 Map 访问器。复用时传入兼容的目标对象。

`net.hasor.cobble.BeanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanUtils.createMapPropertyFunc(String)` | `property` | `Property` |
| `BeanUtils.getFieldFunc(Class<?>)` | `target` | `Map<String, Property>` |
| `BeanUtils.getFieldFunc(Class<?>, String)` | `target, property` | `Property` |
| `BeanUtils.getPropertyFunc(Class<?>)` | `target` | `Map<String, Property>` |
| `BeanUtils.getPropertyFunc(Class<?>, String)` | `target, property` | `Property` |

### 调用属性接口 {#api-invoking-property-handles}

读取前传入目标对象，写入前检查 isReadOnly。依赖反射字段时确认访问器确实提供底层字段。

`net.hasor.cobble.function.Property`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `Property.get(Object)` | `instance` | `Object` |
| `Property.getField()` | — | `Field` |
| `Property.isReadOnly()` | — | `boolean` |
| `Property.set(Object, Object)` | `instance, value` | `void` |

## 延伸阅读 {#related}

- [直接访问字段](bean-field.md)
- [对象](index.md)
