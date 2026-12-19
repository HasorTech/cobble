---
slug: /guides/bean-field
sidebar_position: 9
title: "直接访问字段 · BeanUtils"
sidebar_label: "直接访问字段"
description: "只有公开字段的对象可以用 BeanUtils 的字段接口读写。批量绑定前可检查字段是否存在、能否写入，以及声明的 Java 类型。"
keywords: ["Cobble", "Java 17", "cobble-lang", "对象", "直接访问字段", "BeanUtils", "hasField", "getFieldType", "canWriteField", "writeField", "readField"]
---

## 运行示例 {#example}

保存为 `src/main/java/BeanFieldGuide.java`。

```java
import net.hasor.cobble.BeanUtils;

public class BeanFieldGuide {
    public static class Item {
        public int count;
    }

    public static void main(String[] args) throws Exception {
        var item = new Item();
        System.out.println(BeanUtils.hasField(Item.class, "count"));
        System.out.println(BeanUtils.getFieldType(Item.class, "count").getName());
        System.out.println(BeanUtils.canWriteField(Item.class, "count"));
        BeanUtils.writeField(item, "count", 4);
        System.out.println(BeanUtils.readField(item, "count"));
    }
}
```

```bash
mvn -q compile exec:java -Dexec.mainClass=BeanFieldGuide
```

## 运行结果 {#result}

```text
true
int
true
4
```

## 方法参考 {#api}

### 查找字段 {#api-finding-fields}

检查字段是否存在、类型是否兼容和写入权限。遍历继承层次时要考虑父子类同名字段，按名称查找后再确认声明类。

`net.hasor.cobble.BeanUtils`

| 方法签名 | 参数名 | 返回类型 |
| --- | --- | --- |
| `BeanUtils.canReadField(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.canWriteField(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.getALLFieldToList(Class<?>)` | `target` | `List<Field>` |
| `BeanUtils.getALLFieldToMap(Class<?>)` | `target` | `Map<String, Field>` |
| `BeanUtils.getField(Class<?>, String)` | `target, field` | `Field` |
| `BeanUtils.getFieldMap(Class<?>, String)` | `target, field` | `Map<String, Field>` |
| `BeanUtils.getFields(Class<?>)` | `type` | `List<Field>` |
| `BeanUtils.getFieldType(Class<?>, String)` | `target, property` | `Class<?>` |
| `BeanUtils.hasField(Class<?>, String)` | `target, property` | `boolean` |
| `BeanUtils.readField(Object, String)` | `object, property` | `Object` |
| `BeanUtils.writeField(Object, String, Object)` | `object, property, value` | `boolean` |

## 延伸阅读 {#related}

- [检查属性元数据](bean-model.md)
- [对象](index.md)
